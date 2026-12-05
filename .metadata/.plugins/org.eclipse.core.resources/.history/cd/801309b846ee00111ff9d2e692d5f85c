package com.alpha.customerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class CreateCustomerDto {

    private String name;
    @Email
    private String mail;
    @Min(1000000000L)
    @Max(9999999999L)
    private long phonenumber;
    @Min(value=10)
    @Max(value=70)
    private int age;
    private String gender;

    public CreateCustomerDto() {
        super();
    }

    public CreateCustomerDto(String name, String mail, long phonenumber,
            int age, String gender) {
        super();
        this.name = name;
        this.mail = mail;
        this.phonenumber = phonenumber;
        this.age = age;
        this.gender = gender;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public long getPhonenumber() {
        return phonenumber;
    }

    public void setPhonenumber(long phonenumber) {
        this.phonenumber = phonenumber;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}



