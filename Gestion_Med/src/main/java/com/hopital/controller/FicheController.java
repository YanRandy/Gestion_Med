package com.hopital.controller;

import org.springframework.context.ApplicationContext;

import com.hopital.service.ConsultationService;
import com.hopital.service.PatientService;

import randy.framework.annotation.RApiKey;
import randy.framework.annotation.RController;
import randy.framework.annotation.RRestApi;
import randy.framework.annotation.RUrlMapping;
import randy.framework.model.RApiResponse;

/**
 * Fiche patient pour le serveur fiche-patient (lien du QR code) : clé d'API, pas de session.
 * On cherche par code d'accès et pas par id : un id se devine (12, 13...), un code non.
 */
@RApiKey
@RController
public class FicheController {
    @RRestApi
    @RUrlMapping(value = "/api/fiche", method = "GET")
    public RApiResponse fiche(String code, ApplicationContext ctx) {
        if (code == null || code.isBlank()) {
            return RApiResponse.error(422, "Paramètre manquant : code.");
        }
        return ctx.getBean(PatientService.class).findByCodeAcces(code)
                .map(p -> RApiResponse.ok("patient", p)
                        .with("consultations", ctx.getBean(ConsultationService.class).historique(p.getId())))
                .orElseGet(() -> RApiResponse.error(404, "Patient introuvable."));
    }
}
