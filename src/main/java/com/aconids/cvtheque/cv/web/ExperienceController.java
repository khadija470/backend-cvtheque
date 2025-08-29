package com.aconids.cvtheque.cv.web;

import com.aconids.cvtheque.cv.resources.requests.RequestExperienceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseExperienceDto;
import com.aconids.cvtheque.cv.services.interfaces.IExperienceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/experiences")
@RequiredArgsConstructor
@Validated
public class ExperienceController {

    private final IExperienceService service;

    /** Creation */
    @PostMapping
    public ResponseEntity<ResponseExperienceDto> create(@Valid @RequestBody RequestExperienceDto dto) {
        var out = service.create(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/experiences/" + out.id()))
                .body(out);
    }

    /** Recuperation par l'id */
    @GetMapping("/{id}")
    public ResponseEntity<ResponseExperienceDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    /**Experiences par users */
    @GetMapping
    public ResponseEntity<Page<ResponseExperienceDto>> listByUtilisateur(
            @RequestParam Long utilisateurId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(service.listByUtilisateur(utilisateurId, page, size));
    }

    /** Mise a jour */
    @PutMapping("/{id}")
    public ResponseEntity<ResponseExperienceDto> update(@PathVariable Long id,
                                                        @Valid @RequestBody RequestExperienceDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    /** Suppresion */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
