#pragma once
#include <optional>
#include <string>
#include <vector>

#include "Config.hpp"

class ApiClient
{
public:
    explicit ApiClient(const Config &config) : config(config) {}
    std::vector<int> idsPatients() const; // all patients
    bool existe(int id) const;            // details
    std::optional<std::string> codeAcces(int id) const; // code du lien QR, vide si patient inconnu
private:
    struct Reponse
    {
        long statut;
        std::string corps;
    };
    Reponse get(const std::string &chemin) const;

    const Config &config;
};