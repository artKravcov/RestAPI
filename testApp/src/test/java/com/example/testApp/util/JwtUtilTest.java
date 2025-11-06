package com.example.testApp.util;

import io.jsonwebtoken.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.security.Key;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JwtUtilTest {

    private static final String USERNAME = "username";

    private JwtUtil jwtUtil;
    private Key signingKey;
    private String token;
    private String notOurToken;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        jwtUtil.secret = "your-super-secret-key-that-is-at-least-32-bytes-long";
        jwtUtil.accessExpiration = 9001;
        signingKey = jwtUtil.getSigningKey();
        token = jwtUtil.generateAccessToken(USERNAME);

        JwtUtil notOurJwtUtil = new JwtUtil();
        notOurJwtUtil.secret = "your-super-secret-key-that-is-at-least-32-bytes-long-and-then-some";
        notOurToken = notOurJwtUtil.generateAccessToken(USERNAME);
    }

    // What can you see wrong with the following code?
    @Test
    void isTokenValidValid() {
        String username = jwtUtil.extractUsername(token);
        boolean isTokenValid = jwtUtil.extractUsername(token).equals(username);
        assertTrue(isTokenValid);
    }

    // And with this? :)
    @Test
    public void isTokenValidValidValid() {
        String username = Jwts.parserBuilder()
            .setSigningKey(signingKey)
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
        boolean isExpired = Jwts.parserBuilder()
            .setSigningKey(signingKey)
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getExpiration()
            .before(new Date());
        boolean isTokenValid = username.equals(USERNAME) && !isExpired;
        assertTrue(isTokenValid);
    }

    // How would you change your code after looking at the two functions above?

    // And how would you change it after running the following test?
    @Test
    @Disabled("Comment this out to run")
    void notWhatYouExpect() {
        JwtParser jwtParser = Jwts.parserBuilder()
            .setSigningKey(signingKey)
            .build();

        Jws<Claims> claims = jwtParser.parseClaimsJws(notOurToken);

        String username = claims.getBody().getSubject();
        assertEquals(USERNAME, username);
    }
}
