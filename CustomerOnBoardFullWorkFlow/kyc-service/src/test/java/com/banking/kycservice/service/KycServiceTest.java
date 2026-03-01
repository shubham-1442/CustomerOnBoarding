package com.banking.kycservice.service;

import com.banking.kycservice.model.Kyc;
import com.banking.kycservice.repository.KycRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KycServiceTest {

    @Mock
    private KycRepository kycRepository;
    @Mock
    private EmailService emailService;
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private KycService kycService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private MultipartFile mockFile(String name, String content) throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getBytes()).thenReturn(content.getBytes());
        when(file.getOriginalFilename()).thenReturn(name);
        return file;
    }

    @Test
    void submitKyc_success_savesToRepository() throws IOException {
        // Arrange
        String customerId = "CUST202500001";
        MultipartFile aadhar = mockFile("aadhar.png", "aadhar-data");
        MultipartFile pan = mockFile("pan.png", "pan-data");
        MultipartFile personal = mockFile("personal.png", "personal-data");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(Map.of("id", customerId), HttpStatus.OK));

        when(kycRepository.findByCustomerId(customerId)).thenReturn(Optional.empty());
        when(kycRepository.save(any(Kyc.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Kyc saved = kycService.submitKyc(
                customerId, "AADHAR", "PAN", "PHOTO",
                aadhar, pan, personal
        );

        // Assert
        assertThat(saved.getCustomerId()).isEqualTo(customerId);
        assertThat(saved.isVerified()).isFalse();
        assertThat(saved.getStatus()).isEqualTo("PENDING");
        assertThat(saved.getAadharImageBase64())
                .isEqualTo(Base64.getEncoder().encodeToString("aadhar-data".getBytes()));
        verify(kycRepository).save(any(Kyc.class));
    }

    @Test
    void submitKyc_customerNotFound_throwsException() throws IOException {
        String customerId = "CUST404";
        MultipartFile aadhar = mockFile("aadhar.png", "aadhar-data");
        MultipartFile pan = mockFile("pan.png", "pan-data");
        MultipartFile personal = mockFile("personal.png", "personal-data");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenThrow(new RuntimeException("Not Found"));

        assertThatThrownBy(() -> kycService.submitKyc(
                customerId, "AADHAR", "PAN", "PHOTO",
                aadhar, pan, personal
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid Customer ID");
    }

    @Test
    void submitKyc_alreadySubmittedPending_throwsException() throws IOException {
        String customerId = "CUST202500001";
        MultipartFile aadhar = mockFile("aadhar.png", "aadhar-data");
        MultipartFile pan = mockFile("pan.png", "pan-data");
        MultipartFile personal = mockFile("personal.png", "personal-data");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(Map.of("id", customerId), HttpStatus.OK));

        Kyc pending = new Kyc();
        pending.setCustomerId(customerId);
        pending.setVerified(false);
        pending.setStatus("PENDING");

        when(kycRepository.findByCustomerId(customerId)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> kycService.submitKyc(
                customerId, "AADHAR", "PAN", "PHOTO",
                aadhar, pan, personal
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("pending verification");
    }

    @Test
    void submitKyc_alreadyVerified_throwsException() throws IOException {
        String customerId = "CUST202500001";
        MultipartFile aadhar = mockFile("aadhar.png", "aadhar-data");
        MultipartFile pan = mockFile("pan.png", "pan-data");
        MultipartFile personal = mockFile("personal.png", "personal-data");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(Map.of("id", customerId), HttpStatus.OK));

        Kyc verifiedKyc = new Kyc();
        verifiedKyc.setCustomerId(customerId);
        verifiedKyc.setVerified(true);

        when(kycRepository.findByCustomerId(customerId)).thenReturn(Optional.of(verifiedKyc));

        assertThatThrownBy(() -> kycService.submitKyc(
                customerId, "AADHAR", "PAN", "PHOTO",
                aadhar, pan, personal
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already submitted and verified");
    }
}
