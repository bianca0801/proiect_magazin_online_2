package com.magazin.manager.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "produse")
public class Produs {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProdus")
    private Long id;

    private String nume;
    private Integer pret;
    private String descriere;
    private Integer stoc;
}