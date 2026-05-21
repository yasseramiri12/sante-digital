package com.sante.santedigital.auth.dto;

import com.sante.santedigital.auth.Role;
import com.sante.santedigital.auth.Utilisateur;

public record UserDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        Role role,
        Long medecinId,
        Long patientId,
        Long pharmacieId
) {
    public static UserDTO from(Utilisateur u) {
        return new UserDTO(
                u.getUtilisateurId(),
                u.getNom(),
                u.getPrenom(),
                u.getEmail(),
                u.getRole(),
                u.getMedecinId(),
                u.getPatientId(),
                u.getPharmacieId()
        );
    }
}
