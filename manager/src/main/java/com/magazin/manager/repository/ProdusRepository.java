package com.magazin.manager.repository;

import com.magazin.manager.entity.Produs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdusRepository extends JpaRepository<Produs, Long> {
}