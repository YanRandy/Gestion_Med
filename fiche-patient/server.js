// Fiche patient lue au téléphone : le QR code ouvre http://IP_DU_PC:3000/patient?code=...
// Ce serveur appelle Gestion_Med (GET /api/fiche) avec la clé d'API, puis renvoie une page HTML.
// La clé reste ici, sur le serveur : elle n'est jamais envoyée au téléphone.
//
// Lancer : npm install, copier .env.example en .env (mettre la clé), puis npm start.

const express = require("express");

const API_URL = (process.env.API_URL ?? "http://localhost:8080/hopital").replace(/\/+$/, "");
const API_KEY = process.env.API_KEY;
const PORT = Number(process.env.PORT ?? 3000);

if (!API_KEY) {
    console.error("API_KEY manquante : copier .env.example en .env et mettre la clé de api.properties.");
    process.exit(1);
}

// Le code d'accès du patient est un UUID (colonne patient.code_acces)
const FORMAT_CODE = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;

const app = express();
app.disable("x-powered-by");

// Une fiche médicale : pas de cache, pas d'indexation, et le lien (qui contient le code) ne part pas ailleurs
app.use((req, res, next) => {
    res.set({
        "Cache-Control": "no-store",
        "Referrer-Policy": "no-referrer",
        "X-Content-Type-Options": "nosniff",
        "X-Robots-Tag": "noindex, nofollow",
        "Content-Security-Policy": "default-src 'none'; style-src 'unsafe-inline'"
    });
    next();
});

/** Tout texte venant de la base passe par ici : un nom contenant <script> reste du texte. */
function echapper(valeur) {
    return String(valeur ?? "").replace(/[&<>"']/g, (c) =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

/** "1990-05-14" ou [1990, 5, 14] (selon Jackson) → "14/05/1990". */
function date(valeur) {
    if (Array.isArray(valeur)) valeur = valeur.slice(0, 3).map((n) => String(n).padStart(2, "0")).join("-");
    const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(String(valeur ?? ""));
    return m ? `${m[3]}/${m[2]}/${m[1]}` : "—";
}

function valeur(v, unite) {
    return v === null || v === undefined ? "—" : `${echapper(v)}${unite ? " " + unite : ""}`;
}

function page(titre, corps, statut, res) {
    res.status(statut).type("html").send(`<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${echapper(titre)}</title>
<style>
    body { font-family: system-ui, sans-serif; margin: 0; background: #f4f6f8; color: #1d2430; }
    main { max-width: 40rem; margin: 0 auto; padding: 1rem; }
    h1 { font-size: 1.4rem; margin: 0.5rem 0 0.25rem; }
    h2 { font-size: 1.1rem; margin: 1.5rem 0 0.5rem; }
    .muted { color: #5b6573; margin: 0; }
    .carte { background: #fff; border-radius: 0.6rem; padding: 0.9rem 1rem; margin: 0.75rem 0; box-shadow: 0 1px 2px rgba(0,0,0,.08); }
    .carte h3 { font-size: 1rem; margin: 0 0 0.25rem; }
    .carte p { margin: 0.25rem 0; }
    dl { display: grid; grid-template-columns: auto 1fr; gap: 0.25rem 0.75rem; margin: 0.5rem 0; }
    dt { color: #5b6573; }
    dd { margin: 0; }
    ul { margin: 0.5rem 0 0; padding-left: 1.2rem; }
</style>
</head>
<body><main>${corps}</main></body>
</html>`);
}

function erreur(res, statut, message) {
    page("Fiche patient", `<div class="carte"><p>${echapper(message)}</p></div>`, statut, res);
}

function consultation(c) {
    const lignes = (c.lignes ?? []).map((l) =>
        `<li>${echapper(l.medicament)} × ${echapper(l.quantite)} : ${echapper(l.posologie)}</li>`).join("");
    return `<article class="carte">
        <h3>${echapper(c.date_heure_consultation)}</h3>
        <p class="muted">${echapper(c.etablissement)} · Dr ${echapper(c.medecin)}</p>
        <dl>
            <dt>Pouls</dt><dd>${valeur(c.pouls, "bpm")}</dd>
            <dt>Température</dt><dd>${valeur(c.temperature, "°C")}</dd>
            <dt>Tension</dt><dd>${valeur(c.tension, "mmHg")}</dd>
            <dt>Poids</dt><dd>${valeur(c.poids, "kg")}</dd>
            <dt>Taille</dt><dd>${valeur(c.taille, "m")}</dd>
        </dl>
        ${lignes ? `<ul>${lignes}</ul>` : `<p class="muted">Pas de médicament prescrit.</p>`}
    </article>`;
}

app.get("/patient", async (req, res) => {
    const code = String(req.query.code ?? "").trim();
    // Même message pour un code mal formé et un code inconnu : on ne dit pas ce qui existe
    if (!FORMAT_CODE.test(code)) return erreur(res, 404, "Lien invalide ou patient introuvable.");

    let reponse;
    try {
        reponse = await fetch(`${API_URL}/api/fiche?code=${encodeURIComponent(code)}`, {
            headers: { "X-Api-Key": API_KEY, "Accept": "application/json" },
            signal: AbortSignal.timeout(8000)
        });
    } catch (e) {
        console.error("Gestion_Med ne répond pas :", e.message);
        return erreur(res, 503, "Service indisponible, réessayez plus tard.");
    }
    if (reponse.status === 404 || reponse.status === 422) {
        return erreur(res, 404, "Lien invalide ou patient introuvable.");
    }
    if (!reponse.ok) {
        console.error(`Gestion_Med a répondu ${reponse.status}` + (reponse.status === 401 ? " : clé d'API refusée (comparer .env et api.properties)" : ""));
        return erreur(res, 502, "Service indisponible, réessayez plus tard.");
    }

    const fiche = await reponse.json(); // { success, patient, consultations }
    const p = fiche.patient;
    const nom = [p.nom, p.prenoms].filter(Boolean).join(" ");
    const consultations = fiche.consultations ?? [];

    page(nom, `
        <h1>${echapper(nom)}</h1>
        <p class="muted">Né(e) le ${date(p.dateNaissance)}${p.estDatePresumee ? " (présumée)" : ""} · ${p.sexe === "F" ? "Femme" : p.sexe === "M" ? "Homme" : "—"}</p>
        <h2>Consultations (${consultations.length})</h2>
        ${consultations.length ? consultations.map(consultation).join("") : `<div class="carte"><p class="muted">Aucune consultation.</p></div>`}
    `, 200, res);
});

app.use((req, res) => erreur(res, 404, "Page introuvable."));

// 0.0.0.0 : joignable depuis le téléphone, sur le même Wi-Fi
app.listen(PORT, "0.0.0.0", () => console.log(`Fiche patient sur le port ${PORT} (API : ${API_URL})`));
