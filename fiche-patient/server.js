// Fiche patient lue au téléphone : le QR code ouvre /patient?code=...
// - GET /patient        : la page Vue (dist/, construite par « vite build »)
// - GET /api/fiche?code= : appelle Gestion_Med avec la clé d'API, et ne renvoie que ce que la page affiche
// La clé reste ici, sur le serveur : elle n'est jamais envoyée au téléphone.
//
// Lancer : npm install, copier .env.example en .env (mettre la clé), puis npm start.

import express from "express";
import { existsSync } from "node:fs";
import { fileURLToPath } from "node:url";

const API_URL = (process.env.API_URL ?? "http://localhost:8080/hopital").replace(/\/+$/, "");
const API_KEY = process.env.API_KEY;
const PORT = Number(process.env.PORT ?? 3000);
const DIST = fileURLToPath(new URL("./dist/", import.meta.url));
const PAGE = DIST + "index.html";

if (!API_KEY) {
    console.error("API_KEY manquante : copier .env.example en .env et mettre la clé de api.properties.");
    process.exit(1);
}
if (!existsSync(PAGE)) {
    console.error("Page Vue absente : lancer npm run build (npm start le fait tout seul).");
    process.exit(1);
}

// Le code d'accès du patient est un UUID (colonne patient.code_acces)
const FORMAT_CODE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const INTROUVABLE = "Lien invalide ou patient introuvable.";
const INDISPONIBLE = "Service indisponible, réessayez plus tard.";

const app = express();
app.disable("x-powered-by");

// Une fiche médicale : pas de cache, pas d'indexation, le lien (qui contient le code) ne part pas ailleurs,
// et la page ne charge rien d'un autre site.
app.use((req, res, next) => {
    res.set({
        "Cache-Control": "no-store",
        "Referrer-Policy": "no-referrer",
        "X-Content-Type-Options": "nosniff",
        "X-Robots-Tag": "noindex, nofollow",
        "Content-Security-Policy": "default-src 'self'; font-src 'self' data:; img-src 'self' data:; base-uri 'none'; frame-ancestors 'none'"
    });
    next();
});

app.get("/api/fiche", async (req, res) => {
    const code = String(req.query.code ?? "").trim();
    // Même message pour un code mal formé et un code inconnu : on ne dit pas ce qui existe
    if (!FORMAT_CODE.test(code)) return res.status(404).json({ message: INTROUVABLE });

    let reponse;
    try {
        reponse = await fetch(`${API_URL}/api/fiche?code=${encodeURIComponent(code)}`, {
            headers: { "X-Api-Key": API_KEY, "Accept": "application/json" },
            signal: AbortSignal.timeout(8000)
        });
    } catch (e) {
        console.error("Gestion_Med ne répond pas :", e.message);
        return res.status(503).json({ message: INDISPONIBLE });
    }
    if (reponse.status === 404 || reponse.status === 422) return res.status(404).json({ message: INTROUVABLE });
    if (!reponse.ok) {
        console.error(`Gestion_Med a répondu ${reponse.status}` + (reponse.status === 401 ? " : clé d'API refusée (comparer .env et api.properties)" : ""));
        return res.status(502).json({ message: INDISPONIBLE });
    }

    // Gestion_Med renvoie toute la fiche (téléphone, CIN...) : on ne garde que ce qui s'affiche
    const { patient: p, consultations = [] } = await reponse.json();
    res.json({
        patient: {
            nom: p.nom,
            prenoms: p.prenoms,
            dateNaissance: p.dateNaissance,
            estDatePresumee: p.estDatePresumee,
            sexe: p.sexe
        },
        consultations: consultations.map((c) => ({
            id: c.id,
            date: c.date_heure_consultation,
            etablissement: c.etablissement,
            medecin: c.medecin,
            pouls: c.pouls,
            temperature: c.temperature,
            tension: c.tension,
            poids: c.poids,
            taille: c.taille,
            lignes: (c.lignes ?? []).map((l) => ({ medicament: l.medicament, quantite: l.quantite, posologie: l.posologie }))
        }))
    });
});

// Les fichiers construits par Vite (js, css, polices), puis la page elle-même
app.use(express.static(DIST, { index: false }));
app.get("/patient", (req, res) => res.sendFile(PAGE));
app.use((req, res) => res.status(404).sendFile(PAGE)); // la page affiche « Lien invalide »

// 0.0.0.0 : joignable depuis le téléphone, sur le même Wi-Fi (et par le tunnel)
app.listen(PORT, "0.0.0.0", () => console.log(`Fiche patient sur le port ${PORT} (API : ${API_URL})`));
