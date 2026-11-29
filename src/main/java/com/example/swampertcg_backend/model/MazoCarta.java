package com.example.swampertcg_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
@Entity @Table(name="mazo_carta", uniqueConstraints=@UniqueConstraint(name="uk_mazo_producto", columnNames={"mazo_id","producto_id"})) @Getter @Setter
public class MazoCarta {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="mazo_id", nullable=false) private Mazo mazo;
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="producto_id", nullable=false) private Producto producto;
 @Positive @Column(nullable=false) private int cantidad;
}
