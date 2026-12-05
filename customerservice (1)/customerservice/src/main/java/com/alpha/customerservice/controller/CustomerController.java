
package com.alpha.customerservice.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.alpha.customerservice.Entity.Customer;
import com.alpha.customerservice.Entity.Ticket;

import com.alpha.customerservice.dto.AvailableSeatsResponseDto;
import com.alpha.customerservice.dto.BookSeatDto;
import com.alpha.customerservice.dto.BookTicketRequestDto;
import com.alpha.customerservice.dto.BookingResponseDto;
import com.alpha.customerservice.dto.CancelTicketRequestDto;
import com.alpha.customerservice.dto.CreateCustomerDto;
import com.alpha.customerservice.dto.MovieResponseDto;
import com.alpha.customerservice.dto.ResponseStructure;
import com.alpha.customerservice.dto.SeatResponseDto;
import com.alpha.customerservice.dto.TheatreResponseDto;
import com.alpha.customerservice.dto.TicketHistoryDto;
import com.alpha.customerservice.service.CustomerService;
import com.alpha.theaterservice.dto.TicketCancellationDetailsDto;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;


    // ==================================================
    // 1. CREATE CUSTOMER ACCOUNT
    // POST
    // URL: http://localhost:8036/customer/createAccount
    // ==================================================
    @PostMapping("/createAccount")
    public ResponseEntity<ResponseStructure<Customer>> createAccount(
            @RequestBody @Valid CreateCustomerDto dto) {

        return customerService.createAccount(dto);
    }


    // ==================================================
    // 2. GET CUSTOMER BY ID
    // GET
    // URL: http://localhost:8036/customer/getCustomer?id=1
    // ==================================================
    @GetMapping("/getCustomer")
    public ResponseEntity<ResponseStructure<Customer>> getCustomer(
            @RequestParam long id) {

        return customerService.getCustomer(id);
    }


    // ==================================================
    // 3. DELETE CUSTOMER
    // DELETE
    // URL: http://localhost:8036/customer/deleteCustomer?id=1
    // ==================================================
    @DeleteMapping("/deleteCustomer")
    public ResponseEntity<ResponseStructure<String>> deleteCustomer(
            @RequestParam long id) {

        return customerService.deleteCustomer(id);
    }


    // ==================================================
    // 4. FIND MOVIE
    // GET
    // URL: http://localhost:8036/customer/findMovie?moviename=Pushpa
    // ==================================================
    @GetMapping("/findMovie")
    public ResponseStructure<List<MovieResponseDto>> findMovie(
            @RequestParam String moviename) {

        return customerService.findMovie(moviename);
    }


    // ==================================================
    // 5. SAVE TICKET
    // POST
    // URL: http://localhost:8036/customer/saveTicket?customerid=1&showid=11&seatno=A1&totalamount=250
    // ==================================================
    @PostMapping("/saveTicket")
    public ResponseEntity<ResponseStructure<Ticket>> saveTicket(
            @RequestParam long customerid,
            @RequestParam long showid,
            @RequestParam String seatno,
            @RequestParam String totalamount) {

        return customerService.saveTicket(
                customerid, showid, seatno, totalamount);
    }


    // ==================================================
    // 6. FIND THEATERS BY MOVIE, LANGUAGE AND DATE
    // GET
    // URL: http://localhost:8036/customer/findTheaters?moviename=Pushpa&language=Telugu&date=2026-12-05
    // ==================================================
    @GetMapping("/findTheaters")
    public ResponseEntity<ResponseStructure<List<TheatreResponseDto>>>
    findTheatersByMovieAndLanguageAndDate(
            @RequestParam String moviename,
            @RequestParam String language,
            @RequestParam LocalDate date) {

        ResponseStructure<List<TheatreResponseDto>> response =
                customerService.findTheatersByMovieAndLanguageAndDate(
                        moviename, language, date);

        return ResponseEntity.ok(response);
    }


    // ==================================================
    // 7. SELECT SEATS
    // GET
    // URL: http://localhost:8036/customer/selectSeats?showid=11
    // ==================================================
    @GetMapping("/selectSeats")
    public SeatResponseDto[] selectseat(
            @RequestParam long showid) {

        return customerService.selectseat(showid);
    }


    // ==================================================
    // 8. BUY / TEMPORARILY LOCK ONE SEAT
    // GET
    // URL: http://localhost:8036/customer/buyticket?customerid=1&showid=11&seatno=A1
    // ==================================================
    @GetMapping("/buyticket")
    public ResponseEntity<ResponseStructure<String>> buyTicket(
            @RequestParam long customerid,
            @RequestParam long showid,
            @RequestParam String seatno) {

        return customerService.buyTickets(customerid, showid, seatno);
    }


    // ==================================================
    // 9. LOCK SEATS USING DTO
    // POST
    // URL: http://localhost:8036/customer/bookSeat
    // ==================================================
    @PostMapping("/bookSeat")
    public ResponseEntity<ResponseStructure<String>> bookSeat(
            @RequestBody BookSeatDto dto) {

        return customerService.bookSeat(dto);
    }


    // ==================================================
    // 10. TICKET PAYMENT
    // POST
    // URL: http://localhost:8036/customer/bookTicket/payment?ticketid=102
    // ==================================================
    @PostMapping("/bookTicket/payment")
    public ResponseEntity<Ticket> bookTicketPayment(
            @RequestParam int ticketid) {

        Ticket ticket =
                customerService.bookTicketPayment(ticketid);

        return new ResponseEntity<>(ticket, HttpStatus.OK);
    }


    // ==================================================
    // 11. BUY TICKET WITH TEMPORARY REDIS LOCK
    // POST
    // URL: http://localhost:8036/customer/buyTicket
    // ==================================================
    @PostMapping("/buyTicket")
    public BookingResponseDto buyTicket(
            @RequestBody BookTicketRequestDto dto) {

        return customerService.buyTicket(dto);
    }


    // ==================================================
    // 12. GET AVAILABLE SEATS AFTER REDIS CHECK
    // GET
    // URL: http://localhost:8036/customer/availableSeats?showid=11
    // ==================================================
    @GetMapping("/availableSeats")
    public ResponseEntity<ResponseStructure<AvailableSeatsResponseDto>>
    getAvailableSeatsAfterRedisCheck(
            @RequestParam long showid) {

        return customerService.getAvailableSeatsAfterRedisCheck(showid);
    }


    // ==================================================
    // 13. GET TICKET PURCHASE HISTORY
    // GET
    // URL: http://localhost:8036/customer/ticketpurchase/history?custmorid=1
    // ==================================================
    @GetMapping("/ticketpurchase/history")
    public ResponseEntity<ResponseStructure<List<TicketHistoryDto>>> getTicketPurchaseHistory(
            @RequestParam("custmorid") Long customerid) {

        return customerService.getTicketPurchaseHistory(customerid);
    }


    // ==================================================
    // 14. FIND TICKET BY TICKET ID
    // GET
    // URL: http://localhost:8036/customer/ticketpurchase/find?ticketid=102
    // ==================================================
    @GetMapping("/ticketpurchase/find")
    public ResponseEntity<ResponseStructure<Ticket>> findTicket(
            @RequestParam("ticketid") int ticketid) {

        return customerService.findTicket(ticketid);
    }


    // ==================================================
    // 15. GET UPCOMING TICKETS
    // GET
    // URL: http://localhost:8036/customer/ticketpurchase/upcoming?custid=1
    // ==================================================
    @GetMapping("/ticketpurchase/upcoming")
    public ResponseEntity<ResponseStructure<List<Ticket>>> getUpcomingTickets(
            @RequestParam("custid") long customerid) {

        return customerService.getUpcomingTickets(customerid);
    }


    // ==================================================
    // 16. GET TICKET STATUS
    // GET
    // URL: http://localhost:8036/customer/ticketpurchase/status?ticketid=102
    // ==================================================
    @GetMapping("/ticketpurchase/status")
    public ResponseEntity<ResponseStructure<String>> getTicketStatus(
            @RequestParam("ticketid") int ticketid) {

        return customerService.getTicketStatus(ticketid);
    }
 // ==================================================
 // 17. CANCEL TICKET
 // POST
 // URL: http://localhost:8036/customer/ticket/cancel
 // ==================================================
 @PostMapping("/ticket/cancel")
 public ResponseEntity<ResponseStructure<String>> cancelTicket(
         @RequestBody CancelTicketRequestDto dto) {

     return customerService.cancelTicket(dto.getTicketid());
 }
// CANCELLATION TICKET DETAILS
// http://localhost:8036/customer/ticket/cancellation/details?ticketid=253
 @GetMapping("/ticket/cancellation/details")
 public ResponseEntity<ResponseStructure<TicketCancellationDetailsDto>>
 getCancellationDetails(@RequestParam long ticketid) {

     return customerService.getCancellationDetails(ticketid);
 }
// TICKET REFUND STATUS
// http://localhost:8036/customer/ticket/refund/status?ticketid=253
 @GetMapping("/ticket/refund/status")
 public ResponseEntity<ResponseStructure<String>> getRefundStatus(
         @RequestParam long ticketid) {

     return customerService.getRefundStatus(ticketid);
 }

}