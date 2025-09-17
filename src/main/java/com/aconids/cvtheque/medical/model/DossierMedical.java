package com.aconids.cvtheque.medical.model;

import com.aconids.cvtheque.user.model.Utilisateur;

//import com.aconids.cvtheque.user.model.Utilisateur;
//import jakarta.persistence.*;
//import lombok.*;
//
//@Entity
//@Table(name = "dossier_medical")
//@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
//public class DossierMedical {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(name = "niveau_risque")
//    private String NiveauRisque;
//
//    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    @JoinColumn(name = "id_user", nullable = false)
//    private Utilisateur utilisateur;
//
//    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    @JoinColumn(name = "zone_geographique", nullable = false)
//    private ZoneGeographique zoneGeographique;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "medecin_traitant"   )
//    private Utilisateur medecinTraitant;
//
//}

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "dossier_medical")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DossierMedical {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDossier;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "telephone_urgence")
    private String telephoneUrgence;

    @Column(name = "medecin_traitant")
    private String medecinTraitant;

    @Column(name = "nbr_hopitaux")
    private Integer nbrHopitaux;

    @Column(name = "niveau_couverture")
    private String niveauCouverture;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "dossierMedical", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ConditionMedicale> conditionsMedicales;

    @OneToMany(mappedBy = "dossierMedical", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Medicament> medicaments;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
}
