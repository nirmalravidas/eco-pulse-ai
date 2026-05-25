package com.ecopulse.backend.service;

import com.ecopulse.backend.model.RefreshToken;
import com.ecopulse.backend.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private final SecureRandom random = new SecureRandom();

    public RefreshToken create(String email) {
        byte[] b = new byte[64];
        random.nextBytes(b);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        RefreshToken rt = new RefreshToken();
        rt.setEmail(email);
        rt.setToken(token);
        rt.setExpiryDate(Instant.now().plus(30, ChronoUnit.DAYS));
        return refreshTokenRepository.save(rt);
    }

    public boolean validate(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(rt -> rt.getExpiryDate().isAfter(Instant.now()))
                .orElse(false);
    }

    public String emailOf(String token) {
        return refreshTokenRepository.findByToken(token).map(RefreshToken::getEmail).orElse(null);
    }

    @Transactional
    public void delete(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
}
