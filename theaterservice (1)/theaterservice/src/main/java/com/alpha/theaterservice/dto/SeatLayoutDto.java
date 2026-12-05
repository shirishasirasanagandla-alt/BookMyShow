package com.alpha.theaterservice.dto;

import java.util.List;

public class SeatLayoutDto {

    private long showid;
    private int totalSeats;
    private List<SeatRowDto> rows;

    public long getShowid() {
        return showid;
    }

    public void setShowid(long showid) {
        this.showid = showid;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public List<SeatRowDto> getRows() {
        return rows;
    }

    public void setRows(List<SeatRowDto> rows) {
        this.rows = rows;
    }
}