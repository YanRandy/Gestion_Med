package com.hopital.entity;

import java.time.LocalDateTime;

public class Ordonnance {

    private Integer id;
    private Integer idConsultation;
    private LocalDateTime createdAt;

    public Ordonnance() {
    }

    public Ordonnance(Integer id, Integer idConsultation) {
        this.id = id;
        this.idConsultation = idConsultation;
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
