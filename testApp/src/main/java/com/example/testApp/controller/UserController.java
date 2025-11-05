package com.example.testApp.controller;

import com.example.testApp.util.JSendResponse;
import com.example.testApp.service.UserService;
import com.example.testApp.util.JwtUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping(value = "/avatar", consumes = "multipart/form-data")
    public ResponseEntity<JSendResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            Authentication auth) {
        try {
            String username = auth.getName();
            String url = userService.uploadAvatar(username, file);
            return ResponseEntity.ok(new JSendResponse("success", Map.of("url", url)));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(new JSendResponse("fail", e.getMessage()));
        }
    }


    @DeleteMapping
    @Transactional
    public ResponseEntity<JSendResponse> deleteUser(Authentication auth) {
        try {
            String identifier = auth.getName();
            userService.deleteUser(identifier);
            return ResponseEntity.ok(new JSendResponse("success", "User deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new JSendResponse("fail", e.getMessage()));
        }
    }
}