package com.aconids.cvtheque.user.web;

import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.shared.web.PageResponse;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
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
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
@Validated
public class UtilisateurController {

    private final IUtilisateurService service;

    @PostMapping
    public ResponseEntity<ResponseUtilisateurDto> create(@Valid @RequestBody RequestUtilisateurDto dto) {
        var out = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(out.id()).toUri();
        return ResponseEntity.created(location).body(out);
    }

    @GetMapping
    public ResponseEntity<PageResponse<ResponseUtilisateurDto>> listAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        var p = service.listAll(page, size);
        return ResponseEntity.ok(PageResponse.of(p));
    }
}