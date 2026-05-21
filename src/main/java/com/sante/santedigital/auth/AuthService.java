package com.sante.santedigital.auth;

import com.sante.santedigital.auth.dto.AuthResponse;
import com.sante.santedigital.auth.dto.LoginRequest;
import com.sante.santedigital.auth.dto.RegisterRequest;
import com.sante.santedigital.auth.dto.UserDTO;
import com.sante.santedigital.auth.jwt.JwtService;
import com.sante.santedigital.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new BadRequestException("Email déjà utilisé: " + req.email());
        }
        Utilisateur user = Utilisateur.builder()
                .nom(req.nom())
                .prenom(req.prenom())
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(req.role())
                .medecinId(req.medecinId())
                .patientId(req.patientId())
                .pharmacieId(req.pharmacieId())
                .enabled(true)
                .build();
        repo.save(user);
        String token = jwtService.generateToken(claimsFor(user), user);
        return new AuthResponse(token, UserDTO.from(user));
    }

    public AuthResponse login(LoginRequest req) {
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        } catch (BadCredentialsException e) {
            throw new BadRequestException("Email ou mot de passe incorrect");
        }
        Utilisateur user = repo.findByEmail(req.email())
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));
        String token = jwtService.generateToken(claimsFor(user), user);
        return new AuthResponse(token, UserDTO.from(user));
    }

    public UserDTO me(String email) {
        return repo.findByEmail(email)
                .map(UserDTO::from)
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));
    }

    private Map<String, Object> claimsFor(Utilisateur u) {
        return Map.of(
                "role", u.getRole().name(),
                "uid",  u.getUtilisateurId()
        );
    }
}
