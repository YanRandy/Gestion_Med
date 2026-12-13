<script setup>
// Une consultation : quand, qui, où, les mesures en tuiles, puis l'ordonnance.
import Mesure from "./Mesure.vue";
import { moment } from "../format.js";
import { alerte } from "../seuils.js";

const props = defineProps({ c: { type: Object, required: true } });

const MESURES = [
    { champ: "pouls", label: "Pouls", unite: "bpm" },
    { champ: "temperature", label: "Température", unite: "°C" },
    { champ: "tension", label: "Tension", unite: "mmHg" },
    { champ: "poids", label: "Poids", unite: "kg" },
    { champ: "taille", label: "Taille", unite: "m" }
];

const quand = moment(props.c.date);
const aucuneMesure = MESURES.every((m) => props.c[m.champ] === null || props.c[m.champ] === undefined);
const nbAlertes = MESURES.filter((m) => alerte(m.champ, props.c[m.champ])).length;
</script>

<template>
    <article class="carte">
        <header class="entete">
            <div>
                <p class="jour">{{ quand.jour }}</p>
                <p class="heure">à {{ quand.heure }}</p>
            </div>
            <p v-if="nbAlertes" class="badge">{{ nbAlertes }} {{ nbAlertes > 1 ? "alertes" : "alerte" }}</p>
        </header>

        <dl class="infos">
            <div><dt>Médecin</dt><dd>Dr {{ c.medecin }}</dd></div>
            <div><dt>Lieu</dt><dd>{{ c.etablissement }}</dd></div>
        </dl>

        <p v-if="aucuneMesure" class="vide">Paramètres non pris.</p>
        <div v-else class="mesures">
            <Mesure v-for="m in MESURES" :key="m.champ" v-bind="m" :valeur="c[m.champ]" />
        </div>

        <h3>Ordonnance</h3>
        <ul v-if="c.lignes.length" class="ordonnance">
            <li v-for="(l, i) in c.lignes" :key="i">
                <strong>{{ l.medicament }}</strong> <span class="qte">× {{ l.quantite }}</span>
                <span class="posologie">{{ l.posologie }}</span>
            </li>
        </ul>
        <p v-else class="vide">Aucun médicament prescrit.</p>
    </article>
</template>

<style scoped>
.carte {
    background: var(--paper);
    border-radius: var(--radius-lg);
    box-shadow: var(--shadow-sm);
    padding: 1.1rem 1rem 1.25rem;
    margin-bottom: 1rem;
}

.entete {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 1rem;
}

.jour {
    font-family: var(--font-display);
    font-weight: 700;
    font-size: 1.3rem;
    color: var(--ink);
}

.heure { color: var(--muted); }

.badge {
    background: var(--haut-bg);
    color: var(--haut);
    font-weight: 700;
    font-size: 0.85rem;
    border-radius: 999px;
    padding: 0.15rem 0.65rem;
    white-space: nowrap;
}

.infos {
    margin: 0.9rem 0;
    border-top: 1px solid var(--line);
}

.infos div {
    display: grid;
    grid-template-columns: 5.5rem 1fr;
    gap: 0.75rem;
    padding: 0.55rem 0;
    border-bottom: 1px solid var(--line);
}

dt { color: var(--muted); }

dd {
    margin: 0;
    font-weight: 700;
}

.mesures {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 0.6rem;
}

h3 {
    font-size: 1rem;
    margin: 1.1rem 0 0.4rem;
}

.ordonnance {
    list-style: none;
    margin: 0;
    padding: 0;
}

.ordonnance li {
    padding: 0.5rem 0.75rem;
    border-left: 3px solid var(--action);
    background: var(--canvas);
    border-radius: var(--radius);
    margin-bottom: 0.4rem;
}

.qte { color: var(--muted); }

.posologie {
    display: block;
    color: var(--muted);
    font-size: 0.95rem;
}

.vide { color: var(--muted); }
</style>
