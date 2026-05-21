package com.sante.santedigital.ordonnance;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordonnances")
@RequiredArgsConstructor
public class OrdonnanceController {

    private final OrdonnanceService ordonnanceService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN','PHARMACIEN')")
    public ResponseEntity<List<OrdonnanceDTO>> getAllOrdonnances() {
        return ResponseEntity.ok(ordonnanceService.getAllOrdonnances());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN','PHARMACIEN','PATIENT')")
    public ResponseEntity<OrdonnanceDTO> getOrdonnanceById(@PathVariable Long id) {
        return ResponseEntity.ok(ordonnanceService.getOrdonnanceById(id));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN','PHARMACIEN','PATIENT')")
    public ResponseEntity<List<OrdonnanceDTO>> getOrdonnancesByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(ordonnanceService.getOrdonnancesByPatient(patientId));
    }

    @GetMapping("/statut/{statut}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN','PHARMACIEN')")
    public ResponseEntity<List<OrdonnanceDTO>> getOrdonnancesByStatut(@PathVariable String statut) {
        return ResponseEntity.ok(ordonnanceService.getOrdonnancesByStatut(statut));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN')")
    public ResponseEntity<OrdonnanceDTO> createOrdonnance(@Valid @RequestBody OrdonnanceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordonnanceService.createOrdonnance(dto));
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN','PHARMACIEN')")
    public ResponseEntity<OrdonnanceDTO> closeOrdonnance(@PathVariable Long id) {
        return ResponseEntity.ok(ordonnanceService.closeOrdonnance(id));
    }

    @PutMapping("/{id}/expire")
    @PreAuthorize("hasAnyRole('ADMIN','MEDECIN')")
    public ResponseEntity<OrdonnanceDTO> expireOrdonnance(@PathVariable Long id) {
        return ResponseEntity.ok(ordonnanceService.expireOrdonnance(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrdonnance(@PathVariable Long id) {
        ordonnanceService.deleteOrdonnance(id);
        return ResponseEntity.noContent().build();
    }
}

