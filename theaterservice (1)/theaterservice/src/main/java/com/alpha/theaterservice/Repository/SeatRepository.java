package com.alpha.theaterservice.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.theaterservice.Entity.Seat;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByShow_IdAndStatus(long showid, String status);

    List<Seat> findByShow_IdAndSeatnoIn(long showid, List<String> seatnos);

    List<Seat> findByShow_Id(long showid);
    
}