package com.aconids.cvtheque.user.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "etat_civil",
        indexes = @Index(name = "ux_etat_civil_code", columnList = "code", unique = true))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EtatCivil {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etat_civil")
    private Long id;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 120)
    private String description;
}
