package com.aconids.cvtheque.cv.model;

import com.aconids.cvtheque.user.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competence",
        indexes = { @Index(name = "idx_competence_user_titre", columnList = "id_user,titre") })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Competence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_competence")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false)
    private Utilisateur utilisateur;

    @Column(nullable = false) private String titre;

    @Column(columnDefinition = "text")
    private String description;
}