package com.hopital.service;

import com.hopital.entity.Patient;
import com.hopital.entity.User;
import com.hopital.repository.PatientRepository;
import com.hopital.validation.PatientValidation;
import com.hopital.validation.UserValidation;
// import com.hopital.validation.CinUnique; // vérificateur RValidation, pas utilisé pour le moment
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import randy.framework.util.RTransaction;
import randy.framework.validation.RValidationException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserService userService;
    private final PatientValidation patientValidation;
    private final UserValidation userValidation;
    private final QrCodeService qrCodeService;

    public PatientService(PatientRepository patientRepository, UserService userService,
                          PatientValidation patientValidation, UserValidation userValidation,
                          QrCodeService qrCodeService) {
        this.patientRepository = patientRepository;
        this.userService = userService;
        this.patientValidation = patientValidation;
        this.userValidation = userValidation;
        this.qrCodeService = qrCodeService;
    }

    public Patient create(Patient patient) {
        patientValidation.verifierCreation(patient);
        patient.setIdUser(null);
        try {
            return patientRepository.save(patient);
        } catch (DuplicateKeyException e) {
            throw doublon(e);
        }
    }

    /** Modifie la fiche ; l'accès patient (idUser) n'est pas touché. */
    public Patient update(Patient patient) {
        patientValidation.verifierModification(patient);
        Patient existing = patientRepository.findById(patient.getId()).orElseThrow();
        patient.setIdUser(existing.getIdUser());
        try {
            patientRepository.update(patient);
        } catch (DuplicateKeyException e) {
            throw doublon(e);
        }
        return patientRepository.findById(patient.getId()).orElse(patient);
    }

    /** Même CIN enregistrée entre la vérification et l'écriture : la contrainte UNIQUE refuse → 422 au lieu de 500. */
    private static RuntimeException doublon(DuplicateKeyException e) {
        if (!String.valueOf(e.getMessage()).contains("num_cin")) {
            return e;
        }
        // return new RValidationException("numCin", "unique", CinUnique.MESSAGE);
        return new RValidationException("numCin", "unique", "Ce numéro de CIN est déjà enregistré.");
    }

    /** Supprime la fiche, le compte d'accès du patient s'il existe, puis son QR code. */
    public void delete(Integer id) {
        patientValidation.verifierSuppression(id);
        Patient patient = patientRepository.findById(id).orElseThrow();
        try {
            patientRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new RValidationException("id", "consultations",
                    "Ce patient a des consultations : son dossier ne peut pas être supprimé.");
        }
        if (patient.getIdUser() != null) {
            userService.delete(patient.getIdUser());
        }
        RTransaction.apresCommit(() -> qrCodeService.supprimer(id)); // le fichier, seulement si la base a validé
    }

    public List<Patient> findAll() {
        return patientRepository.findAll();
    }

    public Optional<Patient> findById(int id) {
        return patientRepository.findById(id);
    }

    public Optional<UUID> findCodeAcces(int id) {
        return patientRepository.findCodeAcces(id);
    }

    /** Code du lien QR : un texte qui n'est pas un UUID ne trouve personne (pas d'erreur SQL). */
    public Optional<Patient> findByCodeAcces(String code) {
        if (code == null) {
            return Optional.empty();
        }
        try {
            return patientRepository.findByCodeAcces(UUID.fromString(code.trim()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public Optional<Patient> findByUser(int idUser) {
        return patientRepository.findByIdUser(idUser);
    }

    public List<Patient> search(String nom) {
        if (nom == null || nom.isBlank()) {
            return patientRepository.findAll();
        }
        return patientRepository.searchByNom(nom.trim());
    }

    public User createAccess(int idPatient, String email, String password) {
        Patient patient = patientRepository.findById(idPatient).orElse(null);
        userValidation.verifierAccesPatient(patient, email, password);
        User user = userService.create(email, email, password, UserService.ROLE_PATIENT);
        patient.setIdUser(user.getId());
        patientRepository.update(patient);
        return user;
    }
}
