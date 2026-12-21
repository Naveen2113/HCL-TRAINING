package com.hcl.assignment7.dto;

public record StudentProfileResponse(
        Long id,
        String username,
        String fullName,
        String email,
        String role,
        String message
) {
}
