package com.aconids.cvtheque.cv.web;

import com.aconids.cvtheque.cv.resources.requests.RequestFormationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseCompetenceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseFormationDto;
import com.aconids.cvtheque.cv.services.interfaces.IFormationService;
import com.aconids.cvtheque.shared.web.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/formations")
@RequiredArgsConstructor
@Validated
public class FormationController {

    private final IFormationService service;

    @PostMapping
    public ResponseEntity<ResponseFormationDto> create(@Valid @RequestBody RequestFormationDto dto) {
        var out = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(out.id()).toUri();
        return ResponseEntity.created(location).body(out);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseFormationDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ResponseFormationDto>> listByUtilisateur(
            @RequestParam Long utilisateurId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
            var p = service.listByUtilisateur(utilisateurId, page, size);
            return ResponseEntity.ok(PageResponse.of(p));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseFormationDto> update(@PathVariable Long id, @Valid @RequestBody RequestFormationDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
