// Seuils adulte (au repos). En dehors : ↑ trop haut (rouge) ou ↓ trop bas (bleu).
// La tension est la systolique (12/8 → 120). Mêmes seuils que Gestion_Med (patient-detail.js).
export const SEUILS = {
    pouls: [60, 100],        // bpm
    temperature: [36, 37.9], // °C
    tension: [90, 139]       // mmHg
};

/** "haut", "bas", ou null (normal, pas de seuil, ou pas de valeur) */
export function alerte(champ, valeur) {
    const seuil = SEUILS[champ];
    if (!seuil || valeur === null || valeur === undefined) return null;
    if (Number(valeur) > seuil[1]) return "haut";
    if (Number(valeur) < seuil[0]) return "bas";
    return null;
}
