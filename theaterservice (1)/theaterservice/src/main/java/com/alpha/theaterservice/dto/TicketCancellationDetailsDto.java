package com.alpha.theaterservice.dto;



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class TicketCancellationDetailsDto {

    private long ticketid;
    private String username;
    private String moviename;
    private String seatno;
    private LocalDate showdate;
    private LocalTime showtime;
    private String totalamount;
    private LocalDate bookingdate;
    private String status;
    private LocalDateTime cancellationdate;
	
	public long getTicketid() {
		return ticketid;
	}
	public void setTicketid(long ticketid) {
		this.ticketid = ticketid;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getMoviename() {
		return moviename;
	}
	public void setMoviename(String moviename) {
		this.moviename = moviename;
	}
	public String getSeatno() {
		return seatno;
	}
	public void setSeatno(String seatno) {
		this.seatno = seatno;
	}
	public LocalDate getShowdate() {
		return showdate;
	}
	public void setShowdate(LocalDate showdate) {
		this.showdate = showdate;
	}
	public LocalTime getShowtime() {
		return showtime;
	}
	public void setShowtime(LocalTime showtime) {
		this.showtime = showtime;
	}
	public String getTotalamount() {
		return totalamount;
	}
	public void setTotalamount(String totalamount) {
		this.totalamount = totalamount;
	}
	public LocalDate getBookingdate() {
		return bookingdate;
	}
	public void setBookingdate(LocalDate bookingdate) {
		this.bookingdate = bookingdate;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public LocalDateTime getCancellationdate() {
		return cancellationdate;
	}
	public void setCancellationdate(LocalDateTime cancellationdate) {
		this.cancellationdate = cancellationdate;
	}

    
}