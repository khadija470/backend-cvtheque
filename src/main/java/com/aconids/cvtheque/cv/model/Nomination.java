package com.aconids.cvtheque.cv.model;

import com.aconids.cvtheque.user.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "nomination", indexes = { @Index(name = "idx_nomination_user", columnList = "id_user") })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Nomination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nomination")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private Utilisateur utilisateur;

    @Column(nullable = false) private String titre;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "date_nomination")
    private LocalDate dateNomination;

    @Column(name = "id_document")
    private Long idDocument;
}