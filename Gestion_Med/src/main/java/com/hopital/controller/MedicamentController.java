package com.hopital.controller;

import org.springframework.context.ApplicationContext;

import com.hopital.service.MedicamentService;

import randy.framework.annotation.RAuthenticated;
import randy.framework.annotation.RController;
import randy.framework.annotation.RRestApi;
import randy.framework.annotation.RUrlMapping;
import randy.framework.model.RApiResponse;

@RController
@RAuthenticated(roles = { "MEDECIN" })
public class MedicamentController {
    @RRestApi
    @RUrlMapping(value = "/api/medicaments", method = "GET")
    public RApiResponse list(ApplicationContext ctx) {
        return RApiResponse.ok("medicaments", ctx.getBean(MedicamentService.class).findAll());
    }
}
