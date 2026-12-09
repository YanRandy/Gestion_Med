/* Page /patients/detail?id=... : fiche complète d'un patient (médecin). */
(function () {
    var record = document.getElementById("record");
    if (!record) return; // page affichée avec une erreur (id absent ou inconnu)

    var error = document.getElementById("error");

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
