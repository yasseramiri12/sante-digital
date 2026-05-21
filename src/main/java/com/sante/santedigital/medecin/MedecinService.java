package com.sante.santedigital.medecin;

import com.sante.santedigital.shared.exception.BadRequestException;
import com.sante.santedigital.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedecinService{
    private final MedecinRepository medecinRepository;

    public List<MedecinDTO> getAllMedecin(){
        return medecinRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public MedecinDTO getMedecinById(Long id){
        Medecin medecin = medecinRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Médecin introuvable avec l'id: " + id));
        return toDTO(medecin);
    }

    public MedecinDTO getMedecinByNumOrdre(String numOrdre){
        Medecin medecin = medecinRepository.findByNumOrdre(numOrdre)
                .orElseThrow(() -> new NotFoundException("Médecin introuvable avec le numOrdre: " + numOrdre));
        return toDTO(medecin);
    }

    public MedecinDTO createMedecin(MedecinDTO medecinDTO){
        if (medecinDTO.getEmail() != null && medecinRepository.existsByEmail(medecinDTO.getEmail())){
            throw new BadRequestException("Un médecin avec cet email existe déjà");
        }
        if (medecinDTO.getNumOrdre() != null && medecinRepository.existsByNumOrdre(medecinDTO.getNumOrdre())){
            throw new BadRequestException("Un médecin avec ce numéro d'ordre existe déjà");
        }
        Medecin medecin = toEntity(medecinDTO);
        Medecin saved = medecinRepository.save(medecin);
        return toDTO(saved);
    }

    public MedecinDTO updateMedecin(Long id, MedecinDTO medecinDTO){
        Medecin existing = medecinRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Médecin introuvable avec l'id: " + id));
        if (!existing.getEmail().equals(medecinDTO.getEmail()) && medecinRepository.existsByEmail(medecinDTO.getEmail())) {
            throw new BadRequestException("Un médecin avec cet email existe déjà");
        }
        existing.setNom(medecinDTO.getNom());
        existing.setPrenom(medecinDTO.getPrenom());
        existing.setSpecialite(medecinDTO.getSpecialite());
        existing.setTelephone(medecinDTO.getTelephone());
        existing.setEmail(medecinDTO.getEmail());
        existing.setCabinetAdresse(medecinDTO.getCabinetAdresse());
        Medecin updated = medecinRepository.save(existing);
        return toDTO(updated);
    }

    public void deleteMedecin(Long id){
        if (!medecinRepository.existsById(id)){
            throw new NotFoundException("Médecin introuvable avec l'id: " + id);
        }
        medecinRepository.deleteById(id);
    }

    private MedecinDTO toDTO(Medecin medecin){
        return MedecinDTO.builder()
                .medecinId(medecin.getMedecinId())
                .nom(medecin.getNom())
                .prenom(medecin.getPrenom())
                .numOrdre(medecin.getNumOrdre())
                .specialite(medecin.getSpecialite())
                .telephone(medecin.getTelephone())
                .email(medecin.getEmail())
                .cabinetAdresse(medecin.getCabinetAdresse())
                .build();
    }

    private Medecin toEntity(MedecinDTO medecinDTO){
        return Medecin.builder()
                .utilisateurId(medecinDTO.getUtilisateurId())
                .nom(medecinDTO.getNom())
                .prenom(medecinDTO.getPrenom())
                .numOrdre(medecinDTO.getNumOrdre())
                .specialite(medecinDTO.getSpecialite())
                .telephone(medecinDTO.getTelephone())
                .email(medecinDTO.getEmail())
                .cabinetAdresse(medecinDTO.getCabinetAdresse())
                .build();
    }
}
