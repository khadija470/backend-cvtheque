package com.aconids.cvtheque.user.web;
import com.aconids.cvtheque.shared.web.PageResponse;
import com.aconids.cvtheque.user.resources.requests.RequestServiceDto;
import com.aconids.cvtheque.user.resources.responses.*;
import com.aconids.cvtheque.user.services.interfaces.IService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

    private final IService service;

    @PostMapping
    public ResponseEntity<ResponseServiceDto> create(@Valid @RequestBody RequestServiceDto dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseServiceDto> update(@PathVariable Long id, @Valid @RequestBody RequestServiceDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseServiceDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ResponseServiceDto>> list(@RequestParam(defaultValue = "0") @Min(0) int page,
                                                                 @RequestParam(defaultValue = "10") @Min(1) int size) {
        var p = service.list(page, size);
        return ResponseEntity.ok(PageResponse.of(p));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* hiérarchie */
    @GetMapping("/{id}/children")
    public ResponseEntity<List<ResponseServiceDto>> children(@PathVariable Long id) {
        return ResponseEntity.ok(service.listChildren(id));
    }

    @GetMapping("/{id}/tree")
    public ResponseEntity<ResponseServiceNodeDto> tree(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTree(id));
    }
}
