package com.sante.santedigital.auth.dto;

import com.sante.santedigital.auth.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Email      String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotNull              Role role,
        Long medecinId,
        Long patientId,
        Long pharmacieId
) {}
