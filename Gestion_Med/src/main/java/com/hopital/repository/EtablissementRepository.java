package com.hopital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hopital.entity.Etablissement;

import randy.framework.repository.RGenericRepository;

@Repository
public class EtablissementRepository extends RGenericRepository<Etablissement> {
    public EtablissementRepository(JdbcTemplate jdbc) {
        super(jdbc, Etablissement.class, "etablissement");
    }

    @Override
    public List<Etablissement> findAll() {
        return jdbc.query("SELECT * FROM etablissement ORDER BY nom", mapper);
    }

    public Optional<Etablissement> findByNom(String nom) {
        return findOneBy("nom", nom);
    }
}
