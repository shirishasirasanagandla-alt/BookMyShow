package com.alpha.customerservice.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.alpha.customerservice.Entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByCustomer_Id(Long customerid);

    @Query("SELECT t FROM Ticket t WHERE t.customer.id = :customerid")
    List<Ticket> fetchTicketsByCustomer(@Param("customerid") Long customerid);

}