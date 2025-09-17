package com.aconids.cvtheque.medical.web;

import com.aconids.cvtheque.medical.resources.requests.RequestStatutConditionDto;
import com.aconids.cvtheque.medical.resources.responses.ResponseStatutConditionDto;
import com.aconids.cvtheque.medical.services.interfaces.IStatutConditionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statut-condition")
@RequiredArgsConstructor
public class StatutConditionController {

    private final IStatutConditionService service;

    @PostMapping
    public ResponseEntity<ResponseStatutConditionDto> create(@Valid @RequestBody RequestStatutConditionDto dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseStatutConditionDto> update(@PathVariable Long id, @Valid @RequestBody RequestStatutConditionDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseStatutConditionDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ResponseStatutConditionDto>> list(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                           @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.ok(service.list(page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
