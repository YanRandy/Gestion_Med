#include "Config.hpp"

#include <fstream>
#include <map>
#include <stdexcept>

static std::string propre(const std::string &s)
{
    const char *blancs = " \t\r\n ";
    const auto debut = s.find_first_not_of(blancs);
    if (debut == std::string::npos)
        return "";
    return s.substr(debut, s.find_last_not_of(blancs) - debut + 1);
}

Config lireConfig(const std::string &chemin)
{
    std::ifstream in(chemin);
    if (!in)
        throw std::runtime_error("Conf introuvable: " + chemin + " regarde dans config.ini.example");
    std::map<std::string, std::string> valeurs;
    std::string ligne;
    // tant qu'il y a une lecture prends le premier et ajoute dans valeur le string nettoyer
    while (std::getline(in, ligne))
    {
        ligne = propre(ligne);
        if (ligne.empty() || ligne[0] == '#')
            continue;
        const auto egal = ligne.find('=');
        if (egal == std::string::npos)
            continue;
        valeurs[propre(ligne.substr(0, egal))] = propre(ligne.substr(egal + 1));
    }
    auto lire = [&](const std::string &cle)
    {
        const auto it = valeurs.find(cle);
        if (it == valeurs.end() || it->second.empty())
            throw std::runtime_error("Il manque " + cle + " dans " + chemin);
        return it->second;
    };
    
    auto lireOu = [&](const std::string &cle, const std::string &defaut)
    {
        const auto it = valeurs.find(cle);
        return (it == valeurs.end() || it->second.empty()) ? defaut : it->second;
    };
    Config c;
    c.apiUrl = lire("api_url");
    c.apiKey = lire("api_key");
    c.dossier = lire("dossier");
    c.lien = lire("lien");
    c.rabbitHost = lireOu("rabbit_host", "localhost");
    c.rabbitPort = std::stoi(lireOu("rabbit_port", "5672"));
    c.rabbitVhost = lireOu("rabbit_vhost", "hopital");
    c.rabbitUser = lireOu("rabbit_user", "hopital");
    c.rabbitPassword = lireOu("rabbit_password", "");
    c.rabbitQueue = lireOu("rabbit_queue", "qrcode.patients");
    return c;
}
