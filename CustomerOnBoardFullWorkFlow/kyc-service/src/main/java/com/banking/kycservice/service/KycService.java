// File: com/banking/kycservice/service/KycService.java
package com.banking.kycservice.service;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.banking.kycservice.model.Kyc;
import com.banking.kycservice.repository.KycRepository;
import com.banking.kycservice.security.JwtFilter;

@Service
public class KycService {

    @Autowired
    private KycRepository kycRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private RestTemplate restTemplate;

    // ---- helpers -------------------------------------------------------------

    /**
     * Build an HttpEntity with Authorization header if a Bearer token is available.
     * Token sources (in order):
     *  1) Current request's Authorization header
     *  2) Request attribute set by JwtFilter
     *  3) Authentication.getDetails() set by JwtFilter
     */
    private <T> HttpEntity<T> authEntity(T body) {
        HttpHeaders headers = new HttpHeaders();
        String token = null;

        // 1) Try current request header
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            String h = attrs.getRequest().getHeader("Authorization");
            if (h != null && h.startsWith("Bearer ")) {
                token = h.substring(7);
            }
            // 2) Try attribute from JwtFilter
            if (token == null) {
                Object attr = attrs.getRequest().getAttribute(JwtFilter.REQ_ATTR_BEARER);
                if (attr != null && attr instanceof String) {
                    String s = (String) attr;
                    if (!s.isEmpty()) token = s;
                }
            }
        }

        // 3) Try SecurityContext details (set by JwtFilter)
        if (token == null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getDetails() instanceof String) {
                String s = (String) auth.getDetails();
                if (!s.isEmpty()) token = s;
            }
        }

        if (token != null && !token.isEmpty()) {
            headers.setBearerAuth(token);
        }
        return new HttpEntity<T>(body, headers);
    }

    private HttpEntity<Void> authEntity() {
        return authEntity(null);
    }

    // ---- queries -------------------------------------------------------------

    public List<Kyc> getAllKycs() {
        return kycRepository.findAll();
    }

    public Optional<Kyc> getKycById(Long id) {
        return kycRepository.findById(id);
    }

    public Kyc submitKyc(String customerId, String documentType1, String documentType2, String documentType3,
                         MultipartFile aadharImage, MultipartFile panImage, MultipartFile personalImage) throws IOException {

        // Use Eureka service ID (works with @LoadBalanced RestTemplate)
        String customerUrl = "http://CUSTOMER-SERVICE/customer/" + customerId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(customerUrl, HttpMethod.GET, authEntity(), Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalArgumentException("Invalid Customer ID: " + customerId);
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("Invalid Customer ID: " + customerId);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new IllegalArgumentException("Customer lookup not authorized (missing/invalid token).");
        } catch (HttpClientErrorException e) {
            throw new IllegalArgumentException("Customer validation failed: " + e.getStatusCode());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not validate customer. " + ex.getMessage());
        }

        Optional<Kyc> existingKyc = kycRepository.findByCustomerId(customerId);
        if (existingKyc.isPresent()) {
            if (existingKyc.get().isVerified()) {
                throw new IllegalStateException("KYC already submitted and verified for this customer.");
            } else {
                throw new IllegalStateException("KYC already submitted and is pending verification.");
            }
        }

        Kyc kyc = new Kyc();
        kyc.setCustomerId(customerId);
        kyc.setDocumentType(documentType1 + "," + documentType2 + "," + documentType3);
        kyc.setVerified(false);
        kyc.setStatus("PENDING");
        kyc.setAadharImageBase64(Base64.getEncoder().encodeToString(aadharImage.getBytes()));
        kyc.setPanImageBase64(Base64.getEncoder().encodeToString(panImage.getBytes()));
        kyc.setPersonalImageBase64(Base64.getEncoder().encodeToString(personalImage.getBytes()));

        return kycRepository.save(kyc);
    }

    @SuppressWarnings("unchecked")
    public Optional<Kyc> verifyKyc(Long id) {
        Optional<Kyc> kycOpt = kycRepository.findById(id);
        if (!kycOpt.isPresent()) {
            throw new IllegalArgumentException("KYC ID " + id + " not found");
        }

        Kyc kyc = kycOpt.get();
        if (kyc.isVerified()) {
            throw new IllegalArgumentException("KYC is already verified");
        }

        // Mark as verified
        kyc.setVerified(true);
        kyc.setStatus("VERIFIED");
        kycRepository.save(kyc);

        try {
            // ---- Step 1: Get customer (via discovery ID, with token) ----
            String customerUrl = "http://CUSTOMER-SERVICE/customer/" + kyc.getCustomerId();
            ResponseEntity<Map> custRes = restTemplate.exchange(customerUrl, HttpMethod.GET, authEntity(), Map.class);
            Map<String, Object> customer = custRes.getBody();

            if (customer == null || !customer.containsKey("email")) {
                System.err.println("Customer email not found for " + kyc.getCustomerId());
                return kycOpt;
            }
            String email = String.valueOf(customer.get("email"));
            String fullName = String.valueOf(customer.getOrDefault("fullName", "Customer"));

            // ---- Step 2: Check existing accounts (via discovery ID, with token) ----
            String checkAccountUrl = "http://ACCOUNT-SERVICE/account/customer/" + kyc.getCustomerId();

            Object[] accountArray = null;
            try {
                ResponseEntity<Object[]> existingAccounts = restTemplate.exchange(
                        checkAccountUrl, HttpMethod.GET, authEntity(), Object[].class);
                accountArray = existingAccounts.getBody();
            } catch (HttpClientErrorException.NotFound nf) {
                // no accounts -> will create
            }

            // ---- Step 3: Create account if none ----
            if (accountArray == null || accountArray.length == 0) {
                String createUrl = "http://ACCOUNT-SERVICE/account/create";

                Map<String, Object> accountRequest = new HashMap<String, Object>();
                accountRequest.put("customerId", kyc.getCustomerId());
                accountRequest.put("type", "SAVINGS");
                accountRequest.put("balance", 0.0);
                accountRequest.put("status", "ACTIVE"); // optional (service sets ACTIVE too)

                // Build JSON request with Authorization header
                HttpHeaders headers = new HttpHeaders();

             // copy the bearer token safely
             HttpEntity<Void> baseEntity = authEntity();
             if (baseEntity.getHeaders().getFirst(HttpHeaders.AUTHORIZATION) != null) {
                 headers.set(HttpHeaders.AUTHORIZATION, baseEntity.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
             }

             // now safe to mutate
             headers.setContentType(MediaType.APPLICATION_JSON);


                HttpEntity<Map<String, Object>> createReq = new HttpEntity<>(accountRequest, headers);

                ResponseEntity<Map> createRes = restTemplate.exchange(
                        createUrl, HttpMethod.POST, createReq, Map.class);

                if (!createRes.getStatusCode().is2xxSuccessful()) {
                    throw new IllegalStateException("[verifyKyc] Account creation failed: HTTP " + createRes.getStatusCode());
                }

                // Re-fetch to confirm
                ResponseEntity<Object[]> createdAccounts = restTemplate.exchange(
                        checkAccountUrl, HttpMethod.GET, authEntity(), Object[].class);
                accountArray = createdAccounts.getBody();
                if (accountArray == null || accountArray.length == 0) {
                    throw new IllegalStateException("[verifyKyc] Account created but list still empty.");
                }
            }

            // ---- Step 4: Email body & send ----
            StringBuilder body = new StringBuilder();
            body.append("Dear ").append(fullName).append(", Your KYC is Verified.\n\n")
                .append("You may now access your bank account.\n\n");

            if (accountArray != null && accountArray.length > 0) {
                body.append("Account Details:\n");
                for (Object accObj : accountArray) {
                    Map<String, Object> acc = (Map<String, Object>) accObj;
                    body.append("• Account Number: ").append(String.valueOf(acc.get("accountNumber"))).append("\n")
                        .append("• Type: ").append(String.valueOf(acc.get("type"))).append("\n")
                        .append("• Balance: ₹").append(String.valueOf(acc.get("balance"))).append("\n\n");
                }
            } else {
                body.append("Account info not available.\n\n");
            }

            body.append("Thank you,\nSASH BANK");
            emailService.sendConfirmationEmail(email, "KYC Verified!", body.toString());

        } catch (Exception e) {
            System.err.println("Error during verification process for " + kyc.getCustomerId() + ": " + e.getMessage());
            e.printStackTrace();
        }
        return kycOpt;
    }

    public Optional<Kyc> getByCustomerId(String customerId) {
        return kycRepository.findByCustomerId(customerId);
    }

    public Optional<Kyc> declineKyc(Long id, String reason) {
        Optional<Kyc> kycOpt = kycRepository.findById(id);
        if (kycOpt.isPresent()) {
            Kyc kyc = kycOpt.get();
            kyc.setVerified(false);
            kyc.setStatus("DECLINED");
            kycRepository.save(kyc);

            try {
                // Use discovery ID here as well
                String customerUrl = "http://CUSTOMER-SERVICE/customer/" + kyc.getCustomerId();
                ResponseEntity<Map> custRes = restTemplate.exchange(customerUrl, HttpMethod.GET, authEntity(), Map.class);
                Map<String, Object> customer = custRes.getBody();
                if (customer == null || !customer.containsKey("email")) {
                    System.err.println("Customer email not found.");
                    return kycOpt;
                }
                String email = String.valueOf(customer.get("email"));
                String fullName = String.valueOf(customer.getOrDefault("fullName", "Customer"));

                emailService.sendConfirmationEmail(
                        email,
                        "KYC Declined",
                        "Dear " + fullName + ", your KYC has been declined. Reason: " + reason
                );

            } catch (Exception e) {
                System.err.println("Error sending decline email: " + e.getMessage());
            }
        }
        return kycOpt;
    }
}
