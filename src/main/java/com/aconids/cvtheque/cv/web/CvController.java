package com.aconids.cvtheque.cv.web;

import com.aconids.cvtheque.cv.resources.responses.CvPreviewDto;
import com.aconids.cvtheque.cv.services.interfaces.ICvQueryService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cv")
@RequiredArgsConstructor
@Validated
public class CvController {

    private final ICvQueryService service;

    @GetMapping("/preview")
    public ResponseEntity<CvPreviewDto> preview(@RequestParam @NotNull Long utilisateurId) {
        return ResponseEntity.ok(service.loadPreview(utilisateurId));
    }
}
