package com.hopital.controller;

import org.springframework.context.ApplicationContext;

import com.hopital.service.EtablissementService;

import randy.framework.annotation.RAuthenticated;
import randy.framework.annotation.RController;
import randy.framework.annotation.RRestApi;
import randy.framework.annotation.RUrlMapping;
import randy.framework.model.RApiResponse;

@RController
@RAuthenticated(roles = { "MEDECIN" })
public class EtablissementController {
    @RRestApi
    @RUrlMapping(value = "/api/etablissements", method = "GET")
    public RApiResponse list(ApplicationContext ctx) {
        return RApiResponse.ok("etablissements", ctx.getBean(EtablissementService.class).findAll());
    }
}
