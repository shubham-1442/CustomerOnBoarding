package com.banking.kycservice.controller;

import java.io.IOException;
import java.util.Base64;
import java.util.Optional;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.banking.kycservice.model.Kyc;
import com.banking.kycservice.service.KycService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/kyc")
@CrossOrigin(origins = "*")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "KYC Service", description = "Operations related to KYC submission and verification")
public class KycController {

    private final KycService kycService;

    public KycController(KycService kycService) {
        this.kycService = kycService;
    }

    @Operation(summary = "Submit KYC", description = "Submit KYC documents including Aadhaar, PAN, and personal image")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "KYC submitted successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid data", content = @Content)
    })
    @PostMapping(value = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("isAuthenticated()") // or hasAnyRole('USER','ADMIN')
    public ResponseEntity<Kyc> submitKyc(
            @RequestPart("customerId") String customerId,
            @RequestPart("documentType1") String documentType1,
            @RequestPart("documentType2") String documentType2,
            @RequestPart("documentType3") String documentType3,
            @RequestPart("aadharImage") MultipartFile aadharImage,
            @RequestPart("panImage") MultipartFile panImage,
            @RequestPart("personalImage") MultipartFile personalImage
    ) throws IOException {

        Kyc kyc = kycService.submitKyc(
                customerId,
                documentType1,
                documentType2,
                documentType3,
                aadharImage,
                panImage,
                personalImage
        );
        return ResponseEntity.ok(kyc);
    }

    @Operation(summary = "Verify KYC", description = "Verify a submitted KYC (Admin only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/verify/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> verify(@PathVariable Long id) {
        return kycService.verifyKyc(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Decline KYC", description = "Decline a submitted KYC with reason (Admin only)", security = @SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/decline/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> declineKyc(@PathVariable Long id, @RequestParam String reason) {
        return kycService.declineKyc(id, reason).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get KYC for authenticated customer", description = "Retrieve KYC details for the currently logged-in customer")
    @GetMapping("/my-kyc")
    public ResponseEntity<?> getMyKyc() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String customerId = authentication.getName(); // ensure your JWT 'sub' is the customerId

        Optional<Kyc> kyc = kycService.getByCustomerId(customerId);
        return kyc.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get All KYC Records", description = "Fetches all submitted KYC records")
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllKycs() {
        return ResponseEntity.ok(kycService.getAllKycs());
    }

    @Operation(summary = "Download my Aadhaar Image", description = "Download the Aadhaar image for the currently logged-in customer")
    @GetMapping("/my-kyc/aadhar/download")
    public ResponseEntity<byte[]> downloadAadhar() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String customerId = authentication.getName();

        Optional<Kyc> kycOpt = kycService.getByCustomerId(customerId);
        if (kycOpt.isEmpty() || kycOpt.get().getAadharImageBase64() == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] fileBytes = Base64.getDecoder().decode(kycOpt.get().getAadharImageBase64());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentDisposition(ContentDisposition.attachment().filename("aadhar.png").build());
        return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
    }

    @Operation(summary = "Download my PAN Image", description = "Download the PAN image for the currently logged-in customer")
    @GetMapping("/my-kyc/pan/download")
    public ResponseEntity<byte[]> downloadPan() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String customerId = authentication.getName();

        Optional<Kyc> kycOpt = kycService.getByCustomerId(customerId);
        if (kycOpt.isEmpty() || kycOpt.get().getPanImageBase64() == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] fileBytes = Base64.getDecoder().decode(kycOpt.get().getPanImageBase64());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentDisposition(ContentDisposition.attachment().filename("pan.png").build());
        return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
    }

    @Operation(summary = "Download my Personal Image", description = "Download the personal image for the currently logged-in customer")
    @GetMapping("/my-kyc/personal/download")
    public ResponseEntity<byte[]> downloadPersonal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String customerId = authentication.getName();

        Optional<Kyc> kycOpt = kycService.getByCustomerId(customerId);
        if (kycOpt.isEmpty() || kycOpt.get().getPersonalImageBase64() == null) {
            return ResponseEntity.notFound().build();
        }

        byte[] fileBytes = Base64.getDecoder().decode(kycOpt.get().getPersonalImageBase64());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentDisposition(ContentDisposition.attachment().filename("personal.png").build());
        return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
    }
}
