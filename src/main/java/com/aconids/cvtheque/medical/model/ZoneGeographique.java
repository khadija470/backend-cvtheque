package com.aconids.cvtheque.medical.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "zone_geographique")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ZoneGeographique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_zone", nullable = false)
    private String nomZone;

    private String ville;

    private String Commune;
}
