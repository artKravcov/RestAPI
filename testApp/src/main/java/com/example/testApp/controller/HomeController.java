package com.example.testApp.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "User Management Service is running! Access /swagger-ui.html for API docs.";
    }
}