package com.skillforge.authservice.dto;

import jakarta.validation.constraints.NotBlank;

public record TokenValidationRequest(

        @NotBlank
        String token

) {
}
