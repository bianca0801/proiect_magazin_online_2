package com.magazin.manager.entity;

import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@Data
@EqualsAndHashCode
@Embeddable
public class ComandaId implements Serializable {

    private Long idClient;
    private Long idProdus;

    public ComandaId() {}

    public ComandaId(Long idClient, Long idProdus) {
        this.idClient = idClient;
        this.idProdus = idProdus;
    }
}