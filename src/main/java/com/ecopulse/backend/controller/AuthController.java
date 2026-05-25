package com.ecopulse.backend.controller;

import com.ecopulse.backend.model.User;
import com.ecopulse.backend.security.JwtUtil;
import com.ecopulse.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        User u = userService.register(user);
        return ResponseEntity.ok(u);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        String token = jwtUtil.generateToken(req.getEmail());
        // create refresh token
        String refresh = null;
        try {
            com.ecopulse.backend.model.RefreshToken rt = refreshTokenService.create(req.getEmail());
            refresh = rt.getToken();
        } catch (Exception ignored) {}
        return ResponseEntity.ok(Map.of("token", token, "refreshToken", refresh));
    }

    @Autowired
    private com.ecopulse.backend.service.RefreshTokenService refreshTokenService;

    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refresh = body.get("refreshToken");
        if (refresh == null || !refreshTokenService.validate(refresh)) {
            return ResponseEntity.badRequest().body(Map.of("error", "invalid_refresh"));
        }
        String email = refreshTokenService.emailOf(refresh);
        String token = jwtUtil.generateToken(email);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> body) {
        String refresh = body.get("refreshToken");
        if (refresh != null) refreshTokenService.delete(refresh);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    static class LoginRequest {
        private String email;
        private String password;
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    static class LoginResponse {
        private String token;
        public LoginResponse(String token) { this.token = token; }
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
}
