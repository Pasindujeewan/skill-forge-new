package com.skillforge.authservice.dto;

import java.time.Instant;
import java.util.UUID;

public record TokenValidationResponse(

        boolean valid,

        UUID accountId,

        String email,

        String username,

        Instant expiresAt

) {
}
