package com.banking.kycservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    // MUST MATCH customer-service JwtUtil.SECRET exactly
    private static final String SECRET = "5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437";

    // (Not typically used by KYC, kept for parity/testing)
    public String generateToken(String username, String role) {
        long now = System.currentTimeMillis();
        Map<String, Object> claims = new HashMap<String, Object>();
        if (role != null) claims.put("role", role);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + 1000L * 60 * 60 * 24))
                .signWith(SignatureAlgorithm.HS256, SECRET.getBytes(StandardCharsets.UTF_8)) // jjwt 0.9.x style
                .compact();
    }

    // ---- parsing/validation ----
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET.getBytes(StandardCharsets.UTF_8)) // jjwt 0.9.x style
                .parseClaimsJws(stripBearer(token))
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extractAllClaims(token));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        Object v = extractAllClaims(token).get("role");
        return v == null ? "USER" : v.toString();
    }

    public String extractCustomerId(String token) {
        Object v = extractAllClaims(token).get("customerId");
        return v == null ? null : v.toString();
    }

    public boolean validateToken(String token) {
        try {
            Claims c = extractAllClaims(token);
            Date exp = c.getExpiration();
            return (exp == null || exp.after(new Date()));
        } catch (Exception e) {
            return false;
        }
    }

    private String stripBearer(String token) {
        if (token == null) return "";
        String t = token.trim();
        return t.regionMatches(true, 0, "Bearer ", 0, 7) ? t.substring(7).trim() : t;
    }
}
