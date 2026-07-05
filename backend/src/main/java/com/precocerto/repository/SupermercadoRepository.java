package com.precoperto.repository;

import com.precoperto.entity.Supermercado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupermercadoRepository extends JpaRepository<Supermercado, Long> {
    // Supermercados são populados pelo administrador (seed na migration).
    // Operações de leitura herdadas de JpaRepository (findAll, findById).
}
