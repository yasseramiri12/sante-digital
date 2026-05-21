package com.sante.santedigital.laboratoire.service;

import com.sante.santedigital.laboratoire.dto.DemandeAnalyseDTO;
import com.sante.santedigital.laboratoire.model.DemandeAnalyse;
import com.sante.santedigital.laboratoire.repository.DemandeAnalyseRepository;
import com.sante.santedigital.shared.exception.BadRequestException;
import com.sante.santedigital.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DemandeAnalyseService {

    private final DemandeAnalyseRepository demandeAnalyseRepository;

    public List<DemandeAnalyseDTO> findAllDemandes() {
        return demandeAnalyseRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public DemandeAnalyseDTO findDemandeById(Long id) {
        return demandeAnalyseRepository.findById(id).map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("Demande d'analyse introuvable avec l'id: " + id));
    }

    public List<DemandeAnalyseDTO> findDemandesByPatientId(Long patientId) {
        return demandeAnalyseRepository.findByPatientId(patientId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<DemandeAnalyseDTO> findDemandesByStatut(String statut) {
        return demandeAnalyseRepository.findByStatut(statut).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public DemandeAnalyseDTO createDemande(DemandeAnalyseDTO demandeDTO) {
        DemandeAnalyse demande = toEntity(demandeDTO);
        return toDTO(demandeAnalyseRepository.save(demande));
    }

    public DemandeAnalyseDTO updateDemandeStatut(Long id, String statut) {
        DemandeAnalyse demande = demandeAnalyseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Demande d'analyse introuvable avec l'id: " + id));
        demande.setStatut(statut);
        return toDTO(demandeAnalyseRepository.save(demande));
    }

    public void deleteDemande(Long id) {
        if (!demandeAnalyseRepository.existsById(id)) {
            throw new NotFoundException("Demande d'analyse introuvable avec l'id: " + id);
        }
        demandeAnalyseRepository.deleteById(id);
    }

    private DemandeAnalyseDTO toDTO(DemandeAnalyse demande) {
        return DemandeAnalyseDTO.builder()
                .demandeId(demande.getDemandeId())
                .consultationId(demande.getConsultationId())
                .patientId(demande.getPatientId())
                .typeAnalyse(demande.getTypeAnalyse())
                .statut(demande.getStatut())
                .build();
    }

    private DemandeAnalyse toEntity(DemandeAnalyseDTO dto) {
        return DemandeAnalyse.builder()
                .consultationId(dto.getConsultationId())
                .patientId(dto.getPatientId())
                .typeAnalyse(dto.getTypeAnalyse())
                .build();
    }
}
