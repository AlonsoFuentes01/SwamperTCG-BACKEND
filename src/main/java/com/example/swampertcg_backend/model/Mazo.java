package com.example.swampertcg_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="mazo") @Getter @Setter
public class Mazo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String nombre;
 @Column(length=1000) private String descripcion;
 @Column(name="fecha_creacion", nullable=false, updatable=false) private Instant fechaCreacion = Instant.now();
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="usuario_id", nullable=false) private Usuario usuario;
 @OneToMany(mappedBy="mazo", cascade=CascadeType.ALL, orphanRemoval=true) @OrderBy("id ASC") private List<MazoCarta> cartas = new ArrayList<>();
}
