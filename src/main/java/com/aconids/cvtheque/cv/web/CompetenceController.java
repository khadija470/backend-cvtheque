package com.aconids.cvtheque.cv.web;
import com.aconids.cvtheque.cv.resources.requests.RequestCompetenceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseCompetenceDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseExperienceDto;
import com.aconids.cvtheque.cv.services.interfaces.ICompetenceService;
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
@RequestMapping("/api/competences")
@RequiredArgsConstructor
@Validated
public class CompetenceController {

    private final ICompetenceService service;

    @PostMapping
    public ResponseEntity<ResponseCompetenceDto> create(@Valid @RequestBody RequestCompetenceDto dto) {
        var out = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(out.id()).toUri();
        return ResponseEntity.created(location).body(out);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseCompetenceDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ResponseCompetenceDto>> listByUtilisateur(
            @RequestParam Long utilisateurId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
            var p = service.listByUtilisateur(utilisateurId, page, size);
            return ResponseEntity.ok(PageResponse.of(p));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseCompetenceDto> update(@PathVariable Long id, @Valid @RequestBody RequestCompetenceDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}