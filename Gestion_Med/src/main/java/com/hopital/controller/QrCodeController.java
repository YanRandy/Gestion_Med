package com.hopital.controller;

import com.hopital.entity.Patient;
import com.hopital.service.PatientService;
import org.springframework.context.ApplicationContext;
import randy.framework.annotation.RApiKey;
import randy.framework.annotation.RController;
import randy.framework.annotation.RRestApi;
import randy.framework.annotation.RUrlMapping;
import randy.framework.model.RApiResponse;

/**
 * Routes du programme QRCodeGen (C++). Elles ne renvoient que des ids et le code d'accès
 * à mettre dans le lien du QR : les données médicales ne sortent pas.
 */
@RController
@RApiKey
public class QrCodeController {

    @RRestApi
    @RUrlMapping(value = "/api/qrcode/patients", method = "GET")
    public RApiResponse list(ApplicationContext ctx) {
        return RApiResponse.ok("ids", ctx.getBean(PatientService.class).findAll().stream().map(Patient::getId).toList());
    }

    @RRestApi
    @RUrlMapping(value = "/api/qrcode/patient", method = "GET")
    public RApiResponse detail(Integer id, ApplicationContext ctx) {
        if (id == null) {
            return RApiResponse.error("Paramètre id manquant.");
        }
        return ctx.getBean(PatientService.class).findCodeAcces(id)
                .map(code -> RApiResponse.ok("id", id).with("code", code.toString()))
                .orElseGet(() -> RApiResponse.error(404, "Patient introuvable."));
    }
}
