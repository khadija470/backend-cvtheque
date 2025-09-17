package com.aconids.cvtheque.user.web;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.shared.web.PageResponse;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import com.aconids.cvtheque.profiles.resources.responses.ProfilePageResponse;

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

    @GetMapping("/profiles")
    public ResponseEntity<ProfilePageResponse> listAllProfiles(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "6") @Min(1) int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String education,
            @RequestParam(required = false) String age,
            @RequestParam(required = false) String skills,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "relevance") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {


        return ResponseEntity.ok(service.filterProfiles(page,size,search,department,experience,location,education,age,skills,role,sortBy,sortOrder));
    }
}