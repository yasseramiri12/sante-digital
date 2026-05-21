package com.sante.santedigital.auth.dto;

public record AuthResponse(
        String token,
        UserDTO user
) {}
