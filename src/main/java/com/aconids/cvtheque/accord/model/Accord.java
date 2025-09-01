package com.aconids.cvtheque.accord.model;

import com.aconids.cvtheque.user.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "accord")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Accord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_accord")
    private Long id;

    @Column(nullable = false)
    private String statut;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "date_creation", nullable = false)
    private LocalDate DateCreation;

    @Column(name = "date_signature", nullable = false)
    private LocalDate DateSignature;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idtype_accord", nullable = false)
    private TypeAccord typeAccord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private Utilisateur utilisateur;
}
