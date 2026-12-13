// Dates venues de Gestion_Med : "1990-05-14" ou [1990, 5, 14] (selon Jackson), et "2026-11-18 14:30".

function enDate(valeur) {
    if (Array.isArray(valeur)) return new Date(valeur[0], valeur[1] - 1, valeur[2]);
    const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(String(valeur ?? ""));
    return m ? new Date(m[1], m[2] - 1, m[3]) : null;
}

/** "14 mai 1990" */
export function dateLongue(valeur) {
    const d = enDate(valeur);
    return d ? d.toLocaleDateString("fr-FR", { day: "numeric", month: "long", year: "numeric" }) : "—";
}

/** Âge en années révolues, ou null */
export function age(valeur) {
    const d = enDate(valeur);
    if (!d) return null;
    const auj = new Date();
    const anniversairePasse = auj.getMonth() > d.getMonth() || (auj.getMonth() === d.getMonth() && auj.getDate() >= d.getDate());
    return auj.getFullYear() - d.getFullYear() - (anniversairePasse ? 0 : 1);
}

/** "2026-11-18 14:30" → { jour: "18 novembre 2026", heure: "14:30" } */
export function moment(valeur) {
    const [jour, heure] = String(valeur ?? "").split(" ");
    return { jour: dateLongue(jour), heure: heure ?? "" };
}
