package com.aconids.cvtheque.user.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "utilisateur",
        indexes = {
                @Index(name = "idx_utilisateur_email", columnList = "email", unique = true),
                @Index(name = "idx_utilisateur_matricule", columnList = "matricule")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long id;

    @Column(nullable = false) private String prenom;
    @Column(nullable = false) private String nom;
    @Column(name = "date_naissance") private LocalDate dateNaissance;

    @Column(name = "actif", nullable = true)
    private boolean actif;

    private String nationalite;

    @Column(name = "etat_civil")
    private Long etatCivilId;

    @Column(name = "nbr_enfants") private Integer nombreEnfants;

    @Column(nullable = false, unique = true) private String email;
    private String telephone;
    private String adresse;

    private String matricule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etat_civil_id")
    private EtatCivil etatCivil;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_service")
    private Service service;


    @Column(name = "idservice") private Long idService;

    @Column(name = "prenom_contact") private String prenomContact;
    @Column(name = "nom_contact") private String nomContact;
    @Column(name = "email_contact") private String emailContact;
    @Column(name = "telephone_contact") private String telephoneContact;
}
