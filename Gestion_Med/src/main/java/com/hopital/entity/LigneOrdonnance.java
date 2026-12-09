package com.hopital.entity;

public class LigneOrdonnance {

    private Integer id;
    private Integer idOrdonnance;
    private Integer idMedicament;
    private Integer quantite;
    private String posologie;

    public LigneOrdonnance() {
    }

    public LigneOrdonnance(Integer id, Integer idOrdonnance, Integer idMedicament, Integer quantite, String posologie) {
        this.id = id;
        this.idOrdonnance = idOrdonnance;
        this.idMedicament = idMedicament;
        this.quantite = quantite;
        this.posologie = posologie;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdOrdonnance() {
        return idOrdonnance;
    }

    public void setIdOrdonnance(Integer idOrdonnance) {
        this.idOrdonnance = idOrdonnance;
    }

    public Integer getIdMedicament() {
        return idMedicament;
    }

    public void setIdMedicament(Integer idMedicament) {
        this.idMedicament = idMedicament;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }
}
