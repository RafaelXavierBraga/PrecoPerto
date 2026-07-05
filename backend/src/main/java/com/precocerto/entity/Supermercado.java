package com.precoperto.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;

@Entity
@Table(name = "supermercados")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Supermercado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 255)
    private String endereco;

    // Ponto geoespacial PostGIS (longitude, latitude)
    @Column(columnDefinition = "GEOMETRY(Point, 4326)", nullable = false)
    private Point localizacao;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;
}
