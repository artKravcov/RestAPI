package com.example.testApp.service;

import com.example.testApp.entity.RefreshToken;
import com.example.testApp.entity.User;
import com.example.testApp.repository.RefreshTokenRepository;
import com.example.testApp.repository.UserRepository;
import com.example.testApp.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, String> register(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("User already exists");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        return generateTokens(username);
    }

    public Map<String, String> login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty() || !passwordEncoder.matches(password, userOpt.get().getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        return generateTokens(username);
    }

    public Map<String, String> refreshToken(String refreshToken) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshToken);
        if (tokenOpt.isEmpty() || tokenOpt.get().getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Invalid refresh token");
        }
        String username = tokenOpt.get().getUser().getUsername();
        refreshTokenRepository.delete(tokenOpt.get());
        return generateTokens(username);
    }

    private Map<String, String> generateTokens(String username) {
        try {
            String accessToken = jwtUtil.generateAccessToken(username);
            String refreshTokenStr = jwtUtil.generateRefreshToken(username);

            User user = userRepository.findByUsername(username).get();
            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken(refreshTokenStr);
            refreshToken.setUser(user);
            refreshToken.setExpiryDate(Instant.now().plusMillis(jwtUtil.refreshExpiration));
            refreshTokenRepository.save(refreshToken);

            return Map.of("accessToken", accessToken, "refreshToken", refreshTokenStr);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("JWT generation failed: " + e.getMessage());
        }
    }
}