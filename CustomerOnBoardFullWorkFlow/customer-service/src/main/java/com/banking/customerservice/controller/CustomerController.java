package com.banking.customerservice.controller;

import com.banking.customerservice.model.Customer;
import com.banking.customerservice.model.LoginRequest;

import com.banking.customerservice.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/customer")
@Tag(name = "Customer Controller", description = "APIs for customer registration and verification")
public class CustomerController {

	@Autowired
	private CustomerService customerService;
	
	@Operation(summary = "Register a new customer", description = "Validates customer data, registers them, and sends an OTP to their email.", responses = {
			@ApiResponse(responseCode = "200", description = "Customer registered and OTP sent"),
			@ApiResponse(responseCode = "400", description = "Validation failed or duplicate data") })
	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody Customer customer) {

		if (customer.getFullName() == null || customer.getFullName().trim().isEmpty()) {
			return ResponseEntity.badRequest().body("Full Name cannot be empty.");
		}

		if (customer.getPhone().length() != 10) {
			return ResponseEntity.badRequest().body("Phone must be exactly 10 digits.");
		}

		if (customer.getAadhar().length() != 12) {
			return ResponseEntity.badRequest().body("Aadhar must be exactly 12 digits.");
		}

		if (customer.getPan().length() != 10) {
			return ResponseEntity.badRequest().body("PAN must be exactly 10 characters.");
		}

		if (customer.getEmail() == null || !customer.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
			return ResponseEntity.badRequest().body("Invalid or empty email.");
		}

		int age = Period.between(customer.getDob(), LocalDate.now()).getYears();
		if (age < 18) {
			return ResponseEntity.badRequest().body("Customer must be at least 18 years old.");
		}

		if (customerService.existsByEmail(customer.getEmail())) {
			return ResponseEntity.badRequest().body("Email already registered.");
		}

		if (customerService.existsByAadhaar(customer.getAadhar())) {
			return ResponseEntity.badRequest().body("Aadhar already registered.");
		}

		if (customerService.existsByPan(customer.getPan())) {
			return ResponseEntity.badRequest().body("PAN already registered.");
		}
		if (customerService.existsByPhone(customer.getPhone())) {
			return ResponseEntity.badRequest().body("Phone number already registered.");
		}

		Customer savedCustomer = customerService.registerCustomer(customer);
		return ResponseEntity.ok("OTP sent to email. Customer registered with ID: " + savedCustomer.getCustomerId());
	}

	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(
			@Parameter(description = "Customer ID", required = true, example = "CUST20500001") @RequestParam String customerId,

			@Parameter(description = "OTP received via email", required = true, example = "614512") @RequestParam String otp) {
		boolean isVerified = customerService.verifyCustomerOtp(customerId, otp);

		if (isVerified) {
			return ResponseEntity.ok("Customer verified successfully.");
		} else {
			return ResponseEntity.badRequest().body("Invalid OTP or customer not found.");
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest request) {
		try {
			Customer customer = customerService.login(request.getUsername(), request.getPassword());
			return ResponseEntity.ok(customer);
		} catch (IllegalArgumentException ex) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
		}
	}

	@Operation(summary = "Get customer details by ID", description = "Fetches customer data using their ID.", responses = {
			@ApiResponse(responseCode = "200", description = "Customer found"),
			@ApiResponse(responseCode = "404", description = "Customer not found") })
	@GetMapping("/{id}")
	public ResponseEntity<?> getCustomer(@Parameter(description = "Customer ID") @PathVariable String id) {
		Customer customer = customerService.getCustomerById(id);
		if (customer != null) {
			return ResponseEntity.ok(customer);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	// Handles validation errors for @Valid inputs
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
		return ResponseEntity.badRequest().body(errors);
	}
}
