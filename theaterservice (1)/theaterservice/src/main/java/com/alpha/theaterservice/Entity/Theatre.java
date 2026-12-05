
package com.alpha.theaterservice.Entity;

import java.util.ArrayList;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String name;
    private String description;
    private String city;
    private long contactnumber;
    private String mailid;
    private int totalscreens;
    private String status;

  
    @JsonManagedReference
    @OneToMany(mappedBy = "theatre")
    private List<Show> allplyingshows = new ArrayList<>();

    public Theatre() {
        super();
    }

    public Theatre(long id, String name, String description, String city,
            long contactnumber, String mailid, int totalscreens,
            String status, List<Show> allplyingshows) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.city = city;
        this.contactnumber = contactnumber;
        this.mailid = mailid;
        this.totalscreens = totalscreens;
        this.status = status;
        this.allplyingshows = allplyingshows;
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

    public List<Show> getAllplyingshows() {
        return allplyingshows;
    }

    public void setAllplyingshows(List<Show> allplyingshows) {
        this.allplyingshows = allplyingshows;
    }
}
