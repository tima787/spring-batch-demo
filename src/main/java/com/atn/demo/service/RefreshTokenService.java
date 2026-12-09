package com.atn.demo.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.atn.demo.domain.RefreshToken;
import com.atn.demo.domain.UserEntity;
import com.atn.demo.repository.RefreshTokenRepository;
import com.atn.demo.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class RefreshTokenService {

    private final long REFRESH_TOKEN_DURATION_MS = 24 * 60 * 60 * 1000L; // 7 days
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RefreshToken createRefreshToken(String username) {
        UserEntity user = userRepository.findByUsername(username).orElseThrow();
        refreshTokenRepository.deleteByUser(user); // Rotate: remove previous token
        refreshTokenRepository.flush(); 
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(REFRESH_TOKEN_DURATION_MS));
        refreshToken.setToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired. Please log in again.");
        }
        return token;
    }

    @Transactional
    public void deleteByToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(refreshTokenRepository::delete);
    }
}
