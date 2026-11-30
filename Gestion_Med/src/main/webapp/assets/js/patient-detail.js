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
    });
})();
