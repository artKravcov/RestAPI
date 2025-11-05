package com.example.testApp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response with access token")
public class TokenResponse {
    @Schema(description = "Access token", example = "eynggJBtdkNBgck.t91fghGk...")
    private String token;
}
