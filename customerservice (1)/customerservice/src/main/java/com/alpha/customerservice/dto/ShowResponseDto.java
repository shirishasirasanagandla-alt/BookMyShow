package com.alpha.customerservice.dto;


import java.sql.Time;
import java.time.LocalDate;

public class ShowResponseDto {

    private long id;
    private String title;
    private String description;
    private double duration;
    private String language;
    private int screennumber;
    private LocalDate date;
    private Time time;

    public ShowResponseDto() {
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getDuration() {
        return duration;
    }

    public String getLanguage() {
        return language;
    }

    public int getScreennumber() {
        return screennumber;
    }

    public LocalDate getDate() {
        return date;
    }

    public Time getTime() {
        return time;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public void setScreennumber(int screennumber) {
        this.screennumber = screennumber;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTime(Time time) {
        this.time = time;
    }
}