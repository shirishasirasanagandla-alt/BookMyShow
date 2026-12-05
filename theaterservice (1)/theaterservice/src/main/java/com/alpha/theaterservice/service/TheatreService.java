
package com.alpha.theaterservice.service;

import java.time.Duration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alpha.theaterservice.Entity.Movie;
import com.alpha.theaterservice.Entity.Seat;
import com.alpha.theaterservice.Entity.Show;
import com.alpha.theaterservice.Entity.Theatre;
import com.alpha.theaterservice.Exception.MovieNotFoundException;
import com.alpha.theaterservice.Exception.SeatAlreadySelectedException;
import com.alpha.theaterservice.Exception.SeatNotAvailableException;
import com.alpha.theaterservice.Exception.SeatNotFoundException;
import com.alpha.theaterservice.Exception.ShowAlreadyExistsException;
import com.alpha.theaterservice.Exception.ShowNotFoundException;
import com.alpha.theaterservice.Exception.TheaterAlreadyExistWithContactException;
import com.alpha.theaterservice.Exception.TheatreNotFoundException;
import com.alpha.theaterservice.Repository.MovieRepository;
import com.alpha.theaterservice.Repository.SeatRepository;
import com.alpha.theaterservice.Repository.ShowRepository;
import com.alpha.theaterservice.Repository.TheaterRepository;
import com.alpha.theaterservice.dto.ConfirmTicketConsent;
import com.alpha.theaterservice.dto.CreateShowDto;
import com.alpha.theaterservice.dto.CreateTheaterDto;
import com.alpha.theaterservice.dto.ResponseStructure;
import com.alpha.theaterservice.dto.SeatLayoutDto;
import com.alpha.theaterservice.dto.SeatLayoutSeatDto;
import com.alpha.theaterservice.dto.SeatRowDto;
import com.alpha.theaterservice.dto.ShowOccupancyDto;
import com.alpha.theaterservice.dto.TheaterBookingRequestDto;
import com.alpha.theaterservice.dto.UpdateMovie;
import com.alpha.theaterservice.dto.UpdateShowDto;
import com.alpha.theaterservice.dto.UpdateTheaterDto;

import tools.jackson.databind.ObjectMapper;

@Service
public class TheatreService {

    @Autowired
    private TheaterRepository theaterRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private SeatRepository seatRepo;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    @Qualifier("lockSeatsScript")
    private DefaultRedisScript<Long> lockSeatsScript;

    @Autowired
    @Qualifier("releaseLockScript")
    private DefaultRedisScript<Long> releaseLockScript;


    // ================= RESPONSE HELPER =================

    private <T> ResponseEntity<ResponseStructure<T>> response(
            HttpStatus status, String message, T data) {

        ResponseStructure<T> res = new ResponseStructure<>();
        res.setStatusCode(status.value());
        res.setMessage(message);
        res.setData(data);

        return new ResponseEntity<>(res, status);
    }


    // ================= CREATE THEATRE =================

    public ResponseEntity<ResponseStructure<Theatre>> createAccount(
            CreateTheaterDto info)
            throws TheaterAlreadyExistWithContactException {

        Optional<Theatre> existing =
                theaterRepository.findByContactnumber(info.getContactnumber());

        if (existing.isPresent()) {
            throw new TheaterAlreadyExistWithContactException(
                    "Theatre already exists with contact number: "
                            + info.getContactnumber());
        }

        Theatre theater = new Theatre();

        theater.setName(info.getName());
        theater.setDescription(info.getDescription());
        theater.setCity(info.getCity());
        theater.setContactnumber(info.getContactnumber());
        theater.setMailid(info.getMailid());
        theater.setTotalscreens(info.getTotalscreens());
        theater.setStatus("CLOSED");

        Theatre saved = theaterRepository.save(theater);

        return response(HttpStatus.CREATED,
                "NEW THEATER CREATED SUCCESSFULLY", saved);
    }


    // ================= FIND THEATRE BY ID =================

    public ResponseEntity<ResponseStructure<Theatre>> findTheaterById(
            long id) throws TheatreNotFoundException {

        Theatre theater = theaterRepository.findById(id)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theater not found with ID: " + id));

        return response(HttpStatus.OK,
                "THEATER FOUND SUCCESSFULLY", theater);
    }
    public Movie updateMovie(long movieId, UpdateMovie updateMovie) {

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found with ID: " + movieId));

        movie.setTitle(updateMovie.getTitle());
        movie.setDescription(updateMovie.getDescription());
        movie.setCast(updateMovie.getCast());
        movie.setDuration(updateMovie.getDuration());
        movie.setLanguages(updateMovie.getLanguages());

        return movieRepository.save(movie);
    }

    // ================= DELETE THEATRE BY ID =================

    public ResponseEntity<ResponseStructure<String>> deleteTheaterById(
            long id) throws TheatreNotFoundException {

        Theatre theater = theaterRepository.findById(id)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theater not found with ID: " + id));

        theaterRepository.delete(theater);

        return response(HttpStatus.OK,
                "THEATER DELETED SUCCESSFULLY",
                "Theater ID: " + id);
    }


    // ================= CREATE SHOW AND GENERATE 100 SEATS =================

    @Transactional
    public ResponseEntity<ResponseStructure<Show>> createNewShow(
            long theaterid, CreateShowDto showdto)
            throws ShowAlreadyExistsException,
                   MovieNotFoundException,
                   TheatreNotFoundException {

        Theatre theater = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theater not found with ID: " + theaterid));

        Optional<Show> existingShow =
                showRepository.findByDateAndTimeAndScreennumberAndTheatre(
                        showdto.getDate(),
                        showdto.getTime(),
                        showdto.getScreennumber(),
                        theater);

        if (existingShow.isPresent()) {
            throw new ShowAlreadyExistsException(
                    "Show already exists in this screen at this date and time");
        }

        Movie movie = movieRepository.findById(showdto.getMovieId())
                .orElseThrow(() -> new MovieNotFoundException(
                        "Movie not found with ID: " + showdto.getMovieId()));

        Show show = new Show();

        show.setTitle(showdto.getTitle());
        show.setDescription(showdto.getDescription());
        show.setLanguage(showdto.getLanguage());
        show.setTime(showdto.getTime());
        show.setDate(showdto.getDate());
        show.setDuration(showdto.getDuration());
        show.setScreennumber(showdto.getScreennumber());
        show.setPrice(showdto.getPrice());
        show.setMovie(movie);
        show.setTheatre(theater);

        if (theater.getAllplyingshows() == null) {
            theater.setAllplyingshows(new ArrayList<>());
        }

        theater.getAllplyingshows().add(show);

        Show savedShow = showRepository.save(show);

        createSeats(savedShow);

        theaterRepository.save(theater);

        return response(HttpStatus.CREATED,
                "SHOW CREATED SUCCESSFULLY", savedShow);
    }


    // ================= GENERATE 100 SEATS FOR A SHOW =================

    public void createSeats(Show show) {

        List<Seat> seats = new ArrayList<>();

        // Silver category: A, B, C
        for (char row = 'A'; row <= 'C'; row++) {
            for (int number = 1; number <= 10; number++) {
                seats.add(new Seat(
                        row + "" + number,
                        "Silver",
                        show,
                        "available"));
            }
        }

        // Gold category: D, E, F
        for (char row = 'D'; row <= 'F'; row++) {
            for (int number = 1; number <= 10; number++) {
                seats.add(new Seat(
                        row + "" + number,
                        "Gold",
                        show,
                        "available"));
            }
        }

        // Diamond category: G, H, I, J
        for (char row = 'G'; row <= 'J'; row++) {
            for (int number = 1; number <= 10; number++) {
                seats.add(new Seat(
                        row + "" + number,
                        "Diamond",
                        show,
                        "available"));
            }
        }

        seatRepo.saveAll(seats);
    }


    // ================= GENERATE SEATS FOR AN EXISTING SHOW =================

    @Transactional
    public ResponseEntity<ResponseStructure<String>>
            generateSeatsForExistingShow(long showid) {

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        List<Seat> existingSeats = seatRepo.findByShow_Id(showid);

        if (existingSeats != null && !existingSeats.isEmpty()) {
            throw new RuntimeException(
                    "Seats already exist for Show ID: " + showid
                            + ". Total seats: " + existingSeats.size());
        }

        createSeats(show);

        return response(HttpStatus.CREATED,
                "SEATS GENERATED SUCCESSFULLY",
                "100 seats created for Show ID: " + showid);
    }


    // ================= FIND ALL PLAYING SHOWS =================

    public ResponseEntity<ResponseStructure<List<Show>>> findAllPlayingShows(
            long theaterid) {

        Theatre theater = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theater not found with ID: " + theaterid));

        List<Show> shows = theater.getAllplyingshows();

        if (shows == null || shows.isEmpty()) {
            throw new ShowNotFoundException(
                    "No shows are available in this theater");
        }

        return response(HttpStatus.OK,
                "SHOWS FETCHED SUCCESSFULLY", shows);
    }


    // ================= FIND SHOW BY ID =================

    public ResponseEntity<ResponseStructure<Show>> findShow(
            long showid) {

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        return response(HttpStatus.OK,
                "SHOW FETCHED SUCCESSFULLY", show);
    }


    // ================= UPDATE SHOW =================

    @Transactional
    public ResponseEntity<ResponseStructure<Show>> updateShow(
            long sid, UpdateShowDto dto)
            throws ShowNotFoundException,
                   ShowAlreadyExistsException {

        Show show = showRepository.findById(sid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + sid));

        boolean exists = showRepository
                .existsByDateAndTimeAndScreennumberAndTheatreAndIdNot(
                        dto.getDate(),
                        dto.getTime(),
                        dto.getScreennumber(),
                        show.getTheatre(),
                        sid);

        if (exists) {
            throw new ShowAlreadyExistsException(
                    "Show already exists on this date, time and screen");
        }

        show.setDate(dto.getDate());
        show.setTime(dto.getTime());
        show.setScreennumber(dto.getScreennumber());

        Show updatedShow = showRepository.save(show);

        return response(HttpStatus.OK,
                "SHOW UPDATED SUCCESSFULLY", updatedShow);
    }
//    --------UPDATE THETER--------
    public ResponseEntity<ResponseStructure<Theatre>> updateTheater(long theaterid, UpdateTheaterDto dto) {

        Theatre theater = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new RuntimeException("Theater not found with ID: " + theaterid));

        theater.setName(dto.getName());
        theater.setDescription(dto.getDescription());
        theater.setCity(dto.getCity());
        theater.setContactnumber(dto.getContactnumber());
        theater.setMailid(dto.getMailid());
        theater.setTotalscreens(dto.getTotalscreens());

        theaterRepository.save(theater);

        ResponseStructure<Theatre> rs = new ResponseStructure<>();
        rs.setStatusCode(HttpStatus.OK.value());
        rs.setMessage("THEATER UPDATED SUCCESSFULLY");
        rs.setData(theater);

        return new ResponseEntity<>(rs, HttpStatus.OK);
    }
  


    // ================= FIND MOVIE BY NAME =================

    public ResponseEntity<ResponseStructure<List<Movie>>> findMovie(
            String moviename) {

        List<Movie> movies =
                movieRepository.findByTitleContainingIgnoreCase(moviename);

        if (movies.isEmpty()) {
            throw new MovieNotFoundException(
                    "No movie found with title: " + moviename);
        }

        return response(HttpStatus.OK,
                "MOVIES FOUND SUCCESSFULLY", movies);
    }


    // ================= FIND THEATRES BY MOVIE, LANGUAGE AND DATE =================

    public ResponseEntity<ResponseStructure<List<Theatre>>>
            findTheatersByMovieLanguageAndDate(
                    String moviename,
                    String language,
                    LocalDate date) {

        List<Show> shows =
                showRepository
                    .findByDateAndLanguageIgnoreCaseAndMovie_TitleContainingIgnoreCase(
                            date, language, moviename);

        Map<Long, Theatre> theatreMap = new LinkedHashMap<>();

        for (Show show : shows) {
            Theatre theatre = show.getTheatre();

            if (theatre != null) {
                theatreMap.put(theatre.getId(), theatre);
            }
        }

        List<Theatre> theatres =
                new ArrayList<>(theatreMap.values());

        return response(HttpStatus.OK,
                theatres.isEmpty()
                        ? "NO THEATRES FOUND"
                        : "THEATRES FOUND SUCCESSFULLY",
                theatres);
    }


    // ================= FETCH AVAILABLE SEATS FROM DATABASE AND REDIS =================

    public List<Seat> selectseat(long showid) {

        showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        List<Seat> allSeats = seatRepo.findByShow_Id(showid);
        List<Seat> availableSeats = new ArrayList<>();

        for (Seat seat : allSeats) {

            if (!"available".equalsIgnoreCase(seat.getStatus())) {
                continue;
            }

            String redisKey =
                    "lockseat:" + showid + ":" + seat.getSeatno();

            if (redisTemplate.opsForValue().get(redisKey) == null) {
                availableSeats.add(seat);
            }
        }

        return availableSeats;
    }


    // ================= VALIDATE SEATS WITHOUT FREEZING DATABASE RECORDS =================

    @Transactional
    public List<Seat> bookSeats(long showid, List<String> seatnos) {

        if (seatnos == null || seatnos.isEmpty()) {
            throw new RuntimeException("Please select at least one seat");
        }

        if (new HashSet<>(seatnos).size() != seatnos.size()) {
            throw new RuntimeException("Duplicate seat numbers selected");
        }

        showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        List<Seat> seats =
                seatRepo.findByShow_IdAndSeatnoIn(showid, seatnos);

        if (seats.size() != seatnos.size()) {
            throw new SeatNotFoundException(
                    "Some selected seats do not exist for this show");
        }

        for (Seat seat : seats) {

            if (!"available".equalsIgnoreCase(seat.getStatus())) {
                throw new SeatNotAvailableException(
                        "Seat " + seat.getSeatno() + " is not available");
            }

            String redisKey =
                    "lockseat:" + showid + ":" + seat.getSeatno();

            if (redisTemplate.opsForValue().get(redisKey) != null) {
                throw new SeatAlreadySelectedException(
                        "Seat " + seat.getSeatno() + " is already locked");
            }
        }

        // Redis locking is performed by lockSeat().
        // Do not save a temporary frozen status in PostgreSQL.

        return seats;
    }


    // ================= FETCH AVAILABLE SEATS =================

    public ResponseEntity<ResponseStructure<List<Seat>>> selectSeats(
            long showid) {

        List<Seat> availableSeats = selectseat(showid);

        return response(
                HttpStatus.OK,
                "AVAILABLE SEATS FETCHED SUCCESSFULLY",
                availableSeats);
    }


    // ================= DELETE SHOW AND ITS SEATS =================

    @Transactional
    public ResponseEntity<ResponseStructure<String>> deleteShow(
            long theaterid, long showid) {

        Theatre theatre = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theatre not found with ID: " + theaterid));

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        if (show.getTheatre() == null
                || show.getTheatre().getId() != theaterid) {
            throw new RuntimeException(
                    "This show does not belong to the given theatre");
        }

        List<Seat> seats = seatRepo.findByShow_Id(showid);

        if (seats != null && !seats.isEmpty()) {
            seatRepo.deleteAll(seats);
        }

        // Remove Redis locks for this show.
        Set<String> lockKeys =
                redisTemplate.keys("lockseat:" + showid + ":*");

        if (lockKeys != null && !lockKeys.isEmpty()) {
            redisTemplate.delete(lockKeys);
        }

        Set<String> bookingKeys =
                redisTemplate.keys("booking:" + showid + ":*");

        if (bookingKeys != null && !bookingKeys.isEmpty()) {
            redisTemplate.delete(bookingKeys);
        }

        if (theatre.getAllplyingshows() != null) {
            theatre.getAllplyingshows().remove(show);
        }

        theaterRepository.save(theatre);
        showRepository.delete(show);

        return response(
                HttpStatus.OK,
                "SHOW DELETED SUCCESSFULLY",
                "Show ID " + showid + " deleted successfully");
    }


    // ================= FIND SHOWS BY THEATRE ID =================

    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByMovie(
            long theaterid) {

        Theatre theatre = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theatre not found with ID: " + theaterid));

        List<Show> shows = theatre.getAllplyingshows();

        if (shows == null) {
            shows = new ArrayList<>();
        }

        return response(
                HttpStatus.OK,
                "SHOWS FETCHED SUCCESSFULLY",
                shows);
    }


    // ================= FIND SHOWS BY DATE =================

    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByDate(
            long theaterid, LocalDate date) {

        Theatre theatre = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theatre not found with ID: " + theaterid));

        List<Show> allShows = theatre.getAllplyingshows();
        List<Show> filteredShows = new ArrayList<>();

        if (allShows != null) {
            for (Show show : allShows) {
                if (show.getDate() != null && show.getDate().equals(date)) {
                    filteredShows.add(show);
                }
            }
        }

        return response(
                HttpStatus.OK,
                "SHOWS FETCHED BY DATE SUCCESSFULLY",
                filteredShows);
    }


    // ================= FIND SHOWS BY SCREEN NUMBER =================

    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByScreen(
            long theaterid, int screennumber) {

        Theatre theatre = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theatre not found with ID: " + theaterid));

        List<Show> allShows = theatre.getAllplyingshows();
        List<Show> filteredShows = new ArrayList<>();

        if (allShows != null) {
            for (Show show : allShows) {
                if (show.getScreennumber() == screennumber) {
                    filteredShows.add(show);
                }
            }
        }

        return response(
                HttpStatus.OK,
                "SHOWS FETCHED BY SCREEN SUCCESSFULLY",
                filteredShows);
    }


    // ================= FETCH SHOW DETAILS BY THEATRE AND SHOW ID =================

    public ResponseEntity<ResponseStructure<Show>> getShowDetails(
            long theaterid, long showid) {

        Theatre theatre = theaterRepository.findById(theaterid)
                .orElseThrow(() -> new TheatreNotFoundException(
                        "Theatre not found with ID: " + theaterid));

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        if (show.getTheatre() == null
                || show.getTheatre().getId() != theaterid) {
            throw new RuntimeException(
                    "This show does not belong to the given theatre");
        }

        return response(
                HttpStatus.OK,
                "SHOW DETAILS FETCHED SUCCESSFULLY",
                show);
    }


    // ================= LOCK SEATS IN REDIS FOR 2 MINUTES =================

    public ResponseEntity<ResponseStructure<ConfirmTicketConsent>> lockSeat(
            TheaterBookingRequestDto dto) {

        if (dto == null) {
            throw new RuntimeException("Booking request cannot be empty");
        }

        if (dto.getSeats() == null || dto.getSeats().isEmpty()) {
            throw new RuntimeException("Please select at least one seat");
        }

        if (new HashSet<>(dto.getSeats()).size() != dto.getSeats().size()) {
            throw new RuntimeException("Duplicate seats selected");
        }

        Show show = showRepository.findById(dto.getShowid())
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + dto.getShowid()));

        List<Seat> seats = seatRepo.findByShow_IdAndSeatnoIn(
                dto.getShowid(), dto.getSeats());

        if (seats.size() != dto.getSeats().size()) {
            throw new SeatNotFoundException(
                    "Some selected seats do not exist for this show");
        }

        for (Seat seat : seats) {

            if (!"available".equalsIgnoreCase(seat.getStatus())) {
                throw new SeatNotAvailableException(
                        "Seat " + seat.getSeatno() + " is already booked or unavailable");
            }
        }

        String customerId = String.valueOf(dto.getCustid());

        String bookingKey =
                "booking:" + dto.getShowid() + ":" + customerId;

        String customerMutex =
                "bookingmutex:" + dto.getShowid() + ":" + customerId;

        Boolean mutexAcquired = redisTemplate.opsForValue()
                .setIfAbsent(
                        customerMutex,
                        customerId,
                        Duration.ofSeconds(10));

        if (!Boolean.TRUE.equals(mutexAcquired)) {
            throw new RuntimeException(
                    "Another booking request is already processing");
        }

        List<String> seatKeys = new ArrayList<>();

        boolean locksAcquired = false;
        boolean bookingCompleted = false;

        try {

            for (String seatno : dto.getSeats()) {
                seatKeys.add(
                        "lockseat:" + dto.getShowid() + ":" + seatno);
            }

            Long result = redisTemplate.execute(
                    lockSeatsScript,
                    seatKeys,
                    customerId,
                    "120");

            if (result == null) {
                throw new RuntimeException("Redis seat locking failed");
            }

            if (result != 0L) {

                int index = result.intValue() - 1;

                throw new SeatAlreadySelectedException(
                        "Seat " + dto.getSeats().get(index)
                                + " is already selected by another customer");
            }

            locksAcquired = true;

            String existingJson =
                    redisTemplate.opsForValue().get(bookingKey);

            ConfirmTicketConsent consent;

            if (existingJson != null) {
                consent = objectMapper.readValue(
                        existingJson,
                        ConfirmTicketConsent.class);
            } else {
                consent = new ConfirmTicketConsent();
            }

            Set<String> selectedSeats = new LinkedHashSet<>();

            if (consent.getSeatNoAndCategory() != null
                    && !consent.getSeatNoAndCategory().isBlank()) {

                selectedSeats.addAll(
                        Arrays.asList(
                                consent.getSeatNoAndCategory().split(",\\s*")));
            }

            for (Seat seat : seats) {
                selectedSeats.add(
                        seat.getSeatno() + " - " + seat.getCategory());
            }

            String seatDetails = String.join(", ", selectedSeats);

            int totalSelectedSeats = selectedSeats.size();

            consent.setMovieName(show.getMovie().getTitle());
            consent.setDate(show.getDate());
            consent.setTime(show.getTime());
            consent.setLanguage(show.getLanguage());

            consent.setSeatNoAndCategory(seatDetails);
            consent.setNoOfSeats(totalSelectedSeats);

            consent.setTheaterName(show.getTheatre().getName());
            consent.setScreenNo(show.getScreennumber());

            consent.setCustno(customerId);

            int perSeatPrice = show.getPrice();

            if (perSeatPrice <= 0) {
                throw new RuntimeException("Invalid ticket price");
            }

            int ticketPrice = perSeatPrice * totalSelectedSeats;
            int convenienceFees = 30 * totalSelectedSeats;
            int totalPrice = ticketPrice + convenienceFees;

            consent.setTicketPrice(ticketPrice);
            consent.setConvinienceFees(convenienceFees);
            consent.setTotalPrice(totalPrice);

            String updatedJson =
                    objectMapper.writeValueAsString(consent);

            if (existingJson == null) {

                redisTemplate.opsForValue().set(
                        bookingKey,
                        updatedJson,
                        Duration.ofMinutes(2));

            } else {

                Long remainingTime = redisTemplate.getExpire(
                        bookingKey,
                        TimeUnit.SECONDS);

                if (remainingTime == null || remainingTime <= 0) {
                    throw new RuntimeException(
                            "Existing booking session has expired");
                }

                redisTemplate.opsForValue().set(
                        bookingKey,
                        updatedJson,
                        Duration.ofSeconds(remainingTime));
            }

            bookingCompleted = true;

            return response(
                    HttpStatus.OK,
                    "SEATS LOCKED SUCCESSFULLY FOR 2 MINUTES",
                    consent);

        } catch (Exception e) {

            // Release only locks owned by this customer.
            if (locksAcquired && !bookingCompleted) {

                try {
                    redisTemplate.execute(
                            releaseLockScript,
                            seatKeys,
                            customerId);
                } catch (Exception releaseException) {
                    e.addSuppressed(releaseException);
                }
            }

            throw new RuntimeException(
                    "Failed to lock seats: " + e.getMessage(), e);

        } finally {

            redisTemplate.delete(customerMutex);
        }
    }


    // ================= FETCH TICKET CONFIRMATION DETAILS =================

    public ResponseEntity<ResponseStructure<ConfirmTicketConsent>>
            getConfirmTicketConsent(long customerId) {

        Set<String> keys =
                redisTemplate.keys("booking:*:" + customerId);

        if (keys == null || keys.isEmpty()) {
            throw new RuntimeException(
                    "Booking not found or expired for customerId: "
                            + customerId
                            + ". Please book seats again.");
        }

        String bookingKey = keys.iterator().next();

        String json =
                redisTemplate.opsForValue().get(bookingKey);

        if (json == null) {
            throw new RuntimeException(
                    "Booking expired for customerId: " + customerId);
        }

        ConfirmTicketConsent consent =
                objectMapper.readValue(
                        json,
                        ConfirmTicketConsent.class);

        return response(
                HttpStatus.OK,
                "TICKET CONSENT FETCHED SUCCESSFULLY",
                consent);
    }


    // ================= FETCH ALL SHOWS =================

    public ResponseEntity<ResponseStructure<List<Show>>> getAllShows() {

        List<Show> shows = showRepository.findAll();

        return response(
                HttpStatus.OK,
                "ALL SHOWS FETCHED SUCCESSFULLY",
                shows);
    }


    // ================= UPDATE SHOW STATUS =================

    public ResponseEntity<ResponseStructure<Show>> updateShowStatus(
            long showid, String status) {

        if (status == null || status.isBlank()) {
            throw new RuntimeException("Show status cannot be empty");
        }

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        show.setStatus(status.toUpperCase());

        Show updatedShow = showRepository.save(show);

        return response(
                HttpStatus.OK,
                "SHOW STATUS UPDATED SUCCESSFULLY",
                updatedShow);
    }


    // ================= FETCH SHOW OCCUPANCY =================

    public ResponseEntity<ResponseStructure<List<ShowOccupancyDto>>>
            getShowOccupancy() {

        List<Show> shows = showRepository.findAll();

        List<ShowOccupancyDto> occupancyList = new ArrayList<>();

        for (Show show : shows) {

            List<Seat> seats =
                    seatRepo.findByShow_Id(show.getId());

            int totalSeats = seats.size();
            int bookedSeats = 0;
            int availableSeats = 0;
            int lockedSeats = 0;

            for (Seat seat : seats) {

                String status = seat.getStatus();

                if ("booked".equalsIgnoreCase(status)) {

                    bookedSeats++;

                } else if ("available".equalsIgnoreCase(status)) {

                    String redisKey =
                            "lockseat:" + show.getId() + ":" + seat.getSeatno();

                    String lockedBy =
                            redisTemplate.opsForValue().get(redisKey);

                    if (lockedBy != null) {
                        lockedSeats++;
                    } else {
                        availableSeats++;
                    }
                }
            }

            double occupancyPercentage = totalSeats == 0
                    ? 0.0
                    : (bookedSeats * 100.0) / totalSeats;

            ShowOccupancyDto dto = new ShowOccupancyDto();

            dto.setShowid(show.getId());
            dto.setTotalSeats(totalSeats);
            dto.setBookedSeats(bookedSeats);
            dto.setAvailableSeats(availableSeats);

            // This DTO property currently represents locked seats.
            dto.setFrozenSeats(lockedSeats);

            dto.setOccupancyPercentage(
                    Math.round(occupancyPercentage * 100.0) / 100.0);

            occupancyList.add(dto);
        }

        return response(
                HttpStatus.OK,
                "SHOW OCCUPANCY STATISTICS FETCHED SUCCESSFULLY",
                occupancyList);
    }


    // ================= FETCH COMPLETE SEAT LAYOUT =================

    public ResponseEntity<ResponseStructure<SeatLayoutDto>>
            getCompleteSeatLayout(long showid) {

        Show show = showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        List<Seat> seats =
                seatRepo.findByShow_Id(showid);

        Map<String, List<Seat>> groupedSeats = new TreeMap<>();

        for (Seat seat : seats) {

            String rowName =
                    seat.getSeatno().replaceAll("[0-9]", "");

            groupedSeats.computeIfAbsent(
                    rowName,
                    k -> new ArrayList<>()).add(seat);
        }

        List<SeatRowDto> rows = new ArrayList<>();

        for (Map.Entry<String, List<Seat>> entry
                : groupedSeats.entrySet()) {

            List<Seat> rowSeats = entry.getValue();

            rowSeats.sort(Comparator.comparingInt(
                    seat -> Integer.parseInt(
                            seat.getSeatno().replaceAll("[^0-9]", ""))));

            List<SeatLayoutSeatDto> seatList = new ArrayList<>();

            for (Seat seat : rowSeats) {

                SeatLayoutSeatDto seatDto =
                        new SeatLayoutSeatDto();

                seatDto.setSeatno(seat.getSeatno());
                seatDto.setCategory(seat.getCategory());

                String status = seat.getStatus();

                String redisKey =
                        "lockseat:" + showid + ":" + seat.getSeatno();

                String lockedBy =
                        redisTemplate.opsForValue().get(redisKey);

                if (lockedBy != null) {
                    status = "locked";
                }

                seatDto.setStatus(status);

                seatList.add(seatDto);
            }

            SeatRowDto rowDto = new SeatRowDto();

            rowDto.setRowName(entry.getKey());
            rowDto.setSeats(seatList);

            rows.add(rowDto);
        }

        SeatLayoutDto layoutDto = new SeatLayoutDto();

        layoutDto.setShowid(show.getId());
        layoutDto.setTotalSeats(seats.size());
        layoutDto.setRows(rows);

        return response(
                HttpStatus.OK,
                "COMPLETE SEAT LAYOUT FETCHED SUCCESSFULLY",
                layoutDto);
    }


    // ================= FETCH BOOKED SEATS =================

    public ResponseEntity<ResponseStructure<List<SeatLayoutSeatDto>>>
            getBookedSeats(long showid) {

        showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        List<Seat> seats =
                seatRepo.findByShow_IdAndStatus(showid, "booked");

        List<SeatLayoutSeatDto> bookedSeats = new ArrayList<>();

        for (Seat seat : seats) {

            SeatLayoutSeatDto dto =
                    new SeatLayoutSeatDto();

            dto.setSeatno(seat.getSeatno());
            dto.setCategory(seat.getCategory());
            dto.setStatus("booked");

            bookedSeats.add(dto);
        }

        return response(
                HttpStatus.OK,
                "BOOKED SEATS FETCHED SUCCESSFULLY",
                bookedSeats);
    }


    // ================= FETCH REDIS LOCKED SEATS =================

    public ResponseEntity<ResponseStructure<List<SeatLayoutSeatDto>>>
            getLockedSeats(long showid) {

        showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        Set<String> lockedKeys =
                redisTemplate.keys("lockseat:" + showid + ":*");

        List<SeatLayoutSeatDto> lockedSeats = new ArrayList<>();

        if (lockedKeys != null) {

            for (String key : lockedKeys) {

                String seatno = key.substring(
                        ("lockseat:" + showid + ":").length());

                List<Seat> seats =
                        seatRepo.findByShow_IdAndSeatnoIn(
                                showid,
                                List.of(seatno));

                if (!seats.isEmpty()) {

                    Seat seat = seats.get(0);

                    SeatLayoutSeatDto dto =
                            new SeatLayoutSeatDto();

                    dto.setSeatno(seat.getSeatno());
                    dto.setCategory(seat.getCategory());
                    dto.setStatus("locked");

                    lockedSeats.add(dto);
                }
            }
        }

        return response(
                HttpStatus.OK,
                "LOCKED SEATS FETCHED SUCCESSFULLY",
                lockedSeats);
    }


    // ================= FETCH ALL SEAT STATUSES =================

    public ResponseEntity<ResponseStructure<List<SeatLayoutSeatDto>>>
            getSeatStatus(long showid) {

        showRepository.findById(showid)
                .orElseThrow(() -> new ShowNotFoundException(
                        "Show not found with ID: " + showid));

        List<Seat> seats =
                seatRepo.findByShow_Id(showid);

        List<SeatLayoutSeatDto> seatStatusList =
                new ArrayList<>();

        for (Seat seat : seats) {

            SeatLayoutSeatDto dto =
                    new SeatLayoutSeatDto();

            dto.setSeatno(seat.getSeatno());
            dto.setCategory(seat.getCategory());

            String status = seat.getStatus();

            String redisKey =
                    "lockseat:" + showid + ":" + seat.getSeatno();

            String lockedBy =
                    redisTemplate.opsForValue().get(redisKey);

            if (lockedBy != null) {
                status = "locked";
            }

            dto.setStatus(status);

            seatStatusList.add(dto);
        }

        return response(
                HttpStatus.OK,
                "SEAT STATUS FETCHED SUCCESSFULLY",
                seatStatusList);
    }
}
