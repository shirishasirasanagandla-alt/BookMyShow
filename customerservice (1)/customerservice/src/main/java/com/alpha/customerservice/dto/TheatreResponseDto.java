package com.alpha.customerservice.dto;



public class TheatreResponseDto {

	    private long id;
	    private String name;
	    private String description;
	    private String city;
	    private long contactnumber;
	    private String mailid;
	    private int totalscreens;
	    private String status;
	   

	    public TheatreResponseDto() {
	    }

	    public TheatreResponseDto(long id, String name, String description, String city,
	            long contactnumber, String mailid, int totalscreens, String status
	           ) {
	        this.id = id;
	        this.name = name;
	        this.description = description;
	        this.city = city;
	        this.contactnumber = contactnumber;
	        this.mailid = mailid;
	        this.totalscreens = totalscreens;
	        this.status = status;
	       
	    }

	    public long getId() {
	        return id;
	    }

	    public void setId(long id) {
	        this.id = id;
	    }

	    public String getName() {
	        return name;
	    }

	    public void setName(String name) {
	        this.name = name;
	    }

	    public String getDescription() {
	        return description;
	    }

	    public void setDescription(String description) {
	        this.description = description;
	    }

	    public String getCity() {
	        return city;
	    }

	    public void setCity(String city) {
	        this.city = city;
	    }

	    public long getContactnumber() {
	        return contactnumber;
	    }

	    public void setContactnumber(long contactnumber) {
	        this.contactnumber = contactnumber;
	    }

	    public String getMailid() {
	        return mailid;
	    }

	    public void setMailid(String mailid) {
	        this.mailid = mailid;
	    }

	    public int getTotalscreens() {
	        return totalscreens;
	    }

	    public void setTotalscreens(int totalscreens) {
	        this.totalscreens = totalscreens;
	    }

	    public String getStatus() {
	        return status;
	    }

	    public void setStatus(String status) {
	        this.status = status;
	    }


	}

