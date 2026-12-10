#include <curl/curl.h>

#include <filesystem>
#include <iostream>
#include <stdexcept>
#include <string>
#include <vector>

#include "ApiClient.hpp"
#include "Config.hpp"
#include "QrImage.hpp"
#include "Ecouteur.hpp"

namespace fs = std::filesystem;

static int entier(const std::string &s)
{
    size_t lu = 0;
    int n = 0;
    try
    {
        n = std::stoi(s, &lu);
    }
    catch (const std::exception &)
    {
        lu = 0;
    }
    if (lu == 0 || lu != s.size() || n <= 0)
        throw std::runtime_error("--id attend un nombre entier positif");
    return n;
}
// vrai = generer code qr; faux = deja la
// Le lien porte le code d'accès du patient, pas son id : un id se devine, un code non.
static bool genererUn(const Config &config, const ApiClient &api, int id, bool forcer)
{
    const std::string n = std::to_string(id);
    const fs::path fichier = fs::path(config.dossier) / n / "qrcode" / (n + "-qrcode.jpg");
    if (!forcer && fs::exists(fichier))
        return false;
    const auto code = api.codeAcces(id);
    if (!code)
        throw std::runtime_error("patient introuvable");
    ecrireQr(config.lien + *code, fichier);
    return true;
}

int main(int argc, char **argv)
{
    curl_global_init(CURL_GLOBAL_DEFAULT);
    int resultat = 0;
    try
    {
        std::string chemin = "config.ini";
        int seul = 0; // 0 = tous les patients
        bool forcer = false;
        bool ecoute = false;
        for (int i = 1; i < argc; i++)
        {
            const std::string arg = argv[i];
            if (arg == "--force")
                forcer = true;
            else if (arg == "--ecoute")
                ecoute = true;
            else if (arg == "--id" && i + 1 < argc)
                seul = entier(argv[++i]);
            else if (arg == "--config" && i + 1 < argc)
                chemin = argv[++i];
            else
                throw std::runtime_error("Usage : QRCodeGen [--id N] [--force] [--ecoute] [--config fichier]");
        }

        const Config config = lireConfig(chemin);
        const ApiClient api(config);

        std::vector<int> ids;
        if (seul == 0)
            ids = api.idsPatients();
        else if (api.existe(seul))
            ids = {seul};
        else
            throw std::runtime_error("Patient " + std::to_string(seul) + " introuvable");

        int crees = 0, dejaLa = 0;
        for (const int id : ids)
        {
            try
            {
                if (genererUn(config, api, id, forcer))
                    crees++;
                else
                    dejaLa++;
            }
            catch (const std::exception &e)
            { // un patient en échec ne bloque pas les autres
                std::cerr << "Patient " << id << " : " << e.what() << "\n";
                resultat = 1;
            }
        }
        std::cout << crees << " QR créé(s), " << dejaLa << " déjà là, " << ids.size() << " patient(s)\n";
        if (ecoute)
        {
            ecouter(config, [&](int id)
                    {
                if (genererUn(config, api, id, false)) { 
                    std::cout << "QR créé pour le patient " << id << std::endl;
                }
                else std::cout << "QR déjà là pour le patient " << id << std::endl; });
        }
    }
    catch (const std::exception &e)
    {
        std::cerr << "Erreur : " << e.what() << "\n";
        resultat = 1;
    }
    curl_global_cleanup();
    return resultat;
}
