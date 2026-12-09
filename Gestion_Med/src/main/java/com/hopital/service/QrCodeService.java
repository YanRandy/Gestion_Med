package com.hopital.service;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Les images QR écrites par QRCodeGen (C++) :
 * [dossierPatients]/[id]/qrcode/[id]-qrcode.jpg
 * dossierPatients est un context-param du web.xml.
 */
@Service
public class QrCodeService {

    private final Path dossierPatients;

    public QrCodeService(@Value("${dossierPatients}") String dossierPatients) {
        this.dossierPatients = Path.of(dossierPatients);
    }

    /**
     * L'endroit de l'image. Elle n'existe pas forcément : QRCodeGen ne l'a
     * peut-être pas encore créée.
     */
    public Path image(int idPatient) {
        return dossierPatients.resolve(String.valueOf(idPatient)).resolve("qrcode").resolve(idPatient + "-qrcode.jpg");
    }

    /**
     * Supprime l'image, puis les dossiers qrcode/ et [id]/ s'ils sont vides.
     * Image absente : pas une erreur. Échec : écrit dans les logs, car le patient
     * est déjà supprimé en base.
     */
    public void supprimer(int idPatient) {
        Path image = image(idPatient);
        Path qrcode = image.getParent();
        Path dossier = qrcode.getParent();

        try {
            Files.deleteIfExists(image);
            Files.deleteIfExists(qrcode);
            Files.deleteIfExists(dossier);
        } catch (DirectoryNotEmptyException e) {
            // il reste d'autres fichiers du patient : on n'y touche pas
        } catch (IOException e) {
            System.err.println("[QRCODE] Suppression impossible pour le patient " + idPatient + " : " + e);
        }
    }
}
