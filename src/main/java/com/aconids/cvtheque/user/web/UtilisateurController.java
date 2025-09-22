package com.aconids.cvtheque.user.web;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.iam.dto.UserRolesRequest;
import com.aconids.cvtheque.iam.services.interfaces.IamService;
import com.aconids.cvtheque.shared.web.PageResponse;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurUpdateDto;
import com.aconids.cvtheque.user.resources.requests.UserSearchRequest;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final IUtilisateurService service;
    private final IamService iamService;

    @PostMapping
    public ResponseEntity<ResponseUtilisateurDto> create(@Valid @RequestBody RequestUtilisateurDto dto) {
        var res = service.createUser(dto);
        return ResponseEntity.status(201).body(res);
    }


    @PostMapping("/search")
    public ResponseEntity<PageResponse<ResponseUtilisateurDto>> search(@RequestBody UserSearchRequest body) {
        var users = service.search(body);
        return ResponseEntity.ok(PageResponse.of(users));
    }

    @PostMapping("/{matricule}/status")
    public ResponseEntity<Void> activateOrdeactivate(@PathVariable String matricule,@RequestParam boolean enabled) {
        service.activateOrdeactivate(matricule,enabled);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{matricule}")
    public ResponseEntity<ResponseUtilisateurDto> update(
            @RequestBody @Valid RequestUtilisateurUpdateDto body) {
        return ResponseEntity.ok(service.update(body));
    }

    @GetMapping("/{matricule}/roles")
    public ResponseEntity<List<String>> getRoles(
            @PathVariable String matricule
    ) {
        return ResponseEntity.ok(iamService.getUserRolesByMatricule(matricule));
    }



}
