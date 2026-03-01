// File: com/banking/customerservice/controller/AuthController.java
package com.banking.customerservice.controller;

import com.banking.customerservice.model.Customer;
import com.banking.customerservice.model.LoginRequest;
import com.banking.customerservice.repository.CustomerRepository;
import com.banking.customerservice.util.JwtUtil;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer/auth")
public class AuthController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Customer customer = customerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid username"));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        // Generate token WITH customerId claim
        String token = JwtUtil.generateToken(customer.getUsername(), customer.getCustomerId());

        Map<String, Object> resp = new HashMap<String, Object>();
        resp.put("token", token);
        resp.put("username", customer.getUsername());
        resp.put("customerId", customer.getCustomerId());
        return ResponseEntity.ok(resp);
    }
}
