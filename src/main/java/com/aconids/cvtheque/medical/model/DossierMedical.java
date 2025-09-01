package com.aconids.cvtheque.medical.model;

import com.aconids.cvtheque.user.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dossier_medical")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DossierMedical {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "niveau_risque")
    private String NiveauRisque;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_geographique", nullable = false)
    private ZoneGeographique zoneGeographique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medecin_traitant"   )
    private Utilisateur medecinTraitant;

}
