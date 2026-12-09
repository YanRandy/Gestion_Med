<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>Nouvelle consultation · Gestion Med</title>
    <%@ include file="fragments/head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/pages/consultation.css"/>
</head>
<% pageContext.setAttribute("activeNav", "patients"); %>
<body class="app" data-context="${pageContext.request.contextPath}">
<%@ include file="fragments/header.jspf" %>

<main class="app-page">
    <div class="container">
        <div class="page-head">
            <h1>Nouvelle consultation</h1>
            <div class="page-actions">
                <a class="btn btn-secondary" id="retour" href="${pageContext.request.contextPath}/patients">Retour</a>
            </div>
        </div>

        <p id="erreur" class="alert alert-error" role="alert"></p>

        <form id="consultation" novalidate>
            <fieldset class="fieldset">
                <legend>1. Qui et où</legend>
                <div class="form-grid">
                    <div class="field">
                        <label for="patient">Patient</label>
                        <select class="input" id="patient" name="idPatient" required></select>
                    </div>
                    <div class="field">
                        <label for="etablissement">Établissement</label>
                        <select class="input" id="etablissement" name="idEtablissement" required></select>
                    </div>
                </div>
            </fieldset>

            <%-- Les noms "param.xxx" suivent le paramètre "Parametre param" de ConsultationController.create --%>
            <fieldset class="fieldset">
                <legend>2. Paramètres <span class="optional">(facultatifs)</span></legend>
                <div class="form-grid">
                    <div class="field">
                        <label for="pouls">Pouls (/min)</label>
                        <input class="input" id="pouls" name="param.pouls" type="number" min="20" max="250">
                    </div>
                    <div class="field">
                        <label for="temperature">Température (°C)</label>
                        <input class="input" id="temperature" name="param.temperature" type="number" step="0.1" min="30" max="45">
                    </div>
                    <div class="field">
                        <label for="tension">Tension (mmHg) <span class="optional">12/8 → 120</span></label>
                        <input class="input" id="tension" name="param.tension" type="number" min="40" max="250">
                    </div>
                    <div class="field">
                        <label for="poids">Poids (kg)</label>
                        <input class="input" id="poids" name="param.poids" type="number" step="0.01" min="1" max="500">
                    </div>
                    <div class="field">
                        <label for="taille">Taille (m)</label>
                        <input class="input" id="taille" name="param.taille" type="number" step="0.01" min="0.5" max="3">
                    </div>
                </div>
            </fieldset>

            <fieldset class="fieldset">
                <legend>3. Ordonnance</legend>
                <div id="lignes"></div>
                <button type="button" class="btn btn-secondary" id="ajouter">+ Ajouter une ligne</button>
            </fieldset>

            <button type="submit" class="btn btn-primary" id="enregistrer">Enregistrer</button>
        </form>
    </div>
</main>

<%-- Une ligne d'ordonnance. Les mêmes "name" sur chaque ligne : la route reçoit des tableaux. --%>
<template id="modele-ligne">
    <div class="ligne">
        <select class="input" name="idMedicament" aria-label="Médicament" required></select>
        <input class="input" name="qte" type="number" min="1" placeholder="Quantité" aria-label="Quantité" required>
        <input class="input" name="posologie" placeholder="1 comprimé matin et soir" aria-label="Posologie" required>
        <button type="button" class="btn btn-secondary retirer" aria-label="Retirer la ligne">✕</button>
    </div>
</template>

<%@ include file="fragments/footer.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/consultation.js"></script>
</body>
</html>
