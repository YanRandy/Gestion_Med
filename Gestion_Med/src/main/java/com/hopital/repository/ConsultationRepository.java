package com.hopital.repository;

import java.util.List;
import java.util.Map;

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

    // consultations d'un patient avec qui, ou, param du plus recentes
    public List<Map<String, Object>> listeParPatient(int idPatient) {
        return jdbc.queryForList("""
                SELECT c.id,
                       to_char(c.date_heure_consultation, 'YYYY-MM-DD HH24:MI') AS date_heure_consultation,
                       e.nom      AS etablissement,
                       -- « Nom Prénoms » ; sans nom, le début du username (jamais un email entier)
                       COALESCE(NULLIF(concat_ws(' ', u.nom, u.prenoms), ''),
                                split_part(u.username, '@', 1)) AS medecin,
                       p.pouls, p.temperature, p.tension, p.poids, p.taille
                FROM consultation c
                JOIN etablissement e  ON e.id = c.id_etablissement
                JOIN users u          ON u.id = c.id_medecin
                LEFT JOIN parametre p ON p.id_consultation = c.id
                WHERE c.id_patient = ?
                ORDER BY c.date_heure_consultation DESC
                """, idPatient);
    }

    // les lignes d'ordonnance des consultations d'un patient
    public List<Map<String, Object>> lignesParPatient(int idPatient) {
        return jdbc.queryForList("""
            SELECT o.id_consultation, m.libelle AS medicament, l.quantite, l.posologie
            FROM ligne_ordonnance l
            JOIN ordonnance o ON o.id = l.id_ordonnance
            JOIN medicament m ON m.id = l.id_medicament
            JOIN consultation c ON c.id = o.id_consultation
            WHERE c.id_patient = ?""", idPatient);
    }
}
