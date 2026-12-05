package com.alpha.customerservice.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.alpha.customerservice.Entity.Booking;



@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

}
