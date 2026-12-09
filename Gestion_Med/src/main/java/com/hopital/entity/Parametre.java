package com.hopital.entity;

public class Parametre {

    private Integer id;
    private Integer idConsultation;
    private Integer pouls;
    private Double temperature;
    private Integer tension;
    private Double poids;
    private Double taille;

    public Parametre() {
    }

    public Parametre(Integer id, Integer idConsultation, Integer pouls, Double temperature, Integer tension, Double poids, Double taille) {
        this.id = id;
        this.idConsultation = idConsultation;
        this.pouls = pouls;
        this.temperature = temperature;
        this.tension = tension;
        this.poids = poids;
        this.taille = taille;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdConsultation() {
        return idConsultation;
    }

    public void setIdConsultation(Integer idConsultation) {
        this.idConsultation = idConsultation;
    }

    public Integer getPouls() {
        return pouls;
    }

    public void setPouls(Integer pouls) {
        this.pouls = pouls;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getTension() {
        return tension;
    }

    public void setTension(Integer tension) {
        this.tension = tension;
    }

    public Double getPoids() {
        return poids;
    }

    public void setPoids(Double poids) {
        this.poids = poids;
    }

    public Double getTaille() {
        return taille;
    }

    public void setTaille(Double taille) {
        this.taille = taille;
    }
}
