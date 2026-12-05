package com.alpha.theaterservice.dto;



import java.util.List;

public class TheaterBookingRequestDto {

    private long showid;

    private List<String> seats;
    private long custid;

	public long getShowid() {
		return showid;
	}

	public void setShowid(long showid) {
		this.showid = showid;
	}

	public List<String> getSeats() {
		return seats;
	}

	public void setSeats(List<String> seats) {
		this.seats = seats;
	}

	public long getCustid() {
		return custid;
	}

	public void setCustid(long custid) {
		this.custid = custid;
	}

   
}