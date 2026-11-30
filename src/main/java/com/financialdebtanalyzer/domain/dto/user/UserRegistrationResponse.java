package com.financialdebtanalyzer.domain.dto.user;

import java.time.LocalDateTime;

public record UserRegistrationResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDateTime createdAt
) {
}