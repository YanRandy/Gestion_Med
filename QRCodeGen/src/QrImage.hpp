#pragma once
#include <filesystem>
#include <string>

// Écrit le QR code de texte dans un .jpg (dossiers créés si besoin)
void ecrireQr(const std::string& texte, const std::filesystem::path& fichier);
