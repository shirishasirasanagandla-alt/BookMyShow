package com.alpha.customerservice.Entity;



	import java.time.LocalDate;
	import java.time.LocalTime;

	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
	import jakarta.persistence.JoinColumn;
	import jakarta.persistence.ManyToOne;
	@Entity
	public class Ticket {
		@Id
		@GeneratedValue(strategy = GenerationType.AUTO)
		private long id;
		private String username;
		private String seatno;
		private  LocalTime showtime;
		private String moviename;
		private String screennumber;
		private String totalamount;
		private LocalDate date;
		private String language;
		private LocalDate bookingdate;
		private String status;
		
		@ManyToOne
		@JoinColumn(name = "customer_id")
		private Customer customer;
		
		public Ticket() {
			super();
		}

		public Ticket(long id, String username, String seatno, LocalTime showtime, String moviename, String screennumber,
				String totalamount, LocalDate date, String language, LocalDate bookingdate, Customer customer) {
			super();
			this.id = id;
			this.username = username;
			this.seatno = seatno;
			this.showtime = showtime;
			this.moviename = moviename;
			this.screennumber = screennumber;
			this.totalamount = totalamount;
			this.date = date;
			this.language = language;
			this.bookingdate = bookingdate;
			this.customer = customer;
		}

		public long getId() {
			return id;
		}

		public void setId(long id) {
			this.id = id;
		}

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getSeatno() {
			return seatno;
		}

		public void setSeatno(String seatno) {
			this.seatno = seatno;
		}

		public LocalTime getShowtime() {
			return showtime;
		}

		public void setShowtime(LocalTime showtime) {
			this.showtime = showtime;
		}

		public String getMoviename() {
			return moviename;
		}

		public void setMoviename(String moviename) {
			this.moviename = moviename;
		}

		public String getScreennumber() {
			return screennumber;
		}

		public void setScreennumber(String screennumber) {
			this.screennumber = screennumber;
		}

		public String getTotalamount() {
			return totalamount;
		}

		public void setTotalamount(String totalamount) {
			this.totalamount = totalamount;
		}

		public LocalDate getDate() {
			return date;
		}

		public void setDate(LocalDate date) {
			this.date = date;
		}

		public String getLanguage() {
			return language;
		}

		public void setLanguage(String language) {
			this.language = language;
		}

		public LocalDate getBookingdate() {
			return bookingdate;
		}

		public void setBookingdate(LocalDate bookingdate) {
			this.bookingdate = bookingdate;
		}

		public Customer getCustomer() {
			return customer;
		}

		public void setCustomer(Customer customer) {
			this.customer = customer;
		}
		public String getStatus() {
		    return status;
		}

		public void setStatus(String status) {
		    this.status = status;
		}
	}


