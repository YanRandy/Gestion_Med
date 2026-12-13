/* Page /patients/detail?id=... : fiche complète d'un patient (médecin). */
(function () {
    var record = document.getElementById("record");
    if (!record) return; // page affichée avec une erreur (id absent ou inconnu)

    var error = document.getElementById("error");

    // Seuils adulte (au repos). En dehors : ↑ trop haut (rouge) ou ↓ trop bas (bleu).
    // La tension est la systolique (12/8 → 120). Mêmes seuils que fiche-patient/src/seuils.js.
    var SEUILS = {
        pouls: [60, 100],        // bpm
        temperature: [36, 37.9], // °C
        tension: [90, 139]       // mmHg
    };

    var MESURES = [
        { champ: "pouls", label: "Pouls", unite: "bpm" },
        { champ: "temperature", label: "Température", unite: "°C" },
        { champ: "tension", label: "Tension", unite: "mmHg" },
        { champ: "poids", label: "Poids", unite: "kg" },
        { champ: "taille", label: "Taille", unite: "m" }
    ];

    function absente(v) { return v === null || v === undefined; }

    // "haut", "bas", ou null (normal, pas de seuil, pas de valeur)
    function alerte(champ, v) {
        var seuil = SEUILS[champ];
        if (!seuil || absente(v)) return null;
        if (Number(v) > seuil[1]) return "haut";
        if (Number(v) < seuil[0]) return "bas";
        return null;
    }

    function nombre(n) { return Number(n).toLocaleString("fr-FR"); } // 36.8 → « 36,8 »

    // "2026-11-18 14:30" → « 18 novembre 2026 » et « 14:30 »
    function moment(texte) {
        var morceaux = String(texte || "").split(" ");
        var d = morceaux[0].split("-");
        var jour = d.length === 3
            ? new Date(d[0], d[1] - 1, d[2]).toLocaleDateString("fr-FR", { day: "numeric", month: "long", year: "numeric" })
            : morceaux[0];
        return { jour: jour, heure: morceaux[1] || "" };
    }

    // Une tuile : nom, valeur en gros, et l'alerte avec la plage normale
    function tuile(c, m) {
        var v = c[m.champ];
        var etat = alerte(m.champ, v);
        var html = '<div class="mesure' + (etat ? " " + etat : "") + '">'
            + '<p class="mesure-label">' + m.label + "</p>"
            + '<p class="mesure-valeur">' + (absente(v) ? "—" : App.escape(nombre(v)) + '<span class="mesure-unite">' + m.unite + "</span>") + "</p>";
        if (etat) {
            var s = SEUILS[m.champ];
            html += '<p class="mesure-alerte">' + (etat === "haut" ? "↑ Trop haut" : "↓ Trop bas") + "</p>"
                + '<p class="mesure-normal">normal : ' + nombre(s[0]) + " à " + nombre(s[1]) + "</p>";
        }
        return html + "</div>";
    }

    // Une carte : date + badge d'alertes, médecin et lieu, tuiles, ordonnance
    function carte(c) {
        var quand = moment(c.date_heure_consultation);
        var nbAlertes = MESURES.filter(function (m) { return alerte(m.champ, c[m.champ]); }).length;
        var sansMesure = MESURES.every(function (m) { return absente(c[m.champ]); });
        var lignes = c.lignes || [];
        return '<article class="consultation">'
            + '<header class="consultation-head">'
            + '<div><h3>' + App.escape(quand.jour) + '</h3><p class="muted">à ' + App.escape(quand.heure) + "</p></div>"
            + (nbAlertes ? '<span class="badge badge-alerte">' + nbAlertes + (nbAlertes > 1 ? " alertes" : " alerte") + "</span>" : "")
            + "</header>"
            + '<dl class="consultation-infos">'
            + "<div><dt>Médecin</dt><dd>Dr " + App.escape(c.medecin) + "</dd></div>"
            + "<div><dt>Lieu</dt><dd>" + App.escape(c.etablissement) + "</dd></div>"
            + "</dl>"
            + (sansMesure
                ? '<p class="muted">Paramètres non pris.</p>'
                : '<div class="mesures">' + MESURES.map(function (m) { return tuile(c, m); }).join("") + "</div>")
            + "<h4>Ordonnance</h4>"
            + (lignes.length
                ? '<ul class="ordonnance">' + lignes.map(function (l) {
                    return "<li><strong>" + App.escape(l.medicament) + '</strong> <span class="muted">× ' + App.escape(l.quantite) + "</span>"
                        + '<span class="posologie">' + App.escape(l.posologie) + "</span></li>";
                }).join("") + "</ul>"
                : '<p class="muted">Aucun médicament prescrit.</p>')
            + "</article>";
    }

    // --- Consultations du patient : une carte par consultation, la plus récente en haut ---
    App.api("/api/consultations?idPatient=" + encodeURIComponent(record.getAttribute("data-id"))).then(function (data) {
        var zone = document.getElementById("consultations");
        var nb = document.getElementById("nb-consultations");
        var liste = data.consultations || [];
        if (!data.success) { zone.innerHTML = '<p class="muted">' + App.escape(data.message || "Erreur de chargement.") + "</p>"; return; }
        nb.textContent = liste.length;
        nb.hidden = false;
        zone.innerHTML = liste.length ? liste.map(carte).join("") : '<p class="muted">Aucune consultation.</p>';
    });

    Promise.all([
        App.api("/api/patients/detail?id=" + encodeURIComponent(record.getAttribute("data-id"))),
        App.loadReferences()
    ]).then(function (results) {
        var data = results[0];
        if (!data.success) {
            record.hidden = true;
            error.textContent = data.message || "La fiche n'a pas pu être chargée.";
            error.classList.add("visible");
            return;
        }
        var name = [data.patient.nom, data.patient.prenoms].filter(Boolean).join(" ");
        document.getElementById("title").textContent = name;
        document.title = name + " · Gestion Med";
        record.innerHTML = App.renderRecord(data.patient, results[1]);
        prepareQrCode(data.patient.id, name);
    });
        // --- QR code : bouton à côté de « Retour à la liste », image dans une fenêtre ---

    var qrButton = document.getElementById("open-qrcode");
    var qrDialog = document.getElementById("qrcode-dialog");
    var qrBody = document.getElementById("qrcode-body");

    // Appelée une fois la fiche chargée : le bouton n'apparaît que si le patient existe
    function prepareQrCode(id, name) {
        document.getElementById("qrcode-title").textContent = "QR code de " + name;
        qrButton.hidden = false;
        qrButton.addEventListener("click", function () {
            showQrCode(id, name);
            qrDialog.showModal();
        });
    }

    // L'image, ou un message si elle ne se charge pas (404 : QRCodeGen ne l'a pas encore créée)
    function showQrCode(id, name) {
        var image = document.createElement("img");
        image.alt = "QR code de " + name;
        image.width = 185;
        image.height = 185;
        image.onerror = function () {
            var message = document.createElement("p");
            message.className = "muted";
            message.textContent = "QR code pas encore généré.";
            image.replaceWith(message);
        };
        image.src = document.body.getAttribute("data-context") + "/patients/qrcode?id=" + encodeURIComponent(id);
        qrBody.replaceChildren(image); // vide la fenêtre : rien ne s'empile d'une ouverture à l'autre
    }

    // --- Fermeture : bouton × / « Fermer », clic sur le fond sombre (Échap est natif) ---

    qrDialog.querySelectorAll("[data-close]").forEach(function (button) {
        button.addEventListener("click", function () {
            qrDialog.close();
        });
    });

    qrDialog.addEventListener("click", function (event) {
        if (event.target === qrDialog) qrDialog.close();
    });
})();
