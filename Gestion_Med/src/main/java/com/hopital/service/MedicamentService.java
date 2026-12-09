package com.hopital.service;

import java.util.List;

import com.hopital.entity.Medicament;
import com.hopital.repository.MedicamentRepository;

public class MedicamentService {
    private final MedicamentRepository medicamentRepository;

    public MedicamentService(MedicamentRepository medicamentRepository) {
        this.medicamentRepository = medicamentRepository;
    }

    public List<Medicament> findAll() {
        return medicamentRepository.findAll();
    }
}
