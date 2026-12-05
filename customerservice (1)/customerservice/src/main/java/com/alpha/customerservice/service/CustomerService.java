package com.alpha.customerservice.service;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.alpha.customerservice.Entity.Customer;
import com.alpha.customerservice.Entity.Ticket;
import com.alpha.customerservice.dto.*;
import com.alpha.customerservice.repository.CustomerRepository;
import com.alpha.customerservice.repository.TicketRepository;
import com.alpha.theaterservice.dto.TicketCancellationDetailsDto;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // =========================================================
    // 1. CREATE CUSTOMER ACCOUNT
    // =========================================================

    public ResponseEntity<ResponseStructure<Customer>> createAccount(
            CreateCustomerDto dto) {

        Customer customer = new Customer();

        customer.setName(dto.getName());
        customer.setMail(dto.getMail());
        customer.setPhonenumber(dto.getPhonenumber());
        customer.setAge(dto.getAge());
        customer.setGender(dto.getGender());
        customer.setTicket(new ArrayList<>());

        Customer savedCustomer = customerRepository.save(customer);

        ResponseStructure<Customer> response = new ResponseStructure<>();

        response.setStatusCode(201);
        response.setMessage("CUSTOMER ACCOUNT CREATED SUCCESSFULLY");
        response.setData(savedCustomer);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // =========================================================
    // 2. GET CUSTOMER BY ID
    // =========================================================

    public ResponseEntity<ResponseStructure<Customer>> getCustomer(long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        ResponseStructure<Customer> response = new ResponseStructure<>();

        response.setStatusCode(200);
        response.setMessage("CUSTOMER FETCHED SUCCESSFULLY");
        response.setData(customer);

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // 3. DELETE CUSTOMER
    // =========================================================

    public ResponseEntity<ResponseStructure<String>> deleteCustomer(long id) {

        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found");
        }

        customerRepository.deleteById(id);

        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatusCode(200);
        response.setMessage("CUSTOMER DELETED SUCCESSFULLY");
        response.setData("Customer ID " + id + " deleted");

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // 4. FIND MOVIE
    // =========================================================

    public ResponseStructure<List<MovieResponseDto>> findMovie(
            String moviename) {

        String url = "http://localhost:8046/theatre/findMovie?moviename="
                + moviename;

        ResponseEntity<ResponseStructure<List<MovieResponseDto>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<ResponseStructure<List<MovieResponseDto>>>() {
                        }
                );

        return response.getBody();
    }

    // =========================================================
    // 5. GET SHOW DETAILS
    // =========================================================

    public ShowResponseDto getShowDetails(long showid) {

        String url = "http://localhost:8046/theatre/Findshow?showid="
                + showid;

        ResponseEntity<ResponseStructure<ShowResponseDto>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<ResponseStructure<ShowResponseDto>>() {
                        }
                );

        if (response.getBody() == null
                || response.getBody().getData() == null) {

            throw new RuntimeException("Show details not found");
        }

        return response.getBody().getData();
    }

    // =========================================================
    // 6. SAVE TICKET
    // =========================================================

    public ResponseEntity<ResponseStructure<Ticket>> saveTicket(
            long customerid,
            long showid,
            String seatno,
            String totalamount) {

        // Find customer
        Customer customer = customerRepository.findById(customerid)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Fetch show details from Theater Service
        ShowResponseDto show = getShowDetails(showid);

        // Create ticket
        Ticket ticket = new Ticket();

        ticket.setUsername(customer.getName());
        ticket.setMoviename(show.getTitle());
        ticket.setSeatno(seatno);
        ticket.setShowtime(show.getTime().toLocalTime());
        ticket.setScreennumber(String.valueOf(show.getScreennumber()));
        ticket.setTotalamount(totalamount);
        ticket.setDate(show.getDate());
        ticket.setLanguage(show.getLanguage());
        ticket.setBookingdate(LocalDate.now());
        ticket.setCustomer(customer);

        // Save ticket in database
        Ticket savedTicket = ticketRepository.save(ticket);

        // Prepare response
        ResponseStructure<Ticket> response = new ResponseStructure<>();

        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("TICKET SAVED SUCCESSFULLY");
        response.setData(savedTicket);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // =========================================================
    // 7. FIND THEATERS BY MOVIE, LANGUAGE AND DATE
    // =========================================================

    public ResponseStructure<List<TheatreResponseDto>>
            findTheatersByMovieAndLanguageAndDate(
                    String moviename,
                    String language,
                    LocalDate date) {

        String url = "http://localhost:8046/theatre/buytickets"
                + "?moviename=" + moviename
                + "&language=" + language
                + "&date=" + date;

        ResponseEntity<ResponseStructure<List<TheatreResponseDto>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<ResponseStructure<List<TheatreResponseDto>>>() {
                        }
                );

        return response.getBody();
    }

    // =========================================================
    // 8. SELECT SEATS FOR A SHOW
    // =========================================================

    public SeatResponseDto[] selectseat(long showid) {

        String url = "http://localhost:8046/theatre/selectSeats?showid="
                + showid;

        ResponseEntity<ResponseStructure<List<SeatResponseDto>>> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<ResponseStructure<List<SeatResponseDto>>>() {
                        }
                );

        if (response.getBody() == null
                || response.getBody().getData() == null) {

            return new SeatResponseDto[0];
        }

        List<SeatResponseDto> seats = response.getBody().getData();

        return seats.toArray(new SeatResponseDto[0]);
    }

    // =========================================================
    // 9. BUY TICKETS - CUSTOMER ID, SHOW ID, SEAT NUMBER
    //    FREEZE SEAT IN REDIS FOR 2 MINUTES
    // =========================================================

    public ResponseEntity<ResponseStructure<String>> buyTickets(
            long customerid,
            long showid,
            String seatno) {

        // Check customer
        Customer customer = customerRepository.findById(customerid)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Get seats from Theater Service
        SeatResponseDto[] seats = selectseat(showid);

        boolean seatExists = false;
        boolean seatAvailable = false;

        for (SeatResponseDto seat : seats) {

            if (seat.getSeatno().equalsIgnoreCase(seatno)) {

                seatExists = true;

                if ("available".equalsIgnoreCase(seat.getStatus())) {
                    seatAvailable = true;
                }

                break;
            }
        }

        if (!seatExists) {
            throw new RuntimeException("Seat does not exist for this show");
        }

        if (!seatAvailable) {
            throw new RuntimeException("Seat is not available");
        }

        // Redis key
        String redisKey = "lockseat:" + showid + ":" + seatno;

        // Freeze seat for 2 minutes
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(
                        redisKey,
                        String.valueOf(customer.getId()),
                        2,
                        TimeUnit.MINUTES
                );

        if (!Boolean.TRUE.equals(locked)) {
            throw new RuntimeException(
                    "Seat already selected by another customer");
        }

        // Prepare response
        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("SEAT FROZEN SUCCESSFULLY");
        response.setData("Seat " + seatno + " frozen for 2 minutes");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // =========================================================
    // 10. BOOK SEATS IN THE THEATER SERVICE
    //     THIS CHANGES SEAT STATUS IN THE DATABASE
    // =========================================================

    public ResponseEntity<ResponseStructure<String>> bookSeat(
            BookSeatDto dto) {

        ResponseStructure<String> response = new ResponseStructure<>();

        try {

            if (dto.getSeats() == null || dto.getSeats().isEmpty()) {

                response.setStatusCode(HttpStatus.BAD_REQUEST.value());
                response.setMessage("Please select at least one seat");
                response.setData(null);

                return new ResponseEntity<>(
                        response, HttpStatus.BAD_REQUEST);
            }

            String url = "http://localhost:8046/theatre/bookSeats?showid="
                    + dto.getShowid();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<List<String>> request =
                    new HttpEntity<>(dto.getSeats(), headers);

            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            response.setStatusCode(HttpStatus.OK.value());
            response.setMessage("SEATS BOOKED SUCCESSFULLY");
            response.setData("Selected seats: " + dto.getSeats());

            return new ResponseEntity<>(response, HttpStatus.OK);

        } catch (Exception e) {

            response.setStatusCode(HttpStatus.CONFLICT.value());
            response.setMessage("Unable to book seats");
            response.setData(e.getMessage());

            return new ResponseEntity<>(
                    response, HttpStatus.CONFLICT);
        }
    }

    // =========================================================
    // 11. GET TICKET PAYMENT DETAILS
    // =========================================================

    public Ticket bookTicketPayment(long ticketid) {

        return ticketRepository.findById(ticketid)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    // =========================================================
    // 12. BUY TICKET - REQUEST DTO VERSION
    //     PAYMENT / TICKET CREATION NOT IMPLEMENTED YET
    // =========================================================

    public BookingResponseDto buyTicket(BookTicketRequestDto dto) {

        throw new UnsupportedOperationException(
                "buyTicket payment flow is not implemented yet");
    }

    // =========================================================
    // 13. AVAILABLE SEATS - FILTER FROZEN SEATS USING REDIS
    // =========================================================

    public ResponseEntity<ResponseStructure<AvailableSeatsResponseDto>>
            getAvailableSeatsAfterRedisCheck(long showid) {

        // Get seats from Theater Service database
        SeatResponseDto[] seats = selectseat(showid);

        List<SeatResponseDto> availableSeats = new ArrayList<>();
        int frozenSeatCount = 0;

        if (seats != null) {

            for (SeatResponseDto seat : seats) {

                String redisKey = "lockseat:"
                        + showid + ":" + seat.getSeatno();

                Boolean frozen = redisTemplate.hasKey(redisKey);

                // Seat is frozen in Redis
                if (Boolean.TRUE.equals(frozen)) {

                    frozenSeatCount++;
                }

                // Seat is available in database and not frozen
                else if ("available".equalsIgnoreCase(seat.getStatus())) {

                    availableSeats.add(seat);
                }
            }
        }

        // Prepare available seats DTO
        AvailableSeatsResponseDto data =
                new AvailableSeatsResponseDto();

        data.setShowId(showid);
        data.setAvailableSeats(availableSeats);
        data.setAvailableSeatCount(availableSeats.size());
        data.setFrozenSeatCount(frozenSeatCount);

        // Prepare response
        ResponseStructure<AvailableSeatsResponseDto> response =
                new ResponseStructure<>();

        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("AVAILABLE SEATS FETCHED SUCCESSFULLY");
        response.setData(data);

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // 14. GET CUSTOMER TICKET PURCHASE HISTORY
    // =========================================================

    public ResponseEntity<ResponseStructure<List<TicketHistoryDto>>>
            getTicketPurchaseHistory(Long customerid) {

        // Check customer
        Customer customer = customerRepository.findById(customerid)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Fetch tickets from database
        List<Ticket> tickets =
                ticketRepository.findByCustomer_Id(customerid);

        // Convert Ticket entity to TicketHistoryDto
        List<TicketHistoryDto> history = tickets.stream()
                .map(ticket -> new TicketHistoryDto(
                        ticket.getId(),
                        ticket.getUsername(),
                        ticket.getMoviename(),
                        ticket.getSeatno(),
                        ticket.getShowtime(),
                        ticket.getScreennumber(),
                        ticket.getTotalamount(),
                        ticket.getDate(),
                        ticket.getLanguage(),
                        ticket.getBookingdate()
                ))
                .toList();

        // Prepare response
        ResponseStructure<List<TicketHistoryDto>> response =
                new ResponseStructure<>();

        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("TICKET PURCHASE HISTORY FETCHED SUCCESSFULLY");
        response.setData(history);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<Ticket>> findTicket(long ticketid) {

        // Find ticket by ID
        Ticket ticket = ticketRepository.findById(ticketid)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // Prepare response
        ResponseStructure<Ticket> response = new ResponseStructure<>();

        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("TICKET FETCHED SUCCESSFULLY");
        response.setData(ticket);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<List<Ticket>>> getUpcomingTickets(long customerid) {

        Customer customer = customerRepository.findById(customerid)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<Ticket> tickets = ticketRepository.findByCustomer_Id(customerid);

        LocalDate today = LocalDate.now();
        LocalTime currentTime = LocalTime.now();

        List<Ticket> upcomingTickets = tickets.stream()
                .filter(ticket ->
                        ticket.getDate().isAfter(today) ||
                        (ticket.getDate().isEqual(today) &&
                         ticket.getShowtime().isAfter(currentTime)))
                .toList();

        ResponseStructure<List<Ticket>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("UPCOMING TICKETS FETCHED SUCCESSFULLY");
        response.setData(upcomingTickets);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<List<Ticket>>> getUpcomingTickets(Long customerid) {

        Customer customer = customerRepository.findById(customerid)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<Ticket> tickets = ticketRepository.fetchTicketsByCustomer(customerid);

        ResponseStructure<List<Ticket>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("UPCOMING TICKETS FETCHED SUCCESSFULLY");
        response.setData(tickets);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<String>> getTicketStatus(long ticketid) {

        // 1. Find ticket
        Ticket ticket = ticketRepository.findById(ticketid)
                .orElseThrow(() -> new RuntimeException(
                        "Ticket not found with ID: " + ticketid));

        String status;

        // 2. Check if ticket is cancelled first
        if ("CANCELLED".equalsIgnoreCase(ticket.getStatus())) {

            status = "CANCELLED";

        } else {

            // 3. Get show date and time
            LocalDate showDate = ticket.getDate();
            LocalTime showTime = ticket.getShowtime();

            // 4. Combine date and time
            LocalDateTime showDateTime = LocalDateTime.of(showDate, showTime);

            // 5. Check show status
            if (showDateTime.isAfter(LocalDateTime.now())) {
                status = "UPCOMING";
            } else {
                status = "COMPLETED";
            }
        }

        // 6. Prepare response
        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatusCode(200);
        response.setMessage("TICKET STATUS FETCHED SUCCESSFULLY");
        response.setData(status);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<String>> cancelTicket(
            int ticketid) {

    	// 1. Find ticket
    	Ticket ticket = ticketRepository.findById((long)ticketid)
    	        .orElseThrow(() -> new RuntimeException(
    	                "Ticket not found with ID: " + ticketid));

        // 2. Check if already cancelled
        if ("CANCELLED".equalsIgnoreCase(ticket.getStatus())) {
            throw new RuntimeException("Ticket is already cancelled");
        }

        // 3. Check show date and time
        LocalDateTime showDateTime = LocalDateTime.of(
                ticket.getDate(),
                ticket.getShowtime()
        );

        // 4. Prevent cancellation after show starts
        if (!showDateTime.isAfter(LocalDateTime.now())) {
            throw new RuntimeException(
                    "Cannot cancel ticket after show has started");
        }

        // 5. Update status
        ticket.setStatus("CANCELLED");

        // 6. Save updated ticket
        ticketRepository.save(ticket);

        // 7. Prepare response
        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatusCode(200);
        response.setMessage("TICKET CANCELLED SUCCESSFULLY");
        response.setData("Ticket ID " + ticketid + " is CANCELLED");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<TicketCancellationDetailsDto>>
    getCancellationDetails(long ticketid) {

        // 1. Find ticket
        Ticket ticket = ticketRepository.findById(ticketid)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // 2. Check cancellation status
        if (!"CANCELLED".equalsIgnoreCase(ticket.getStatus())) {

            ResponseStructure<TicketCancellationDetailsDto> response =
                    new ResponseStructure<>();

            response.setStatusCode(409);
            response.setMessage("Ticket is not cancelled");
            response.setData(null);

            return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }

        // 3. Prepare cancellation details DTO
        TicketCancellationDetailsDto dto = new TicketCancellationDetailsDto();

        dto.setTicketid(ticket.getId());
        dto.setUsername(ticket.getUsername());
        dto.setMoviename(ticket.getMoviename());
        dto.setSeatno(ticket.getSeatno());
        dto.setShowdate(ticket.getDate());
        dto.setShowtime(ticket.getShowtime());
        dto.setTotalamount(ticket.getTotalamount());
        dto.setBookingdate(ticket.getBookingdate());
        dto.setStatus(ticket.getStatus());

        // 4. Cancellation date is not currently stored in your Ticket entity
        dto.setCancellationdate(null);

        // 5. Prepare response
        ResponseStructure<TicketCancellationDetailsDto> response =
                new ResponseStructure<>();

        response.setStatusCode(200);
        response.setMessage("TICKET CANCELLATION DETAILS FETCHED SUCCESSFULLY");
        response.setData(dto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<String>> getRefundStatus(long ticketid) {

        // 1. Find ticket
        Ticket ticket = ticketRepository.findById(ticketid)
                .orElseThrow(() -> new RuntimeException(
                        "Ticket not found with ID: " + ticketid));

        String refundStatus;

        // 2. Check ticket cancellation
        if ("CANCELLED".equalsIgnoreCase(ticket.getStatus())) {
            refundStatus = "PENDING";
        } else {
            refundStatus = "NOT_APPLICABLE";
        }

        // 3. Prepare response
        ResponseStructure<String> response = new ResponseStructure<>();

        response.setStatusCode(200);
        response.setMessage("REFUND STATUS FETCHED SUCCESSFULLY");
        response.setData(refundStatus);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
}