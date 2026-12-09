#pragma once
#include <string>

struct Config
{
    std::string apiUrl;
    std::string apiKey;
    std::string dossier;
    std::string lien;
// RabbitMQ (seulement pour --ecoute)
    std::string rabbitHost;
    int rabbitPort;
    std::string rabbitVhost;
    std::string rabbitUser;
    std::string rabbitPassword;
    std::string rabbitQueue;
};

Config lireConfig(const std::string& chemin);