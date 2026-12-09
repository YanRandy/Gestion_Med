#include "QrImage.hpp"

#include <cstdio>  // avant jpeglib.h, qui utilise FILE

#include <jpeglib.h>
#include <qrencode.h>

#include <memory>
#include <stdexcept>
#include <vector>

namespace fs = std::filesystem;

static const int ECHELLE = 10;  // pixels par carré du QR
static const int MARGE = 4;     // carrés blancs autour : la norme en demande 4

void ecrireQr(const std::string& texte, const fs::path& fichier) {
    // niveau M : le QR reste lisible même abîmé à 15 %
    std::unique_ptr<QRcode, decltype(&QRcode_free)> qr(
        QRcode_encodeString(texte.c_str(), 0, QR_ECLEVEL_M, QR_MODE_8, 1), QRcode_free);
    if (!qr) throw std::runtime_error("QR impossible pour : " + texte);

    // 1. les carrés -> une image en niveaux de gris, blanche au départ
    const int cote = (qr->width + 2 * MARGE) * ECHELLE;
    std::vector<JSAMPLE> pixels(static_cast<size_t>(cote) * cote, 255);
    for (int y = 0; y < cote; y++) {
        for (int x = 0; x < cote; x++) {
            const int cx = x / ECHELLE - MARGE;
            const int cy = y / ECHELLE - MARGE;
            const bool dedans = cx >= 0 && cy >= 0 && cx < qr->width && cy < qr->width;
            if (dedans && (qr->data[cy * qr->width + cx] & 1)) pixels[static_cast<size_t>(y) * cote + x] = 0;  // bit 0 = noir
        }
    }

    // 2. l'image -> un fichier temporaire, renommé à la fin : jamais de .jpg à moitié écrit
    fs::create_directories(fichier.parent_path());
    fs::path temporaire = fichier;
    temporaire += ".tmp";
    FILE* sortie = std::fopen(temporaire.c_str(), "wb");
    if (!sortie) throw std::runtime_error("Écriture impossible : " + temporaire.string());

    jpeg_compress_struct jpeg;
    jpeg_error_mgr erreurs;
    jpeg.err = jpeg_std_error(&erreurs);
    jpeg_create_compress(&jpeg);
    jpeg_stdio_dest(&jpeg, sortie);
    jpeg.image_width = cote;
    jpeg.image_height = cote;
    jpeg.input_components = 1;
    jpeg.in_color_space = JCS_GRAYSCALE;
    jpeg_set_defaults(&jpeg);
    jpeg_set_quality(&jpeg, 95, TRUE);
    jpeg_start_compress(&jpeg, TRUE);
    while (jpeg.next_scanline < jpeg.image_height) {
        JSAMPROW ligne = &pixels[static_cast<size_t>(jpeg.next_scanline) * cote];
        jpeg_write_scanlines(&jpeg, &ligne, 1);
    }
    jpeg_finish_compress(&jpeg);
    jpeg_destroy_compress(&jpeg);

    if (std::fclose(sortie) != 0) throw std::runtime_error("Écriture incomplète : " + temporaire.string());
    fs::rename(temporaire, fichier);
}
