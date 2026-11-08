package com.skillforge.authservice.dto;

public record AuthResponse(

        String accessToken,

        String tokenType,

        long expiresIn

) {
}
