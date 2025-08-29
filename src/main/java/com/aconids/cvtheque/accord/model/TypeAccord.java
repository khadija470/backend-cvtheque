package com.aconids.cvtheque.accord.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "type_accord")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TypeAccord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idtype_accord")
    private Long id;

    @Column(columnDefinition = "text")
    private String description;

    @Column(nullable = false)
    private String code;
}
