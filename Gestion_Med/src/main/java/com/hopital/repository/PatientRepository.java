package com.hopital.repository;

import com.hopital.entity.Patient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import randy.framework.repository.RGenericRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PatientRepository extends RGenericRepository<Patient> {

    public PatientRepository(JdbcTemplate jdbc) {
        super(jdbc, Patient.class, "patient");
    }

    @Override
    public List<Patient> findAll() {
        return jdbc.query("SELECT * FROM patient ORDER BY nom, prenoms", mapper);
    }

    public Optional<Patient> findByNumCin(String numCin) {
        return findOneBy("num_cin", numCin);
    }

    public Optional<Patient> findByIdUser(int idUser) {
        return findOneBy("id_user", idUser);
    }

    /*
     * code_acces n'est pas un champ de Patient : save() et update() ne l'écrivent jamais.
     * On le lit seulement ici, avec des requêtes à part.
     */

    /** Le code d'accès du lien QR de ce patient. */
    public Optional<UUID> findCodeAcces(int id) {
        return jdbc.queryForList("SELECT code_acces FROM patient WHERE id = ?", UUID.class, id)
                .stream().findFirst();
    }

    /** Le patient dont le lien QR porte ce code. */
    public Optional<Patient> findByCodeAcces(UUID code) {
        return findOneBy("code_acces", code);
    }

    public List<Patient> searchByNom(String nom) {
        String pattern = "%" + nom + "%";
        return jdbc.query(
                "SELECT * FROM patient WHERE nom ILIKE ? OR prenoms ILIKE ? OR nom_usage ILIKE ? ORDER BY nom, prenoms",
                mapper, pattern, pattern, pattern);
    }
}
