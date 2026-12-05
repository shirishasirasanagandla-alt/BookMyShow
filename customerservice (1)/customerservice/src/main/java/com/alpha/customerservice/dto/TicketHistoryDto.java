package com.alpha.customerservice.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class TicketHistoryDto {

    private long ticketid;
    private String username;
    private String moviename;
    private String seatno;
    private LocalTime showtime;
    private String screennumber;
    private String totalamount;
    private LocalDate date;
    private String language;
    private LocalDate bookingdate;

    public TicketHistoryDto() {
    }

    public TicketHistoryDto(long ticketid, String username, String moviename,
            String seatno, LocalTime showtime, String screennumber,
            String totalamount, LocalDate date, String language,
            LocalDate bookingdate) {

        this.ticketid = ticketid;
        this.username = username;
        this.moviename = moviename;
        this.seatno = seatno;
        this.showtime = showtime;
        this.screennumber = screennumber;
        this.totalamount = totalamount;
        this.date = date;
        this.language = language;
        this.bookingdate = bookingdate;
    }

    public long getTicketid() {
        return ticketid;
    }

    public String getUsername() {
        return username;
    }

    public String getMoviename() {
        return moviename;
    }

    public String getSeatno() {
        return seatno;
    }

    public LocalTime getShowtime() {
        return showtime;
    }

    public String getScreennumber() {
        return screennumber;
    }

    public String getTotalamount() {
        return totalamount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getLanguage() {
        return language;
    }

    public LocalDate getBookingdate() {
        return bookingdate;
    }
}
