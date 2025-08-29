package com.aconids.cvtheque.cv.resources.responses;

import java.util.List;

public record CvPreviewDto(
        ResponseUtilisateurDto utilisateur,
        List<ResponseExperienceDto> experiences,
        List<ResponseFormationDto> formations,
        List<ResponseCompetenceDto> competences,
        List<ResponseNominationDto> nominations
) { }
