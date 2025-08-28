package com.aconids.cvtheque.cv.model;

import com.aconids.cvtheque.user.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "formation", indexes = { @Index(name = "idx_formation_user", columnList = "iduser") })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_formation")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "iduser", nullable = false)
    private Utilisateur utilisateur;

    @Column(nullable = false) private String intitule;
    @Column(nullable = false) private String ecole;
    private String diplome;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;
}
