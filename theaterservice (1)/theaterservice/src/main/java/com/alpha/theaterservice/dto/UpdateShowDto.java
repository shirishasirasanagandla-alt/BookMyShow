package com.alpha.theaterservice.dto;

import java.sql.Time;
import java.time.LocalDate;

public class UpdateShowDto {

    private LocalDate date;
    private Time time;
    private int screennumber;

    public UpdateShowDto() {
        super();
    }

    public UpdateShowDto(LocalDate date, Time time, int screennumber) {
        super();
        this.date = date;
        this.time = time;
        this.screennumber = screennumber;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Time getTime() {
        return time;
    }

    public void setTime(Time time) {
        this.time = time;
    }

    public int getScreennumber() {
        return screennumber;
    }

    public void setScreennumber(int screennumber) {
        this.screennumber = screennumber;
    }
}


