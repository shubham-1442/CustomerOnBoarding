package com.banking.customerservice.repository;

import com.banking.customerservice.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {
	boolean existsByAadhar(String aadhar);
	boolean existsByEmail(String email);
	boolean existsByPan(String pan);
	boolean existsByPhone(String phone);
	Optional<Customer> findByCustomerId(String customerId);
	
	Optional<Customer> findByUsername(String username);
	
	



}