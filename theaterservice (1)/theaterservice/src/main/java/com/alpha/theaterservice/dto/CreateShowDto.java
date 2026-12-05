package com.alpha.theaterservice.dto;

import java.sql.Time;
import java.time.LocalDate;

public class CreateShowDto {

    private String title;
    private String description;
    private double duration;
    private String language;
    private int screennumber;
    private int price;
    private LocalDate date;
    private Time time;
    private long movieId;
    private long theatreId;

    public CreateShowDto() {
        super();
    }

    public CreateShowDto(String title, String description, double duration,
            String language, int screennumber, LocalDate date,
            Time time, long movieId, long theatreId,int price) {
        super();
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.language = language;
        this.screennumber = screennumber;
        this.date = date;
        this.time = time;
        this.movieId = movieId;
        this.theatreId = theatreId;
        this.price=price;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public int getScreennumber() {
        return screennumber;
    }

    public void setScreennumber(int screennumber) {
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

    public long getMovieId() {
        return movieId;
    }

    public void setMovieId(long movieId) {
        this.movieId = movieId;
    }

    public long getTheatreId() {
        return theatreId;
    }

    public void setTheatreId(long theatreId) {
        this.theatreId = theatreId;
    }

	public int getPrice() {
		return price;
	}

	public void setPrice(int price) {
		this.price = price;
	}
    
}


