package com.hopital.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.hopital.entity.Consultation;
import com.hopital.entity.LigneOrdonnance;
import com.hopital.entity.Ordonnance;
import com.hopital.entity.Parametre;
import com.hopital.repository.ConsultationRepository;
import com.hopital.repository.LigneOrdonnanceRepository;
import com.hopital.repository.OrdonnanceRepository;
import com.hopital.repository.ParametreRepository;

@Service
public class ConsultationService {
    private final ConsultationRepository consultationRepository;
    private final LigneOrdonnanceRepository ligneOrdonnanceRepository;
    private final ParametreRepository parametreRepository;
    private final OrdonnanceRepository ordonnanceRepository;

    public ConsultationService(ConsultationRepository consultationRepository,
            LigneOrdonnanceRepository ligneOrdonnanceRepository,
            ParametreRepository parametreRepository, OrdonnanceRepository ordonnanceRepository) {
        this.consultationRepository = consultationRepository;
        this.ligneOrdonnanceRepository = ligneOrdonnanceRepository;
        this.parametreRepository = parametreRepository;
        this.ordonnanceRepository = ordonnanceRepository;
    }

    public Consultation creer(int idPatient, int idMedecin, int idEtablissement,
            Parametre param, Integer[] idMedicaments, Integer[] quantite, String[] posologie) {
        int n = verifierLignes(idMedicaments, quantite, posologie);
        
        Consultation consultation = new Consultation();
        consultation.setIdPatient(idPatient);
        consultation.setIdMedecin(idMedecin);
        consultation.setIdEtablissement(idEtablissement);
        consultation.setDateHeureConsultation(LocalDateTime.now().toString());
        consultationRepository.save(consultation);
        
        Parametre p = param != null ? param : new Parametre();
        p.setId(null);
        p.setIdConsultation(consultation.getId());
        parametreRepository.save(p);

        Ordonnance ordonnance = new Ordonnance();
        ordonnance.setIdConsultation(consultation.getId());
        ordonnanceRepository.save(ordonnance);

        for (int i = 0; i < n; i++) {
            LigneOrdonnance ligne = new LigneOrdonnance();
            ligne.setIdOrdonnance(ordonnance.getId());
            ligne.setIdMedicament(idMedicaments[i]);
            ligne.setQuantite(quantite[i]);
            ligne.setPosologie(posologie[i].trim());
            ligneOrdonnanceRepository.save(ligne);
        }
        return consultation;
    }
    // une consultation recoit une cle "lignes" avec ses medicaments
    public List<Map<String, Object>> historique(int idPatient) {
        Map<Object, List<Map<String, Object>>> lignesParConsultation = new HashMap<>();
        for (Map<String, Object> ligne : consultationRepository.lignesParPatient(idPatient)) {
            lignesParConsultation.computeIfAbsent(ligne.remove("id_consultation"), k -> new ArrayList<>()).add(ligne);
        }
        List<Map<String, Object>> consultations = consultationRepository.listeParPatient(idPatient);
        for (Map<String, Object> c : consultations) {
            c.put("lignes", lignesParConsultation.getOrDefault(c.get("id"), List.of()));
        }
        return consultations;
    }

    public int verifierLignes(Integer[] idMedicament, Integer[] qte, String[] posologie) {
        int n = idMedicament == null ? 0 : idMedicament.length;
        if((qte == null ? 0 : qte.length) !=n || (posologie == null ? 0 : posologie.length) != n)
        {
            throw new IllegalArgumentException("Lignes d'ordonnance incompletes");
        }
        for (int i = 0; i < n; i++) {
            if (idMedicament[i] == null || qte[i] == null || posologie[i] == null || posologie[i].isBlank())
            {
                throw new IllegalArgumentException("Ligne " + (i + 1) + " : medicament, quantite et posologie sont obligatoires");
            }
        }
        return n;
    }
}
