package com.hopital.controller;

import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;

import com.hopital.entity.Consultation;
import com.hopital.entity.Parametre;
import com.hopital.entity.User;
import com.hopital.service.ConsultationService;

import randy.framework.annotation.RAuthenticated;
import randy.framework.annotation.RController;
import randy.framework.annotation.RRestApi;
import randy.framework.annotation.RUrlMapping;
import randy.framework.model.RApiResponse;
import randy.framework.model.RSession;

@RController
@RAuthenticated(roles = { "MEDECIN" })
public class ConsultationController {
    @RUrlMapping(value = "/consultations/nouvelle", method = "GET")
    public String page() {
        return "consultation";
    }

    @RRestApi
    @RUrlMapping(value = "/api/consultations", method = "POST")
    public RApiResponse create(Integer idPatient, Integer idEtablissement,
            Parametre param, Integer[] idMedicament, Integer[] qte, String[] posologie,
            RSession session, ApplicationContext ctx) {
        if (idPatient == null || idEtablissement == null) {
            return RApiResponse.error(422, "Choisissez le patient et l'établissement.");
        }
        User medecin = session.get("user", User.class);
        try {
            Consultation c = ctx.getBean(ConsultationService.class)
                    .creer(idPatient, medecin.getId(), idEtablissement, param,
                            idMedicament, qte, posologie);
            return RApiResponse.ok("id", c.getId());
        } catch (IllegalArgumentException e) {
            return RApiResponse.error(422, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return RApiResponse.error(422,
                    "Valeur refusée (paramètre hors limites, ou patient / établissement / médicament inconnu).");
        }
    }

    @RRestApi
    @RUrlMapping(value = "/api/consultations", method = "GET")
    public RApiResponse list(Integer idPatient, ApplicationContext ctx) {
        if (idPatient == null) {
            return RApiResponse.error(422, "Paramètre manquant : idPatient.");
        }
        return RApiResponse.ok("consultations", ctx.getBean(ConsultationService.class).historique(idPatient));
    }
}
