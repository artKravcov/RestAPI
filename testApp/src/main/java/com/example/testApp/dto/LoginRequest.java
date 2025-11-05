package com.example.testApp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Size;

@Data
@Schema(description = "Login Request")
public class LoginRequest{
    @Schema(description = "Username", example = "John")
    @Size(max = 50, message = "Username must be 5-50 symbols")
    private String username;

    @Schema(description = "Password", example = "MySecret*Pass1")
    @Size(max = 255, message = "Password length must be less than 255 symbols")
    private String password;

}
