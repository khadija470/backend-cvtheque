package com.aconids.cvtheque.medical.web;

import com.aconids.cvtheque.medical.resources.requests.RequestDossierMedicalDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseDossierMedicalDTO;
import com.aconids.cvtheque.medical.services.interfaces.IDossierMedicalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dossiers-medicaux")
@RequiredArgsConstructor
@Tag(name = "Dossiers Médicaux", description = "APIs pour la gestion des dossiers médicaux")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DossierMedicalController {

    private final IDossierMedicalService dossierMedicalService;

    @PostMapping
    @Operation(summary = "Créer un dossier médical")
    public ResponseEntity<ResponseDossierMedicalDTO> createDossier(@Valid @RequestBody RequestDossierMedicalDTO createDTO) {
        ResponseDossierMedicalDTO createdDossier = dossierMedicalService.createDossier(createDTO);
        return new ResponseEntity<>(createdDossier, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un dossier médical par ID")
    public ResponseEntity<ResponseDossierMedicalDTO> getDossierById(@PathVariable Long id) {
        ResponseDossierMedicalDTO dossier = dossierMedicalService.getDossierById(id);
        return ResponseEntity.ok(dossier);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupérer le dossier médical d'un utilisateur")
    public ResponseEntity<ResponseDossierMedicalDTO> getDossierByUserId(@PathVariable Long userId) {
        ResponseDossierMedicalDTO dossier = dossierMedicalService.getDossierByUserId(userId);
        return ResponseEntity.ok(dossier);
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les dossiers médicaux")
    public ResponseEntity<List<ResponseDossierMedicalDTO>> getAllDossiers() {
        List<ResponseDossierMedicalDTO> dossiers = dossierMedicalService.getAllDossiers();
        return ResponseEntity.ok(dossiers);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un dossier médical")
    public ResponseEntity<ResponseDossierMedicalDTO> updateDossier(
            @PathVariable Long id,
            @Valid @RequestBody RequestDossierMedicalDTO updateDTO) {
        ResponseDossierMedicalDTO updatedDossier = dossierMedicalService.updateDossier(id, updateDTO);
        return ResponseEntity.ok(updatedDossier);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un dossier médical")
    public ResponseEntity<Void> deleteDossier(@PathVariable Long id) {
        dossierMedicalService.deleteDossier(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}/exists")
    @Operation(summary = "Vérifier si un utilisateur a un dossier médical")
    public ResponseEntity<Boolean> dossierExistsForUser(@PathVariable Long userId) {
        boolean exists = dossierMedicalService.dossierExistsForUser(userId);
        return ResponseEntity.ok(exists);
    }

//    @GetMapping("/{id}/statistics")
//    @Operation(summary = "Récupérer les statistiques d'un dossier médical")
//    public ResponseEntity<DossierStatisticsDTO> getDossierStatistics(@PathVariable Long id) {
//        DossierStatisticsDTO statistics = dossierMedicalService.getDossierStatistics(id);
//        return ResponseEntity.ok(statistics);
//    }
}