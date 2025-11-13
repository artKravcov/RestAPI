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

    // Are you familiar with Java's functional programming features?
    // What do you know about streams?
    public Map<String, String> login(String username, String password) {
        return userRepository.findByUsername(username)
            .filter(user -> passwordEncoder.matches(password, user.getPassword()))
            .map(user -> generateTokens(user.getUsername()))
            .orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }

    public Map<String, String> refreshToken(String refreshToken) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(refreshToken);
        if (tokenOpt.isEmpty() || tokenOpt.get().getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Invalid refresh token");
        }
        String username = tokenOpt.get().getUser().getUsername();
        // What would be the problem with having the refresh token be single-use?
        refreshTokenRepository.delete(tokenOpt.get());
        // What would be the problem with issuing a new refresh token whenever it is used?
        return generateTokens(username);
    }

    private Map<String, String> generateTokens(String username) {
        try {
            String accessToken = jwtUtil.generateAccessToken(username);
            String refreshTokenStr = jwtUtil.generateRefreshToken(username);

            // You seem to be pretty sure that you already have this user at this point.
            // I wonder why... ;)
            // How could you improve the code by changing `generateTokens(String)` function signature?
            User user = userRepository.findByUsername(username).get();
            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setToken(refreshTokenStr);
            refreshToken.setUser(user);
            refreshToken.setExpiryDate(Instant.now().plusMillis(jwtUtil.refreshExpiration));
            refreshTokenRepository.save(refreshToken);

            return Map.of("accessToken", accessToken, "refreshToken", refreshTokenStr);
        } catch (Exception e) {
            // Why this can be better than your approach?
            throw new RuntimeException("JWT generation failed", e);
        }
    }
}