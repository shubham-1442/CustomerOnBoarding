package com.banking.customerservice.service;
import com.banking.customerservice.model.Customer;
import com.banking.customerservice.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.time.Year;
import java.util.Optional;
import java.util.regex.Pattern;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock
    CustomerRepository customerRepository;
    @Mock
    EmailService emailService;
    @InjectMocks
    CustomerService customerService;
    private static final Pattern SIX_DIGITS = Pattern.compile("^\\d{6}$");
    private Customer baseCustomer;
    @BeforeEach
    void setUp() {
        baseCustomer = new Customer();
        baseCustomer.setFullName("Shubham Shukla");
        baseCustomer.setEmail("shubham@example.com");
        baseCustomer.setAadhar("123412341234");
        baseCustomer.setDob(LocalDate.now().minusYears(20)); // >= 18
        baseCustomer.setPhone("9999999999");
        baseCustomer.setAddress("Somewhere");
        // pan etc. if needed by your entity
    }
    @Test
    void registerCustomer_fails_whenAadhaarExists() {
        when(customerRepository.existsByAadhar("123412341234")).thenReturn(true);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> customerService.registerCustomer(baseCustomer));
        assertThat(ex).hasMessageContaining("Aadhaar is already registered");
        verify(customerRepository, never()).save(any());
        verify(emailService, never()).sendOtpEmail(anyString(), anyString());
    }
    @Test
    void registerCustomer_fails_whenEmailExists() {
        when(customerRepository.existsByAadhar("123412341234")).thenReturn(false);
        when(customerRepository.existsByEmail("shubham@example.com")).thenReturn(true);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> customerService.registerCustomer(baseCustomer));
        assertThat(ex).hasMessageContaining("Email is already registered");
        verify(customerRepository, never()).save(any());
        verify(emailService, never()).sendOtpEmail(anyString(), anyString());
    }
    @Test
    void registerCustomer_fails_whenUnder18() {
        baseCustomer.setDob(LocalDate.now().minusYears(17).plusDays(1)); // definitely < 18
        when(customerRepository.existsByAadhar(anyString())).thenReturn(false);
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> customerService.registerCustomer(baseCustomer));
        assertThat(ex).hasMessageContaining("at least 18 years");
        verify(customerRepository, never()).save(any());
        verify(emailService, never()).sendOtpEmail(anyString(), anyString());
    }
    @Test
    void getCustomerById_returnsCustomer_whenPresent_elseNull() {
        Customer c = new Customer();
        c.setCustomerId("CUST202500001");
        when(customerRepository.findById("CUST202500001")).thenReturn(Optional.of(c));
        when(customerRepository.findById("NOPE")).thenReturn(Optional.empty());
        assertThat(customerService.getCustomerById("CUST202500001")).isSameAs(c);
        assertThat(customerService.getCustomerById("NOPE")).isNull();
        verify(customerRepository).findById("CUST202500001");
        verify(customerRepository).findById("NOPE");
        verifyNoMoreInteractions(customerRepository);
    }
    @Test
    void getCustomerCount_delegatesToRepo() {
        when(customerRepository.count()).thenReturn(123L);
        assertThat(customerService.getCustomerCount()).isEqualTo(123L);
        verify(customerRepository).count();
        verifyNoMoreInteractions(customerRepository);
    }
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    @Test
    void verifyCustomerOtp_success_setsVerified_clearsOtp_saves_andReturnsTrue() {
    	
        Customer c = new Customer();
        c.setCustomerId("CUST202500123");
        c.setEmail("shubham@example.com");
        c.setOtp(passwordEncoder.encode("654321"));
        c.setVerified(false);
        when(customerRepository.findById("CUST202500123")).thenReturn(Optional.of(c));
        boolean ok = customerService.verifyCustomerOtp("CUST202500123", "654321");
        assertThat(ok).isTrue();
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(captor.capture());
        Customer saved = captor.getValue();
        assertThat(saved.isVerified()).isTrue();
        assertThat(saved.getOtp()).isNull();
    }
    @Test
    void verifyCustomerOtp_wrongOtp_returnsFalse_andDoesNotSave() {
        Customer c = new Customer();
        c.setCustomerId("CUST202500123");
        c.setOtp("111222");
        c.setVerified(false);
        when(customerRepository.findById("CUST202500123")).thenReturn(Optional.of(c));
        boolean ok = customerService.verifyCustomerOtp("CUST202500123", "000000");
        assertThat(ok).isFalse();
        verify(customerRepository, never()).save(any());
    }
    @Test
    void verifyCustomerOtp_notFound_returnsFalse() {
        when(customerRepository.findById("MISSING")).thenReturn(Optional.empty());
        assertThat(customerService.verifyCustomerOtp("MISSING", "123456")).isFalse();
        verify(customerRepository, never()).save(any());
    }
}
