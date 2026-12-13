<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>Fiche patient · Gestion Med</title>
    <%@ include file="fragments/head.jspf" %>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/pages/patient-detail.css"/>
</head>
<% pageContext.setAttribute("activeNav", "patients"); %>
<body class="app" data-context="${pageContext.request.contextPath}">
<%@ include file="fragments/header.jspf" %>

<main class="app-page">
    <div class="container">
        <div class="page-head">
            <h1 id="title">Fiche patient</h1>
            <div class="page-actions">
                <button type="button" class="btn btn-primary" id="open-qrcode" hidden>QR code</button>
                <a class="btn btn-primary" id="nouvelle-consultation"
                   href="${pageContext.request.contextPath}/consultations/nouvelle?idPatient=<c:out value='${param.id}'/>">Nouvelle consultation</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/patients">Retour à la liste</a>
            </div>
        </div>

        <%-- "erreurs" est rempli par @RValidation(vueErreur = "patient-detail") --%>
        <c:choose>
            <c:when test="${not empty erreurs}">
                <div class="alert alert-error visible" role="alert">
                    <c:forEach var="champ" items="${erreurs}">
                        <c:forEach var="message" items="${champ.value}"><c:out value="${message}" /> </c:forEach>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-error" id="error" role="alert"></div>
                <div class="surface surface-pad" id="record" data-id="<c:out value='${param.id}' />" aria-live="polite">
                    <p class="muted">Chargement de la fiche…</p>
                </div>
                <section class="surface surface-pad consultations">
                    <h2>Consultations <span class="badge" id="nb-consultations" hidden></span></h2>
                    <div id="consultations"><p class="muted">Chargement…</p></div>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<%-- QR code du patient (ouvert par le bouton « QR code ») --%>
<dialog class="dialog dialog-sm" id="qrcode-dialog" aria-labelledby="qrcode-title">
    <div class="dialog-header">
        <h2 id="qrcode-title">QR code</h2>
        <button type="button" class="dialog-close" data-close aria-label="Fermer">&times;</button>
    </div>
    <div class="dialog-body qrcode" id="qrcode-body"></div>
    <div class="dialog-footer">
        <button type="button" class="btn btn-secondary" data-close>Fermer</button>
    </div>
</dialog>

<%@ include file="fragments/footer.jspf" %>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/patient-detail.js"></script>
</body>
</html>
