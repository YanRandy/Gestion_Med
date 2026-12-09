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

    public Path image(int idPatient) {
        return dossierPatients.resolve(String.valueOf(idPatient)).resolve("qrcode").resolve(idPatient + "-qrcode.jpg");
    }

    public void supprimer(int idPatient) {
        Path image = image(idPatient);
        Path qrcode = image.getParent();
        Path dossier = qrcode.getParent();

        try {
            Files.deleteIfExists(image);
            Files.deleteIfExists(qrcode);
            Files.deleteIfExists(dossier);
        } catch (DirectoryNotEmptyException e) {
            //
        } catch (IOException e) {
            System.err.println("[QRCODE] Suppression impossible pour le patient " + idPatient + " : " + e);
        }
    }
}
