package com.aconids.cvtheque.medical.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "condition_medicale")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConditionMedicale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCondition;

    @Column(nullable = false)
    private String description;

    @Column(name = "date_diagnostique")
    private LocalDate dateDiagnostique;

    @Column(name = "date_derniere_consultation")
    private LocalDate dateDerniereConsultation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_dossier", insertable = false, updatable = false)
    private DossierMedical dossierMedical;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_statut_condition", insertable = false, updatable = false)
    private StatutCondition statutCondition;
}
