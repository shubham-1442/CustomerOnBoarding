package com.banking.kycservice.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.banking.kycservice.security.JwtUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.media.Content;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "APIs for admin login and JWT token generation")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(
        summary = "Admin Login",
        description = "Logs in with admin credentials and returns a JWT token"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully authenticated"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
    })
    @PostMapping("/login")
    public String login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        if (username.equals("admin") && password.equals("admin123")) {
            return jwtUtil.generateToken(username, "ADMIN");
        }

        throw new RuntimeException("Invalid credentials");
    }
    
    @PostMapping("/customer/login")
    public String customerLogin(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        // TODO: Validate from your CustomerService DB (via REST or repository)
        if (username.equals("cust1") && password.equals("cust123")) {
            return jwtUtil.generateToken(username, "CUSTOMER");
        }

        throw new RuntimeException("Invalid credentials");
    }

}
