package com.hopital.repository;

import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hopital.entity.Parametre;

import randy.framework.repository.RGenericRepository;

@Repository
public class ParametreRepository extends RGenericRepository<Parametre> {
    public ParametreRepository(JdbcTemplate jdbc) {
        super(jdbc, Parametre.class, "parametre");
    }

    public Optional<Parametre> findByIdConsultation(int idConsultation) {
        return findOneBy("id_consultation", idConsultation);
    }
}
