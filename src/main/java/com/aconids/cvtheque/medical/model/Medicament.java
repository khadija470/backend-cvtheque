package com.aconids.cvtheque.medical.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "medicament")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Medicament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMedicament;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String posologie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_dossier", insertable = false, updatable = false)
    private DossierMedical dossierMedical;
}