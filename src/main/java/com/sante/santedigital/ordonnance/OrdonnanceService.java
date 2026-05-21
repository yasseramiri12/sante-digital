package com.sante.santedigital.ordonnance;

import com.sante.santedigital.shared.exception.BadRequestException;
import com.sante.santedigital.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrdonnanceService {

    private final OrdonnanceRepository ordonnanceRepository;

    public List<OrdonnanceDTO> getAllOrdonnances() {
        return ordonnanceRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public OrdonnanceDTO getOrdonnanceById(Long id) {
        return ordonnanceRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("Ordonnance introuvable avec l'id: " + id));
    }

    public List<OrdonnanceDTO> getOrdonnancesByPatient(Long patientId) {
        return ordonnanceRepository.findByPatientId(patientId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<OrdonnanceDTO> getOrdonnancesByStatut(String statut) {
        try {
            StatutOrdonnance statutEnum = StatutOrdonnance.valueOf(statut.toUpperCase());
            return ordonnanceRepository.findByStatut(statutEnum).stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Statut invalide: " + statut);
        }
    }

    public OrdonnanceDTO createOrdonnance(OrdonnanceDTO ordonnanceDTO) {
        Ordonnance entity = toEntity(ordonnanceDTO);
        return toDTO(ordonnanceRepository.save(entity));
    }

    public OrdonnanceDTO closeOrdonnance(Long id) {
        Ordonnance existing = ordonnanceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ordonnance introuvable avec l'id: " + id));
        existing.setStatut(StatutOrdonnance.USED);
        return toDTO(ordonnanceRepository.save(existing));
    }

    public OrdonnanceDTO expireOrdonnance(Long id) {
        Ordonnance existing = ordonnanceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ordonnance introuvable avec l'id: " + id));
        existing.setStatut(StatutOrdonnance.EXPIRED);
        return toDTO(ordonnanceRepository.save(existing));
    }

    public void deleteOrdonnance(Long id) {
        if (!ordonnanceRepository.existsById(id)) {
            throw new NotFoundException("Ordonnance introuvable avec l'id: " + id);
        }
        ordonnanceRepository.deleteById(id);
    }

    private OrdonnanceDTO toDTO(Ordonnance ordonnance) {
        return OrdonnanceDTO.builder()
                .ordonnanceId(ordonnance.getOrdonnanceId())
                .consultationId(ordonnance.getConsultationId())
                .patientId(ordonnance.getPatientId())
                .dateExpiration(ordonnance.getDateExpiration())
                .statut(ordonnance.getStatut())
                .build();
    }

    private Ordonnance toEntity(OrdonnanceDTO dto) {
        return Ordonnance.builder()
                .consultationId(dto.getConsultationId())
                .patientId(dto.getPatientId())
                .dateExpiration(dto.getDateExpiration())
                .build();
    }
}
