package com.aconids.cvtheque.medical.model;

import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "statut_condition", indexes = @Index(name = "ux_statut_condition_code", columnList = "code", unique = true))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StatutCondition {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_statut_condition")
    private Long id;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 120)
    private String description;
}

