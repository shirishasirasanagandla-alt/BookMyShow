package com.alpha.customerservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.customerservice.Entity.Customer;
@Repository
public interface CustomerRepository  extends JpaRepository<Customer, Long>{

	Optional<Customer> findByPhonenumber(long phonenumber);
	

}
