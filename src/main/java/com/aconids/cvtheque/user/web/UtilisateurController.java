package com.aconids.cvtheque.user.web;
import com.aconids.cvtheque.cv.resources.responses.ResponseUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurDto;
import com.aconids.cvtheque.user.resources.requests.RequestUtilisateurUpdateDto;
import com.aconids.cvtheque.user.services.interfaces.IUtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final IUtilisateurService service;

    @PostMapping
    public ResponseEntity<ResponseUtilisateurDto> create(@Valid @RequestBody RequestUtilisateurDto dto) {
        var res = service.createUser(dto);
        return ResponseEntity.status(201).body(res);
    }

    @PostMapping("/{matricule}/status")
    public ResponseEntity<Void> activateOrdeactivate(@PathVariable String matricule,@RequestParam boolean enabled) {
        service.activateOrdeactivate(matricule,enabled);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    public ResponseEntity<ResponseUtilisateurDto> getUserConnected() {
        return ResponseEntity.ok(service.getProfile());
    }

    @PutMapping("/{matricule}")
    public ResponseEntity<ResponseUtilisateurDto> update(
            @RequestBody @Valid RequestUtilisateurUpdateDto body) {
        return ResponseEntity.ok(service.update(body));
    }

}
