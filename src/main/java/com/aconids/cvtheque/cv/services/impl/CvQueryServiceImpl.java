package com.aconids.cvtheque.cv.services.impl;

import com.aconids.cvtheque.common.DomainException;
import com.aconids.cvtheque.cv.mappers.*;
import com.aconids.cvtheque.cv.repo.*;
import com.aconids.cvtheque.cv.resources.responses.*;
import com.aconids.cvtheque.cv.services.interfaces.ICvQueryService;
import com.aconids.cvtheque.user.repo.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CvQueryServiceImpl implements ICvQueryService {

    private final UtilisateurRepository utilisateurRepository;
    private final ExperienceRepository experienceRepository;
    private final FormationRepository formationRepository;
    private final CompetenceRepository competenceRepository;
    private final NominationRepository nominationRepository;

    private final UtilisateurMapper utilisateurMapper;
    private final ExperienceMapper experienceMapper;
    private final FormationMapper formationMapper;
    private final CompetenceMapper competenceMapper;
    private final NominationMapper nominationMapper;

    @Override
    @Transactional(readOnly = true)
    public CvPreviewDto loadPreview(Long utilisateurId) {
        var user = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new DomainException("utilisateur.notFound"));
        var exps = experienceRepository.findByUtilisateurId(utilisateurId, Sort.by("dateDebut").descending());
        var forms = formationRepository.findByUtilisateurId(utilisateurId, Sort.by("dateDebut").descending());
        var comps = competenceRepository.findByUtilisateurId(utilisateurId, Sort.by("titre").ascending());
        var noms = nominationRepository.findByUtilisateurId(utilisateurId, Sort.by("dateNomination").descending());

        List<ResponseExperienceDto> expsOut = exps.stream().map(experienceMapper::toResponse).toList();
        List<ResponseFormationDto> formsOut = forms.stream().map(formationMapper::toResponse).toList();
        List<ResponseCompetenceDto> compsOut = comps.stream().map(competenceMapper::toResponse).toList();
        List<ResponseNominationDto> nomsOut = noms.stream().map(nominationMapper::toResponse).toList();

        return new CvPreviewDto(
                utilisateurMapper.toResponse(user),
                expsOut, formsOut, compsOut, nomsOut
        );
    }
}
