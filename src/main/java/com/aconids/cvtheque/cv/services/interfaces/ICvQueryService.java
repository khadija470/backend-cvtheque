package com.aconids.cvtheque.cv.services.interfaces;

import com.aconids.cvtheque.cv.resources.responses.CvPreviewDto;

public interface ICvQueryService {
    CvPreviewDto loadPreview(Long utilisateurId);
}
