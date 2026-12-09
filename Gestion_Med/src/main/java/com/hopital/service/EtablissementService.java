package com.hopital.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hopital.entity.Etablissement;
import com.hopital.repository.EtablissementRepository;

@Service
public class EtablissementService {
    private final EtablissementRepository etablissementRepository;

    public EtablissementService(EtablissementRepository etablissementRepository) {
        this.etablissementRepository = etablissementRepository;
    }

    public List<Etablissement> findAll() {
        return etablissementRepository.findAll();
    }
}
