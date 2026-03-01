package com.banking.kycservice.repository;

import com.banking.kycservice.model.Kyc;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KycRepository extends JpaRepository<Kyc, Long> {
	Optional<Kyc> findByCustomerId(String customerId);


}