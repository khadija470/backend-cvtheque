package com.aconids.cvtheque.accord.model;

import com.aconids.cvtheque.user.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "rapport_satisfaction")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RapportSatisfaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String statut;

    @Column(name = "date_creation", nullable = false)
    private LocalDate DateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private Utilisateur utilisateur;
}
