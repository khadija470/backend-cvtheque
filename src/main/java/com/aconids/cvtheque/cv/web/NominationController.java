package com.aconids.cvtheque.cv.web;

import com.aconids.cvtheque.cv.resources.requests.RequestNominationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseFormationDto;
import com.aconids.cvtheque.cv.resources.responses.ResponseNominationDto;
import com.aconids.cvtheque.cv.services.interfaces.INominationService;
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
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/nominations")
@RequiredArgsConstructor
@Validated
public class NominationController {

    private final INominationService service;

    @PostMapping
    public ResponseEntity<ResponseNominationDto> create(@Valid @RequestBody RequestNominationDto dto) {
        var out = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(out.id()).toUri();
        return ResponseEntity.created(location).body(out);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseNominationDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ResponseNominationDto>> listByUtilisateur(
            @RequestParam Long utilisateurId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
            var p = service.listByUtilisateur(utilisateurId, page, size);
            return ResponseEntity.ok(PageResponse.of(p));
    }

    /** Filtre par période */
    @GetMapping("/by-periode")
    public ResponseEntity<List<ResponseNominationDto>> listByPeriode(
            @RequestParam Long utilisateurId,
            @RequestParam LocalDate start,
            @RequestParam LocalDate end) {
        return ResponseEntity.ok(service.listByUtilisateurAndPeriode(utilisateurId, start, end));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseNominationDto> update(@PathVariable Long id, @Valid @RequestBody RequestNominationDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
