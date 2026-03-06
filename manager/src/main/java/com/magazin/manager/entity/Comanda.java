package com.magazin.manager.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "comenzi")
public class Comanda {


    @EmbeddedId
    private ComandaId id = new ComandaId();

    @ManyToOne
    @MapsId("idClient")
    @JoinColumn(name = "idClient")
    private Client client;

    @ManyToOne
    @MapsId("idProdus")
    @JoinColumn(name = "idProdus")
    private Produs produs;

    private Integer cantitate;

    private LocalDate dataAchizitie = LocalDate.now();
}