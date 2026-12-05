package com.alpha.theaterservice.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.theaterservice.Entity.Movie;
import com.alpha.theaterservice.Entity.Seat;
import com.alpha.theaterservice.Entity.Show;
import com.alpha.theaterservice.Entity.Theatre;
import com.alpha.theaterservice.Exception.TheaterAlreadyExistWithContactException;
import com.alpha.theaterservice.Exception.TheatreNotFoundException;
import com.alpha.theaterservice.dto.ConfirmTicketConsent;
import com.alpha.theaterservice.dto.CreateShowDto;
import com.alpha.theaterservice.dto.CreateTheaterDto;
import com.alpha.theaterservice.dto.ResponseStructure;
import com.alpha.theaterservice.dto.SeatLayoutDto;
import com.alpha.theaterservice.dto.SeatLayoutSeatDto;
import com.alpha.theaterservice.dto.ShowOccupancyDto;
import com.alpha.theaterservice.dto.TheaterBookingRequestDto;
import com.alpha.theaterservice.dto.UpdateMovie;
import com.alpha.theaterservice.dto.UpdateShowDto;
import com.alpha.theaterservice.dto.UpdateTheaterDto;
import com.alpha.theaterservice.service.AdminService;
import com.alpha.theaterservice.service.TheatreService;

@RestController
@RequestMapping("/theatre")
public class TheatreController {

    @Autowired
    private TheatreService theatreService;

    @Autowired
    private AdminService adminService;

    // =====================================================
    // 1. CREATE THEATRE
    // POST http://localhost:8046/theatre/create
    // =====================================================
    @PostMapping("/create")
    public ResponseEntity<ResponseStructure<Theatre>> createTheatre(
            @RequestBody CreateTheaterDto dto)
            throws TheaterAlreadyExistWithContactException {

        return theatreService.createAccount(dto);
    }

    // =====================================================
    // 2. GET THEATRE BY ID
    // GET http://localhost:8046/theatre/get/1
    // =====================================================
    @GetMapping("/get/{id}")
    public ResponseEntity<ResponseStructure<Theatre>> getTheatre(
            @PathVariable long id)
            throws TheatreNotFoundException {

        return theatreService.findTheaterById(id);
    }

    // =====================================================
    // 3. DELETE THEATRE BY ID
    // DELETE http://localhost:8046/theatre/delete/1
    // =====================================================
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseStructure<String>> deleteTheatre(
            @PathVariable long id)
            throws TheatreNotFoundException {

        return theatreService.deleteTheaterById(id);
    }

    // =====================================================
    // 4. FIND ALL MOVIES
    // GET http://localhost:8046/theatre/allMovies
    // =====================================================
    @GetMapping("/allMovies")
    public ResponseEntity<ResponseStructure<List<Movie>>> findAllMovies() {

        return adminService.findAllMovies();
    }
//    UpdateMovie
//    http://localhost:8046/theatre/movie/update/1
    @PutMapping("/movie/update/{movieId}")
    public ResponseEntity<Movie> updateMovie(
            @PathVariable long movieId,
            @RequestBody UpdateMovie updateMovie) {

        Movie updatedMovie = theatreService.updateMovie(movieId, updateMovie);

        return ResponseEntity.ok(updatedMovie);
    }

    // =====================================================
    // 5. CREATE SHOW
    // POST http://localhost:8046/theatre/createShow?theaterid=1
    // =====================================================
    @PostMapping("/createShow")
    public ResponseEntity<ResponseStructure<Show>> createNewShow(
            @RequestParam long theaterid,
            @RequestBody CreateShowDto showdto) {

        return theatreService.createNewShow(theaterid, showdto);
    }

    // =====================================================
    // 6. GENERATE SEATS FOR EXISTING SHOW
    // POST http://localhost:8046/theatre/generateSeats?showid=1
    // =====================================================
    @PostMapping("/generateSeats")
    public ResponseEntity<ResponseStructure<String>> generateSeatsForExistingShow(
            @RequestParam long showid) {

        return theatreService.generateSeatsForExistingShow(showid);
    }

    // =====================================================
    // 7. FIND ALL PLAYING SHOWS
    // GET http://localhost:8046/theatre/findAllPlayingShows?theaterid=1
    // =====================================================
    @GetMapping("/findAllPlayingShows")
    public ResponseEntity<ResponseStructure<List<Show>>> findAllPlayingShows(
            @RequestParam long theaterid) {

        return theatreService.findAllPlayingShows(theaterid);
    }

    // =====================================================
    // 8. FIND SHOW BY ID
    // GET http://localhost:8046/theatre/Findshow?showid=1
    // =====================================================
    @GetMapping("/Findshow")
    public ResponseEntity<ResponseStructure<Show>> findShow(
            @RequestParam long showid) {

        return theatreService.findShow(showid);
    }

    // =====================================================
    // 9. UPDATE SHOW
    // PUT http://localhost:8046/theatre/updateShow?showid=1
    // =====================================================
    @PutMapping("/updateShow")
    public ResponseEntity<ResponseStructure<Show>> updateShow(
            @RequestParam long showid,
            @RequestBody UpdateShowDto dto) {

        return theatreService.updateShow(showid, dto);
    }

    // =====================================================
    // 10. UPDATE THEATRE ACCOUNT
    // PATCH http://localhost:8046/theatre/updateAccount?theaterid=1
    // =====================================================
    @PatchMapping("/updateAccount")
    public ResponseEntity<ResponseStructure<Theatre>> updateTheater(
            @RequestParam long theaterid,
            @RequestBody UpdateTheaterDto dto) {

        return theatreService.updateTheater(theaterid, dto);
    }

    // =====================================================
    // 11. FIND MOVIE BY NAME
    // GET http://localhost:8046/theatre/findMovie?moviename=Pushpa
    // =====================================================
    @GetMapping("/findMovie")
    public ResponseEntity<ResponseStructure<List<Movie>>> findMovie(
            @RequestParam String moviename) {

        return theatreService.findMovie(moviename);
    }

    // =====================================================
    // 12. FIND THEATRES BY MOVIE, LANGUAGE AND DATE
    // GET http://localhost:8046/theatre/buytickets?moviename=Pushpa&language=Telugu&date=2026-12-01
    // =====================================================
    @GetMapping("/buytickets")
    public ResponseEntity<ResponseStructure<List<Theatre>>> findTheatersByMovieLanguageAndDate(
            @RequestParam String moviename,
            @RequestParam String language,
            @RequestParam LocalDate date) {

        return theatreService.findTheatersByMovieLanguageAndDate(
                moviename, language, date);
    }

    // =====================================================
    // 13. SELECT AVAILABLE DATABASE SEATS
    // GET http://localhost:8046/theatre/selectSeats?showid=1
    // =====================================================
    @GetMapping("/selectSeats")
    public ResponseEntity<ResponseStructure<List<Seat>>> selectSeats(
            @RequestParam long showid) {

        return theatreService.selectSeats(showid);
    }

    // =====================================================
    // 14. LOCK SEATS IN REDIS (2 MINUTES)
    // POST http://localhost:8046/theatre/bookSeats
    // JSON: {"showid":1,"custid":1,"seats":["A1","A2"]}
    // =====================================================
    @PostMapping("/bookSeats")
    public ResponseEntity<ResponseStructure<ConfirmTicketConsent>> lockSeat(
            @RequestBody TheaterBookingRequestDto dto) {

        return theatreService.lockSeat(dto);
    }

    // =====================================================
    // 15. ALTERNATIVE REDIS SEAT LOCKING ENDPOINT
    // POST http://localhost:8046/theatre/lockSeats
    // JSON: {"showid":1,"custid":1,"seats":["A1","A2"]}
    // =====================================================
    @PostMapping("/lockSeats")
    public ResponseEntity<ResponseStructure<ConfirmTicketConsent>> lockSeats(
            @RequestBody TheaterBookingRequestDto dto) {

        return theatreService.lockSeat(dto);
    }

    // =====================================================
    // 16. DELETE SHOW
    // DELETE http://localhost:8046/theatre/show/delete?theaterid=1&showid=1
    // =====================================================
    @DeleteMapping("/show/delete")
    public ResponseEntity<ResponseStructure<String>> deleteShow(
            @RequestParam long theaterid,
            @RequestParam long showid) {

        return theatreService.deleteShow(theaterid, showid);
    }

    // =====================================================
    // 17. FIND SHOWS BY THEATRE
    // GET http://localhost:8046/theatre/show/findbymovie?theaterid=1
    // =====================================================
    @GetMapping("/show/findbymovie")
    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByMovie(
            @RequestParam long theaterid) {

        return theatreService.findShowsByMovie(theaterid);
    }

    // =====================================================
    // 18. FIND SHOWS BY DATE
    // GET http://localhost:8046/theatre/show/findbydate?theaterid=1&date=2026-12-01
    // =====================================================
    @GetMapping("/show/findbydate")
    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByDate(
            @RequestParam long theaterid,
            @RequestParam LocalDate date) {

        return theatreService.findShowsByDate(theaterid, date);
    }

    // =====================================================
    // 19. FIND SHOWS BY SCREEN
    // GET http://localhost:8046/theatre/show/findbyscreen?theaterid=1&screennumber=1
    // =====================================================
    @GetMapping("/show/findbyscreen")
    public ResponseEntity<ResponseStructure<List<Show>>> findShowsByScreen(
            @RequestParam long theaterid,
            @RequestParam int screennumber) {

        return theatreService.findShowsByScreen(theaterid, screennumber);
    }

    // =====================================================
    // 20. GET SHOW DETAILS
    // GET http://localhost:8046/theatre/show/getshowdetails?theaterid=1&showid=1
    // =====================================================
    @GetMapping("/show/getshowdetails")
    public ResponseEntity<ResponseStructure<Show>> getShowDetails(
            @RequestParam long theaterid,
            @RequestParam long showid) {

        return theatreService.getShowDetails(theaterid, showid);
    }

    // =====================================================
    // 21. GET CONFIRM TICKET CONSENT
    // GET http://localhost:8046/theatre/confirmticket/1
    // =====================================================
    @GetMapping("/confirmticket/{customerId}")
    public ResponseEntity<ResponseStructure<ConfirmTicketConsent>> getConfirmTicketConsent(
            @PathVariable long customerId) {

        return theatreService.getConfirmTicketConsent(customerId);
    }

    // =====================================================
    // 22. GET ALL SHOWS
    // GET http://localhost:8046/theatre/show/getAllShows
    // =====================================================
    @GetMapping("/show/getAllShows")
    public ResponseEntity<ResponseStructure<List<Show>>> getAllShows() {

        return theatreService.getAllShows();
    }

    // =====================================================
    // 23. UPDATE SHOW STATUS
    // PATCH http://localhost:8046/theatre/show/updateStatus?showid=1&status=ACTIVE
    // =====================================================
    @PatchMapping("/show/updateStatus")
    public ResponseEntity<ResponseStructure<Show>> updateShowStatus(
            @RequestParam int showid,
            @RequestParam String status) {

        return theatreService.updateShowStatus(showid, status);
    }

    // =====================================================
    // 24. GET SHOW OCCUPANCY
    // GET http://localhost:8046/theatre/show/occupancy
    // =====================================================
    @GetMapping("/show/occupancy")
    public ResponseEntity<ResponseStructure<List<ShowOccupancyDto>>> getShowOccupancy() {

        return theatreService.getShowOccupancy();
    }

    // =====================================================
    // 25. GET COMPLETE SEAT LAYOUT
    // GET http://localhost:8046/theatre/show/seatlayout?showid=1
    // =====================================================
    @GetMapping("/show/seatlayout")
    public ResponseEntity<ResponseStructure<SeatLayoutDto>> getCompleteSeatLayout(
            @RequestParam long showid) {

        return theatreService.getCompleteSeatLayout(showid);
    }

    // =====================================================
    // 26. GET BOOKED SEATS
    // GET http://localhost:8046/theatre/show/bookedseats?showid=1
    // =====================================================
    @GetMapping("/show/bookedseats")
    public ResponseEntity<ResponseStructure<List<SeatLayoutSeatDto>>> getBookedSeats(
            @RequestParam long showid) {

        return theatreService.getBookedSeats(showid);
    }

    // =====================================================
    // 27. GET TEMPORARILY LOCKED SEATS FROM REDIS
    // GET http://localhost:8046/theatre/show/lockedseats?showid=1
    // =====================================================
    @GetMapping("/show/lockedseats")
    public ResponseEntity<ResponseStructure<List<SeatLayoutSeatDto>>> getLockedSeats(
            @RequestParam long showid) {

        return theatreService.getLockedSeats(showid);
    }

    // =====================================================
    // 28. GET ALL SEATS WITH CURRENT STATUS
    // GET http://localhost:8046/theatre/show/seatstatus?showid=1
    // =====================================================
    @GetMapping("/show/seatstatus")
    public ResponseEntity<ResponseStructure<List<SeatLayoutSeatDto>>> getSeatStatus(
            @RequestParam long showid) {

        return theatreService.getSeatStatus(showid);
    }

}