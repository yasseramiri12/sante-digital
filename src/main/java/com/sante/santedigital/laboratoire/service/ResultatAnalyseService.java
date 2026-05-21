package com.sante.santedigital.laboratoire.service;

import com.sante.santedigital.laboratoire.dto.ResultatAnalyseDTO;
import com.sante.santedigital.laboratoire.model.ResultatAnalyse;
import com.sante.santedigital.laboratoire.repository.ResultatAnalyseRepository;
import com.sante.santedigital.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResultatAnalyseService {

    private final ResultatAnalyseRepository resultatAnalyseRepository;

    public List<ResultatAnalyseDTO> findAllResultats() {
        return resultatAnalyseRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ResultatAnalyseDTO findResultatById(Long id) {
        return resultatAnalyseRepository.findById(id).map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("Résultat d'analyse introuvable avec l'id: " + id));
    }

    public ResultatAnalyseDTO findResultatByDemandeId(Long demandeId) {
        return resultatAnalyseRepository.findByDemandeId(demandeId).map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("Aucun résultat pour la demande id: " + demandeId));
    }

    public List<ResultatAnalyseDTO> findResultatsByAlerteCritique(boolean alerteCritique) {
        return resultatAnalyseRepository.findByAlerteCritique(alerteCritique).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public ResultatAnalyseDTO createResultat(ResultatAnalyseDTO resultatDTO) {
        ResultatAnalyse resultat = toEntity(resultatDTO);
        return toDTO(resultatAnalyseRepository.save(resultat));
    }

    public void deleteResultat(Long id) {
        if (!resultatAnalyseRepository.existsById(id)) {
            throw new NotFoundException("Résultat d'analyse introuvable avec l'id: " + id);
        }
        resultatAnalyseRepository.deleteById(id);
    }

    private ResultatAnalyseDTO toDTO(ResultatAnalyse resultat) {
        return ResultatAnalyseDTO.builder()
                .resultatId(resultat.getResultatId())
                .demandeId(resultat.getDemandeId())
                .valeursJson(resultat.getValeursJson())
                .alerteCritique(resultat.getAlerteCritique())
                .fichierUrl(resultat.getFichierUrl())
                .build();
    }

    private ResultatAnalyse toEntity(ResultatAnalyseDTO dto) {
        return ResultatAnalyse.builder()
                .demandeId(dto.getDemandeId())
                .valeursJson(dto.getValeursJson())
                .alerteCritique(dto.getAlerteCritique())
                .fichierUrl(dto.getFichierUrl())
                .build();
    }
}
