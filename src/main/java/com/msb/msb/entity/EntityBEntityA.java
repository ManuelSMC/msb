package com.msb.msb.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "entityb_entitya")
@Data
public class EntityBEntityA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "entityb_id")
    private EntityB entityB;

    @Column(name = "entitya_id")
    private Integer entityAId;
}