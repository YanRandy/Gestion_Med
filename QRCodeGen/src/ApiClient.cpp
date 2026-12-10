#include "ApiClient.hpp"

#include <curl/curl.h>

#include <memory>
#include <nlohmann/json.hpp>
#include <stdexcept>

// libcurl appelle cette fonction à chaque morceau reçu : on l'ajoute au corps
static size_t ajouter(char* donnees, size_t taille, size_t nombre, void* corps) {
    static_cast<std::string*>(corps)->append(donnees, taille * nombre);
    return taille * nombre;
}

ApiClient::Reponse ApiClient::get(const std::string& chemin) const {
    // unique_ptr + fonction de nettoyage : libéré même si une exception part
    std::unique_ptr<CURL, decltype(&curl_easy_cleanup)> curl(curl_easy_init(), curl_easy_cleanup);
    if (!curl) throw std::runtime_error("libcurl n'a pas démarré");
    std::unique_ptr<curl_slist, decltype(&curl_slist_free_all)> entetes(
        curl_slist_append(nullptr, ("X-Api-Key: " + config.apiKey).c_str()), curl_slist_free_all);

    const std::string url = config.apiUrl + chemin;
    Reponse reponse{0, ""};
    curl_easy_setopt(curl.get(), CURLOPT_URL, url.c_str());
    curl_easy_setopt(curl.get(), CURLOPT_HTTPHEADER, entetes.get());
    curl_easy_setopt(curl.get(), CURLOPT_WRITEFUNCTION, ajouter);
    curl_easy_setopt(curl.get(), CURLOPT_WRITEDATA, &reponse.corps);
    curl_easy_setopt(curl.get(), CURLOPT_TIMEOUT, 15L);

    const CURLcode code = curl_easy_perform(curl.get());
    if (code != CURLE_OK) throw std::runtime_error("Appel de " + url + " : " + curl_easy_strerror(code));
    curl_easy_getinfo(curl.get(), CURLINFO_RESPONSE_CODE, &reponse.statut);

    if (reponse.statut == 401) throw std::runtime_error("Clé d'API refusée (401) : comparer config.ini et api.properties");
    return reponse;
}

std::vector<int> ApiClient::idsPatients() const {
    const Reponse r = get("/api/qrcode/patients");
    if (r.statut != 200) throw std::runtime_error("Liste des patients : statut " + std::to_string(r.statut));
    return nlohmann::json::parse(r.corps).at("ids").get<std::vector<int>>();
}

bool ApiClient::existe(int id) const {
    return codeAcces(id).has_value();
}

std::optional<std::string> ApiClient::codeAcces(int id) const {
    const Reponse r = get("/api/qrcode/patient?id=" + std::to_string(id));
    if (r.statut == 404) return std::nullopt;
    if (r.statut != 200) throw std::runtime_error("Patient " + std::to_string(id) + " : statut " + std::to_string(r.statut));
    return nlohmann::json::parse(r.corps).at("code").get<std::string>();
}
