package com.example.testApp.service;

import com.example.testApp.entity.RefreshToken;
import com.example.testApp.entity.User;
import com.example.testApp.repository.RefreshTokenRepository;
import com.example.testApp.repository.UserRepository;
import com.example.testApp.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User user;
    private RefreshToken refreshToken;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("testuser1");
        user.setPassword("hashedPassword");

        refreshToken = new RefreshToken();
        refreshToken.setToken("token123");
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));
        refreshToken.setUser(user);


        when(jwtUtil.generateAccessToken(anyString())).thenReturn("accessToken123");
        when(jwtUtil.generateRefreshToken(anyString())).thenReturn("refreshToken123");
        jwtUtil.refreshExpiration = 3600000L;
    }

    @Test
    void testRegister() {
        when(userRepository.findByUsername("testuser1"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("password")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

        Map<String, String> tokens = authService.register("testuser1", "password");

        assertNotNull(tokens);
        assertEquals("accessToken123", tokens.get("accessToken"));
        assertEquals("refreshToken123", tokens.get("refreshToken"));
    }


    @Test
    void testRefreshToken() {

        when(refreshTokenRepository.findByToken("token123")).thenReturn(Optional.of(refreshToken));
        when(userRepository.findByUsername("testuser1")).thenReturn(Optional.of(user));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

        Map<String, String> tokens = authService.refreshToken("token123");

        assertNotNull(tokens);
        assertEquals("accessToken123", tokens.get("accessToken"));
        assertEquals("refreshToken123", tokens.get("refreshToken"));

        verify(refreshTokenRepository, times(1)).delete(refreshToken);
    }
}
