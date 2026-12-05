package com.alpha.theaterservice.dto;

import java.util.List;

public class SeatRowDto {

    private String rowName;
    private List<SeatLayoutSeatDto> seats;

    public String getRowName() {
        return rowName; 
    }

    public void setRowName(String rowName) {
        this.rowName = rowName;
    }

    public List<SeatLayoutSeatDto> getSeats() {
        return seats;
    }

    public void setSeats(List<SeatLayoutSeatDto> seats) {
        this.seats = seats;
    }

	
}