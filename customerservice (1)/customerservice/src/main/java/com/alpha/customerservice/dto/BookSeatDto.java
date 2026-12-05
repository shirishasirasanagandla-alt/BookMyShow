package com.alpha.customerservice.dto;

import java.util.List;

public class BookSeatDto {

    private long custid;
    private long showid;
    private List<String> seats;

    public long getCustid() {
        return custid;
    }

    public void setCustid(long custid) {
        this.custid = custid;
    }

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
}