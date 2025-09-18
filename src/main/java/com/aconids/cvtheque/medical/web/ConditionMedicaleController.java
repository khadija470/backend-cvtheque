package com.aconids.cvtheque.medical.web;

import com.aconids.cvtheque.medical.model.StatutCondition;
import com.aconids.cvtheque.medical.resources.requests.RequestConditionMedicaleDTO;
import com.aconids.cvtheque.medical.resources.responses.ResponseConditionMedicaleDTO;
import com.aconids.cvtheque.medical.services.interfaces.IConditionMedicaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conditions-medicales")
@RequiredArgsConstructor
@Tag(name = "Conditions Médicales", description = "APIs pour la gestion des conditions médicales")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ConditionMedicaleController {

    private final IConditionMedicaleService conditionMedicaleService;

    @PostMapping
    @Operation(summary = "Créer une condition médicale")
    public ResponseEntity<ResponseConditionMedicaleDTO> createCondition(@Valid @RequestBody RequestConditionMedicaleDTO createDTO) {
        ResponseConditionMedicaleDTO createdCondition = conditionMedicaleService.createCondition(createDTO);
        return new ResponseEntity<>(createdCondition, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une condition médicale par ID")
    public ResponseEntity<ResponseConditionMedicaleDTO> getConditionById(@PathVariable Long id) {
        ResponseConditionMedicaleDTO condition = conditionMedicaleService.getConditionById(id);
        return ResponseEntity.ok(condition);
    }

    @GetMapping("/dossier/{idDossier}")
    @Operation(summary = "Récupérer les conditions médicales d'un dossier")
    public ResponseEntity<List<ResponseConditionMedicaleDTO>> getConditionsByDossier(@PathVariable Long idDossier) {
        List<ResponseConditionMedicaleDTO> conditions = conditionMedicaleService.getConditionsByDossier(idDossier);
        return ResponseEntity.ok(conditions);
    }

    @GetMapping("/dossier/{idDossier}/statut/{idStatut}")
    @Operation(summary = "Récupérer les conditions médicales par dossier et statut")
    public ResponseEntity<List<ResponseConditionMedicaleDTO>> getConditionsByDossierAndStatut(
            @PathVariable Long idDossier,
            @PathVariable Long idStatut) {
        List<ResponseConditionMedicaleDTO> conditions = conditionMedicaleService.getConditionsByDossierAndStatut(idDossier, idStatut);
        return ResponseEntity.ok(conditions);
    }

    @GetMapping("/dossier/{idDossier}/suivi-requis")
    @Operation(summary = "Récupérer les conditions nécessitant un suivi")
    public ResponseEntity<List<ResponseConditionMedicaleDTO>> getConditionsNeedingFollowUp(
            @PathVariable Long idDossier,
            @RequestParam(defaultValue = "6") int monthsAgo) {
        List<ResponseConditionMedicaleDTO> conditions = conditionMedicaleService.getConditionsNeedingFollowUp(idDossier, monthsAgo);
        return ResponseEntity.ok(conditions);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une condition médicale")
    public ResponseEntity<ResponseConditionMedicaleDTO> updateCondition(
            @PathVariable Long id,
            @Valid @RequestBody RequestConditionMedicaleDTO updateDTO) {
        ResponseConditionMedicaleDTO updatedCondition = conditionMedicaleService.updateCondition(id, updateDTO);
        return ResponseEntity.ok(updatedCondition);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Mettre à jour le statut d'une condition médicale")
    public ResponseEntity<ResponseConditionMedicaleDTO> updateConditionStatus(
            @PathVariable Long id,
            @RequestParam StatutCondition statut) {
        ResponseConditionMedicaleDTO updatedCondition = conditionMedicaleService.updateConditionStatus(id, statut);
        return ResponseEntity.ok(updatedCondition);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une condition médicale")
    public ResponseEntity<Void> deleteCondition(@PathVariable Long id) {
        conditionMedicaleService.deleteCondition(id);
        return ResponseEntity.noContent().build();
    }

//    @GetMapping("/statuts")
//    @Operation(summary = "Récupérer tous les statuts possibles")
//    public ResponseEntity<StatutCondition[]> getAllStatuts() {
//        return ResponseEntity.ok(StatutCondition.values());
//    }
//
//    @GetMapping("/dossier/{idDossier}/statistiques")
//    @Operation(summary = "Récupérer les statistiques des conditions par statut")
//    public ResponseEntity<Map<StatutCondition, Long>> getConditionCountByStatus(@PathVariable Long idDossier) {
//        Map<StatutCondition, Long> statistics = conditionMedicaleService.getConditionCountByStatus(idDossier);
//        return ResponseEntity.ok(statistics);
//    }
}