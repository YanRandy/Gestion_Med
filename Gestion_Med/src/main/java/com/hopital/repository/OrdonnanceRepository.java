package com.hopital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hopital.entity.Ordonnance;

import randy.framework.repository.RGenericRepository;

@Repository
public class OrdonnanceRepository extends RGenericRepository<Ordonnance> {
    public OrdonnanceRepository(JdbcTemplate jdbc) {
        super(jdbc, Ordonnance.class, "ordonnance");
    }
    
    @Override
    public List<Ordonnance> findAll() {
        return jdbc.query("SELECT * FROM ordonnance ORDER BY created_at DESC", mapper);
    }

    public Optional<Ordonnance> findByIdConsultation(int idConsultation) {
        return findOneBy("id_consultation", idConsultation);
    }
}
