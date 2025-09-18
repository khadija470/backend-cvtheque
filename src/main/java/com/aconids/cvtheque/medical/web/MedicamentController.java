package com.aconids.cvtheque.medical.web;

import com.aconids.cvtheque.medical.resources.requests.RequestMedicamentDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseMedicamentDTO;
import com.aconids.cvtheque.medical.services.interfaces.IMedicamentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/medicaments")
@RequiredArgsConstructor
@Tag(name = "Médicaments", description = "APIs pour la gestion des médicaments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MedicamentController {

    private final IMedicamentService medicamentService;

    @PostMapping
    @Operation(summary = "Créer un médicament")
    public ResponseEntity<ResponseMedicamentDTO> createMedicament(@Valid @RequestBody RequestMedicamentDTO createDTO) {
        ResponseMedicamentDTO createdMedicament = medicamentService.createMedicament(createDTO);
        return new ResponseEntity<>(createdMedicament, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un médicament par ID")
    public ResponseEntity<ResponseMedicamentDTO> getMedicamentById(@PathVariable Long id) {
        ResponseMedicamentDTO medicament = medicamentService.getMedicamentById(id);
        return ResponseEntity.ok(medicament);
    }

    @GetMapping("/dossier/{idDossier}")
    @Operation(summary = "Récupérer les médicaments d'un dossier")
    public ResponseEntity<List<ResponseMedicamentDTO>> getMedicamentsByDossier(@PathVariable Long idDossier) {
        List<ResponseMedicamentDTO> medicaments = medicamentService.getMedicamentsByDossier(idDossier);
        return ResponseEntity.ok(medicaments);
    }

    @GetMapping("/dossier/{idDossier}/search")
    @Operation(summary = "Rechercher des médicaments par mot-clé")
    public ResponseEntity<List<ResponseMedicamentDTO>> searchMedicaments(
            @PathVariable Long idDossier,
            @RequestParam String keyword) {
        List<ResponseMedicamentDTO> medicaments = medicamentService.searchMedicaments(idDossier, keyword);
        return ResponseEntity.ok(medicaments);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un médicament")
    public ResponseEntity<ResponseMedicamentDTO> updateMedicament(
            @PathVariable Long id,
            @Valid @RequestBody RequestMedicamentDTO updateDTO) {
        ResponseMedicamentDTO updatedMedicament = medicamentService.updateMedicament(id, updateDTO);
        return ResponseEntity.ok(updatedMedicament);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un médicament")
    public ResponseEntity<Void> deleteMedicament(@PathVariable Long id) {
        medicamentService.deleteMedicament(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dossier/{idDossier}/count")
    @Operation(summary = "Compter les médicaments d'un dossier")
    public ResponseEntity<Long> countMedicamentsByDossier(@PathVariable Long idDossier) {
        Long count = medicamentService.countMedicamentsByDossier(idDossier);
        return ResponseEntity.ok(count);
    }
}