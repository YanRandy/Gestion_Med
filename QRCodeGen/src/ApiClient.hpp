#pragma once
#include <string>
#include <vector>

#include "Config.hpp"

class ApiClient
{
public:
    explicit ApiClient(const Config &config) : config(config) {}
    std::vector<int> idsPatients() const; // all patients
    bool existe(int id) const;            // details
private:
    struct Reponse
    {
        long statut;
        std::string corps;
    };
    Reponse get(const std::string &chemin) const;

    const Config &config;
};