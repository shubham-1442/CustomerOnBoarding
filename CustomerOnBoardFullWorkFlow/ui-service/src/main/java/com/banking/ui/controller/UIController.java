package com.banking.ui.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.banking.ui.util.MultipartInputStreamFileResource;

import jakarta.servlet.http.HttpSession;

@Controller
public class UIController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        return "register";
    }

    @GetMapping("/verify-otp")
    public String showOtpForm() {
        return "verify-otp";
    }

    @SuppressWarnings("rawtypes")
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam String customerId, Model model) {
        String backendUrl = "http://localhost:8082/customer/" + customerId;
        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(backendUrl, Map.class);
            model.addAttribute("customer", response.getBody());
            return "dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to fetch customer: " + e.getMessage());
            return "dashboard";
        }
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(
            @RequestParam String customerId,
            @RequestParam String otp,
            RedirectAttributes redirectAttributes) {

        String backendUrl = "http://localhost:8082/customer/verify-otp?customerId=" + customerId + "&otp=" + otp;

        try {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.postForEntity(backendUrl, null, String.class);
            
            
            // No message flash here; redirect to dashboard
            return "redirect:/dashboard?customerId=" + customerId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "OTP verification failed: " + e.getMessage());
            return "redirect:/verify-otp";
        }
    }

    @PostMapping("/upload-kyc")
    public String uploadKyc(
            @RequestParam("customerId") String customerId,
            @RequestParam("documentNumber") String documentNumber,
            @RequestParam("documentType1") String documentType1,
            @RequestParam("documentType2") String documentType2,
            @RequestParam("documentType3") String documentType3,
            @RequestParam("aadharImage") MultipartFile aadharImage,
            @RequestParam("panImage") MultipartFile panImage,
            @RequestParam("personalImage") MultipartFile personalImage,
            RedirectAttributes redirectAttributes) {

        String backendUrl = "http://localhost:8083/kyc/submit";

        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("customerId", customerId);
            body.add("documentNumber", documentNumber);
            body.add("documentType1", documentType1);
            body.add("documentType2", documentType2);
            body.add("documentType3", documentType3);

            body.add("aadharImage", new MultipartInputStreamFileResource(
                    aadharImage.getInputStream(), aadharImage.getOriginalFilename()));
            body.add("panImage", new MultipartInputStreamFileResource(
                    panImage.getInputStream(), panImage.getOriginalFilename()));
            body.add("personalImage", new MultipartInputStreamFileResource(
                    personalImage.getInputStream(), personalImage.getOriginalFilename()));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.postForEntity(backendUrl, requestEntity, String.class);

            redirectAttributes.addFlashAttribute("message", "KYC documents uploaded successfully!");
            return "redirect:/admin-login";

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Upload failed: " + e.getMessage());
            return "redirect:/dashboard?customerId=" + customerId;
        }
    }
    
    
    @GetMapping("/admin-dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        String kycUrl = "http://localhost:8083/kyc/all";
        RestTemplate restTemplate = new RestTemplate();

        try {
            String token = (String) session.getAttribute("JWT_TOKEN");
            if (token == null) {
                return "redirect:/admin-login";
            }
            System.out.println("Token: " + token); // Debugging line

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<Object[]> response = restTemplate
                    .exchange(kycUrl, HttpMethod.GET, request, Object[].class);

            model.addAttribute("kycList", response.getBody());
            return "admin-dashboard";

        } catch (Exception e) {
            model.addAttribute("error", "Failed to load KYC list: " + e.getMessage());
            return "admin-login";
        }
    }
    
    @PostMapping("/admin-dashboard-auth")
    public String adminLogin(
            @RequestParam String username,
            @RequestParam String password,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        String authUrl = "http://localhost:8083/auth/login";
        RestTemplate restTemplate = new RestTemplate();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> credentials = Map.of(
                    "username", username,
                    "password", password
            );

            HttpEntity<Map<String, String>> request = new HttpEntity<>(credentials, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(authUrl, request, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String token = response.getBody().replace("\"", ""); // remove quotes
                session.setAttribute("JWT_TOKEN", token);
                return "redirect:/admin-dashboard";
            } else {
                redirectAttributes.addFlashAttribute("error", "Invalid credentials");
                return "redirect:/admin-login";
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Login failed: " + e.getMessage());
            return "redirect:/admin-login";
        }
    }
    

    
    @PostMapping("/verify-kyc")
    public String verifyKyc(@RequestParam("kycId") Long kycId,
                            HttpSession session,
                            Model model) {
        String token = (String) session.getAttribute("JWT_TOKEN");
        if (token == null) {
            return "redirect:/admin-login";
        }

        String backendUrl = "http://localhost:8083/kyc/verify/" + kycId;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.exchange(backendUrl, HttpMethod.PUT, requestEntity, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map responseBody = response.getBody();
                String customerId = (String) responseBody.get("customerId");

                model.addAttribute("message", "KYC Verified Successfully!");
                model.addAttribute("redirectUrl", "/view-account?customerId=" + customerId);
                return "show-alert";
            }

        } catch (Exception e) {
            model.addAttribute("message", "Verification failed: " + e.getMessage());
            model.addAttribute("redirectUrl", "/admin-dashboard");
        }

        return "show-alert";
    }
    
    @GetMapping("/view-account")
    public String viewAccountPage(@RequestParam String customerId, Model model, HttpSession session) {
        String token = (String) session.getAttribute("JWT_TOKEN");
        if (token == null) {
            return "redirect:/admin-login";
        }

        try {
            String url = "http://localhost:8081/account/customer/" + customerId;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Object[]> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, Object[].class);

            model.addAttribute("accountList", response.getBody());
            model.addAttribute("customerId", customerId);
            return "account-details";

        } catch (Exception e) {
            model.addAttribute("error", "Failed to load accounts: " + e.getMessage());
            return "account-details";
        }
    }

    
    
    
    @PostMapping("/decline-kyc")
    public String declineKyc(@RequestParam("kycId") Long kycId,
                             @RequestParam("reason") String reason,
                             HttpSession session,
                             Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        if (token == null) {
            return "redirect:/admin-login";
        }

        String backendUrl = "http://localhost:8083/kyc/decline/" + kycId + "?reason=" + reason;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.exchange(backendUrl, HttpMethod.PUT, requestEntity, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map responseBody = response.getBody();
                String customerId = (String) responseBody.get("customerId");

                model.addAttribute("message", "KYC Declined");
                model.addAttribute("redirectUrl", "/view-account?customerId=" + customerId);
                return "show-alert";
            }

        } catch (Exception e) {
            model.addAttribute("message", "Decline failed: " + e.getMessage());
            model.addAttribute("redirectUrl", "/admin-dashboard");
        }

        return "show-alert";
    }


    

    @GetMapping("/admin-login")
    public String adminLoginPage() {
        return "admin-login";
    }



}