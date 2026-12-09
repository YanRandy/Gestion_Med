#pragma once
#include <string>

struct Config
{
    std::string apiUrl;
    std::string apiKey;
    std::string dossier;
    std::string lien;
};

Config lireConfig(const std::string& chemin);