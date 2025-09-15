package com.aconids.cvtheque.user.web;

import com.aconids.cvtheque.shared.web.PageResponse;
import com.aconids.cvtheque.user.resources.requests.RequestEtatCivilDto;
import com.aconids.cvtheque.user.resources.responses.ResponseEtatCivilDto;
import com.aconids.cvtheque.user.services.interfaces.IEtatCivilService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etat-civil")
@RequiredArgsConstructor
public class EtatCivilController {

    private final IEtatCivilService service;

    @PostMapping
    public ResponseEntity<ResponseEtatCivilDto> create(@Valid @RequestBody RequestEtatCivilDto dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseEtatCivilDto> update(@PathVariable Long id, @Valid @RequestBody RequestEtatCivilDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseEtatCivilDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ResponseEtatCivilDto>> list(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                                   @RequestParam(defaultValue = "10") @Min(1) int size) {
        var p = service.list(page, size);
        return ResponseEntity.ok(PageResponse.of(p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
