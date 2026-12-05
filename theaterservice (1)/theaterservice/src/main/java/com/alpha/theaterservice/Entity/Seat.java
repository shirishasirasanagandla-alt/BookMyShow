package com.alpha.theaterservice.Entity;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Seat {
@Id
@GeneratedValue(strategy = GenerationType.AUTO)
private long id;
private String seatno;
private String category;
private String status;

@ManyToOne
@JoinColumn(name = "show_id")
private Show show;
public Seat(String seatno, String category, Show show,String status) {
	super();
	this.seatno = seatno;
	this.category = category;
	this.status=status;
	this.show = show;
}
public Seat() {
	super();
}
public String getStatus() {
	return status;
}

public void setStatus(String status) {
	this.status = status;
}


public long getId() {
	return id;
}
public void setId(long id) {
	this.id = id;
}
public String getSeatno() {
	return seatno;
}
public void setSeatno(String seatno) {
	this.seatno = seatno;
}
public String getCategory() {
	return category;
}
public void setCategory(String category) {
	this.category = category;
}

public Show getShow() {
	return show;
}
public void setShow(Show show) {
	this.show = show;
}

}
