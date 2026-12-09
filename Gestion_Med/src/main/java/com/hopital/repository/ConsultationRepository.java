package com.hopital.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.hopital.entity.Consultation;

import randy.framework.repository.RGenericRepository;

@Repository
public class ConsultationRepository extends RGenericRepository<Consultation> {
    public ConsultationRepository(JdbcTemplate jdbc) {
        super(jdbc, Consultation.class, "consultation");
    }

    @Override
    public List<Consultation> findAll() {
        return jdbc.query("SELECT * FROM consultation ORDER BY date_heure_consultation DESC", mapper);
    }

    public List<Consultation> findByIdPatient(int idPatient) {
        return jdbc.query("SELECT * FROM consultation WHERE id_patient = ? ORDER BY date_heure_consultation DESC",
                mapper, idPatient);
    }

    public List<Consultation> findByIdMedecin(int idMedecin) {
        return jdbc.query("SELECT * FROM consultation WHERE id_medecin = ? ORDER BY date_heure_consultation DESC",
                mapper, idMedecin);
    }
}
