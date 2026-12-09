package com.hopital.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hopital.entity.LigneOrdonnance;

import randy.framework.repository.RGenericRepository;

@Repository
public class LigneOrdonnanceRepository extends RGenericRepository<LigneOrdonnance> {
    public LigneOrdonnanceRepository(JdbcTemplate jdbc) {
        super(jdbc, LigneOrdonnance.class, "ligne_ordonnance");
    }

    public List<LigneOrdonnance> findByIdOrdonnance(int idOrdonnance) {
        return jdbc.query("SELECT * FROM ligne_ordonnance WHERE id_ordonnance = ? ORDER BY id", mapper, idOrdonnance);
    }
}
