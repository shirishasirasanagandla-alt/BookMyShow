package com.alpha.customerservice.dto;

import java.util.List;

public class AvailableSeatsResponseDto {

    private long showId;

    private List<SeatResponseDto> availableSeats;

    private int availableSeatCount;

    private int frozenSeatCount;


    public long getShowId() {
        return showId;
    }

    public void setShowId(long showId) {
        this.showId = showId;
    }


    public List<SeatResponseDto> getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(List<SeatResponseDto> availableSeats) {
        this.availableSeats = availableSeats;
    }


    public int getAvailableSeatCount() {
        return availableSeatCount;
    }

    public void setAvailableSeatCount(int availableSeatCount) {
        this.availableSeatCount = availableSeatCount;
    }


    public int getFrozenSeatCount() {
        return frozenSeatCount;
    }

    public void setFrozenSeatCount(int frozenSeatCount) {
        this.frozenSeatCount = frozenSeatCount;
    }
}