package com.magazin.manager.repository;

import com.magazin.manager.entity.Comanda;
import com.magazin.manager.entity.ComandaId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComandaRepository extends JpaRepository<Comanda, ComandaId> {
}