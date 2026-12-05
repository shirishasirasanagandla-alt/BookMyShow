
package com.alpha.theaterservice.dto;

import java.sql.Time;

import java.time.LocalDate;

public class ConfirmTicketConsent {

    private String movieName;
    private LocalDate date;
    private Time time;
    private String language;

    private int noOfSeats;
    private String SeatNoAndCategory;

    private int ticketPrice;
    private int ConvinienceFees;

    private String TheaterName;
    private int ScreenNo;
    private int TotalPrice;

    private String Custno;
   
    private long CustomerMobNo;

    // Default Constructor
    public ConfirmTicketConsent() {
    }

    // Movie Name
    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }

    // Date
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    // Time
    public Time getTime() {
        return time;
    }

    public void setTime(Time time) {
        this.time = time;
    }

    // Language
    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    // Number of Seats
    public int getNoOfSeats() {
        return noOfSeats;
    }

    public void setNoOfSeats(int noOfSeats) {
        this.noOfSeats = noOfSeats;
    }

    // Seat Number and Category
    public String getSeatNoAndCategory() {
        return SeatNoAndCategory;
    }

    public void setSeatNoAndCategory(String seatNoAndCategory) {
        SeatNoAndCategory = seatNoAndCategory;
    }

    // Ticket Price
    public int getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(int ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    // Convenience Fees
    public int getConvinienceFees() {
        return ConvinienceFees;
    }

    public void setConvinienceFees(int convinienceFees) {
        ConvinienceFees = convinienceFees;
    }

    // Theatre Name
    public String getTheaterName() {
        return TheaterName;
    }

    public void setTheaterName(String theaterName) {
        TheaterName = theaterName;
    }

    // Screen Number
    public int getScreenNo() {
        return ScreenNo;
    }

    public void setScreenNo(int screenNo) {
        ScreenNo = screenNo;
    }

    // Total Price
    public int getTotalPrice() {
        return TotalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        TotalPrice = totalPrice;
    }

    // Customer Number
    public String getCustno() {
        return Custno;
    }

    public void setCustno(String custno) {
        Custno = custno;
    }

    // Customer Mobile Number
    public long getCustomerMobNo() {
        return CustomerMobNo;
    }

    public void setCustomerMobNo(long customerMobNo) {
        CustomerMobNo = customerMobNo;
    }
}
