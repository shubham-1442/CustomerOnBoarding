package com.banking.customerservice.service;

import com.banking.customerservice.model.Customer;
import com.banking.customerservice.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.time.Year;
import java.util.Optional;
import java.util.Random;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Customer registerCustomer(Customer customer) {
        customer.setPassword(encoder.encode(customer.getPassword()));

        if (existsByAadhaar(customer.getAadhar())) {
            throw new IllegalArgumentException("Aadhaar is already registered.");
        }
        if (existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        if (existsByPan(customer.getPan())) {
            throw new IllegalArgumentException("PAN number is already registered.");
        }

        int age = Period.between(customer.getDob(), LocalDate.now()).getYears();
        if (age < 18) {
            throw new IllegalArgumentException("Customer must be at least 18 years old.");
        }

        // Generate unique customer ID
        String prefix = "CUST" + Year.now().getValue();
        long currentCount = customerRepository.count() + 1;
        String customerId = String.format("%s%05d", prefix, currentCount);
        customer.setCustomerId(customerId);

        // Generate & encode OTP
        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        customer.setOtp(encoder.encode(otp));
        customer.setVerified(false);

        // Save customer
        Customer savedCustomer = customerRepository.save(customer);

        // Send OTP via email
        emailService.sendOtpEmail(savedCustomer.getEmail(), otp);

        return savedCustomer;
    }

    public Customer getCustomerById(String id) {
        String trimmedId = id != null ? id.trim() : null;
        return customerRepository.findById(trimmedId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Customer ID: " + id));
    }

    public long getCustomerCount() {
        return customerRepository.count();
    }

    public boolean verifyCustomerOtp(String customerId, String otp) {
        String trimmedId = customerId != null ? customerId.trim() : null;

        Optional<Customer> customerOpt = customerRepository.findById(trimmedId);

        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();

            if (encoder.matches(otp, customer.getOtp())) {
                customer.setVerified(true);
                customer.setOtp(null); // clear OTP after successful verification
                customerRepository.save(customer);
                return true;
            }
        }
        return false;
    }

    public Customer login(String username, String password) {
        Optional<Customer> customerOpt = customerRepository.findByUsername(username);
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            if (encoder.matches(password, customer.getPassword())) {
                return customer; // ✅ login success
            }
        }
        throw new IllegalArgumentException("Invalid username or password");
    }

    public boolean existsByAadhaar(String aadhaar) {
        return customerRepository.existsByAadhar(aadhaar);
    }

    public boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    public boolean existsByPan(String pan) {
        return customerRepository.existsByPan(pan);
    }

    public boolean existsByPhone(String phone) {
        return customerRepository.existsByPhone(phone);
    }
}
