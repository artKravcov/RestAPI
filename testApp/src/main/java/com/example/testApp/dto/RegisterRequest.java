package com.example.testApp.dto;

import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
@Data
@Schema(description = "Sign Up Request")
public class RegisterRequest{
    @Schema(description = "Username", example = "John")
    @Size(min = 3, max = 50, message = "Username must be 5-50 symbols")
    private String username;

    @Schema(description = "Password", example = "MySecret*Pass1")
    @Size(max = 255, message = "Password length must be less than 255 symbols")
    private String password;

}

