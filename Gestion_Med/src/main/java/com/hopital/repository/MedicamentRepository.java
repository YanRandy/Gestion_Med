package com.hopital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hopital.entity.Medicament;

import randy.framework.repository.RGenericRepository;

@Repository
public class MedicamentRepository extends RGenericRepository<Medicament> {
    public MedicamentRepository(JdbcTemplate jdbc) {
        super(jdbc, Medicament.class, "medicament");
    }

    @Override
    public List<Medicament> findAll() {
        return jdbc.query("SELECT * FROM medicament ORDER BY libelle", mapper);
    }

    public Optional<Medicament> findByLibelle(String libelle) {
        return findOneBy("libelle", libelle);
    }
}
