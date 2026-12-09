package com.hopital.entity;

import java.time.LocalDateTime;

public class Consultation {

    private Integer id;
    private Integer idPatient;
    private Integer idMedecin;
    private Integer idEtablissement;
    private LocalDateTime dateHeureConsultation;
    private LocalDateTime createdAt;

    public Consultation() {
    }

    @SuppressWarnings("OverridableMethodCallInConstructor")
    public Consultation(Integer id, Integer idPatient, Integer idMedecin, Integer idEtablissement, String dateHeureConsultation) {
        this.id = id;
        this.idPatient = idPatient;
        this.idMedecin = idMedecin;
        this.idEtablissement = idEtablissement;
        setDateHeureConsultation(dateHeureConsultation);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(Integer idPatient) {
        this.idPatient = idPatient;
    }

    public Integer getIdMedecin() {
        return idMedecin;
    }

    public void setIdMedecin(Integer idMedecin) {
        this.idMedecin = idMedecin;
    }

    public Integer getIdEtablissement() {
        return idEtablissement;
    }

    public void setIdEtablissement(Integer idEtablissement) {
        this.idEtablissement = idEtablissement;
    }

    public String getDateHeureConsultation() {
        return dateHeureConsultation == null ? null : dateHeureConsultation.toString();
    }

    public void setDateHeureConsultation(String dateHeureConsultation) {
        this.dateHeureConsultation = parseDateTime(dateHeureConsultation);
    }

    public String getCreatedAt() {
        return createdAt == null ? null : createdAt.toString();
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = parseDateTime(createdAt);
    }

    private static LocalDateTime parseDateTime(String value) {
        return (value == null || value.isBlank()) ? null : LocalDateTime.parse(value.trim().replace(' ', 'T'));
    }
}
