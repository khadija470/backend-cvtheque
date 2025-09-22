package com.aconids.cvtheque.user.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "service",
        indexes = {
                @Index(name = "ux_service_code", columnList = "code", unique = true),
                @Index(name = "ix_service_nom", columnList = "nom"),
                @Index(name = "idx_service_parent", columnList = "parent")
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idservice")
    private Long id;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(length = 50)
    private String sigle;

    @Column(length = 150)
    private String direction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent")
    private Service parent;

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    private List<Service> enfants = new ArrayList<>();
}