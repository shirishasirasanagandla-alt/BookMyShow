package com.alpha.theaterservice.dto;



public class ShowOccupancyDto {

    private long showid;
    private int totalSeats;
    private int bookedSeats;
    private int availableSeats;
    private double occupancyPercentage;
    private int frozenSeats;

    public int getFrozenSeats() {
        return frozenSeats;
    }

    public void setFrozenSeats(int frozenSeats) {
        this.frozenSeats = frozenSeats;
    }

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

    public int getBookedSeats() {
        return bookedSeats;
    }

    public void setBookedSeats(int bookedSeats) {
        this.bookedSeats = bookedSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public double getOccupancyPercentage() {
        return occupancyPercentage;
    }

    public void setOccupancyPercentage(double occupancyPercentage) {
        this.occupancyPercentage = occupancyPercentage;
    }
}