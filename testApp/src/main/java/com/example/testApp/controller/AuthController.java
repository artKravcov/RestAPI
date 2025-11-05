package com.example.testApp.controller;

import com.example.testApp.util.JSendResponse;
import com.example.testApp.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<JSendResponse> register(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> tokens = authService.register(body.get("username"), body.get("password"));
            return ResponseEntity.ok(new JSendResponse("success", tokens));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new JSendResponse("fail", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<JSendResponse> login(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> tokens = authService.login(body.get("username"), body.get("password"));
            return ResponseEntity.ok(new JSendResponse("success", tokens));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new JSendResponse("fail", e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<JSendResponse> refresh(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> tokens = authService.refreshToken(body.get("refreshToken"));
            return ResponseEntity.ok(new JSendResponse("success", tokens));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new JSendResponse("fail", e.getMessage()));
        }
    }
}