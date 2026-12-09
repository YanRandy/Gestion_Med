/* Page "Nouvelle consultation" : remplit les listes, gère les lignes d'ordonnance, envoie le formulaire. */
(function () {
    var contexte = document.body.getAttribute("data-context") || "";
    var form = document.getElementById("consultation");
    var lignes = document.getElementById("lignes");
    var modele = document.getElementById("modele-ligne");
    var erreur = document.getElementById("erreur");
    var bouton = document.getElementById("enregistrer");
    var medicaments = [];

    // Le patient peut venir de l'URL : /consultations/nouvelle?idPatient=12
    var idPatient = new URLSearchParams(location.search).get("idPatient");
    if (idPatient) {
        document.getElementById("retour").href = contexte + "/patients/detail?id=" + encodeURIComponent(idPatient);
    }

    function afficherErreur(message) {
        erreur.textContent = message;
        erreur.classList.add("visible");          // .alert est caché tant qu'il n'a pas "visible" (global.css)
        erreur.scrollIntoView({ block: "center" });
    }

    function options(select, liste, texte, choisi) {
        select.innerHTML = '<option value="">— Choisir —</option>' + liste.map(function (x) {
            return '<option value="' + x.id + '"' + (String(x.id) === String(choisi) ? " selected" : "") + ">"
                + App.escape(texte(x)) + "</option>";
        }).join("");
    }

    function ajouterLigne() {
        var ligne = modele.content.firstElementChild.cloneNode(true);
        options(ligne.querySelector("select"), medicaments, function (m) { return m.libelle; });
        ligne.querySelector(".retirer").addEventListener("click", function () { ligne.remove(); });
        lignes.appendChild(ligne);
    }

    Promise.all([App.api("/api/patients"), App.api("/api/etablissements"), App.api("/api/medicaments")])
        .then(function (r) {
            var echec = r.filter(function (x) { return !x.success; })[0];
            if (echec) {
                afficherErreur(echec.message || "Impossible de charger les listes.");
                return;
            }
            options(document.getElementById("patient"), r[0].patients || [],
                function (p) { return p.nom + " " + (p.prenoms || ""); }, idPatient);
            options(document.getElementById("etablissement"), r[1].etablissements || [], function (e) { return e.nom; });
            medicaments = r[2].medicaments || [];
            ajouterLigne();
        });

    document.getElementById("ajouter").addEventListener("click", ajouterLigne);

    form.addEventListener("submit", function (e) {
        e.preventDefault();
        erreur.classList.remove("visible");
        if (!form.reportValidity()) return;

        // App.api prend un objet : il ne peut pas répéter un nom (idMedicament=1&idMedicament=4).
        // URLSearchParams le peut, dans l'ordre des lignes.
        var corps = new URLSearchParams();
        new FormData(form).forEach(function (valeur, cle) {
            if (String(valeur).trim() !== "") corps.append(cle, String(valeur).trim());
        });

        bouton.disabled = true;
        fetch(contexte + "/api/consultations", {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: corps.toString()
        }).then(function (reponse) {
            if (reponse.status === 401) location.href = contexte + "/login";
            return reponse.json().catch(function () {
                return { success: false, message: "Erreur du serveur (" + reponse.status + ")." };
            });
        }).then(function (data) {
            if (!data.success) {
                bouton.disabled = false;
                afficherErreur(data.message || "La consultation n'a pas pu être enregistrée.");
                return;
            }
            location.href = contexte + "/patients/detail?id=" + encodeURIComponent(form.idPatient.value);
        }, function () {
            bouton.disabled = false;
            afficherErreur("Le serveur ne répond pas. Vérifiez votre connexion puis réessayez.");
        });
    });
})();
