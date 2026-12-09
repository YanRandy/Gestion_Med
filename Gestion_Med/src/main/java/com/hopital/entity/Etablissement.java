package com.hopital.entity;

import java.time.LocalDateTime;

public class Etablissement {

    private Integer id;
    private String nom;
    private String adresse;
    private String telephone;
    private LocalDateTime createdAt;

    public Etablissement() {
    }

    public Etablissement(Integer id, String nom, String adresse, String telephone) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getCreatedAt() {
        return createdAt == null ? null : createdAt.toString();
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = parseDateTime(createdAt);
    }

    /** Accepte « 2026-12-09 14:30:00 » (base) et « 2026-12-09T14:30 » (ISO, LocalDateTime.toString()). */
    private static LocalDateTime parseDateTime(String value) {
        return (value == null || value.isBlank()) ? null : LocalDateTime.parse(value.trim().replace(' ', 'T'));
    }
}
