<script setup>
// Une tuile : le nom de la mesure, la valeur en gros, et l'alerte ↑ / ↓ si elle sort des seuils.
import { computed } from "vue";
import { SEUILS, alerte } from "../seuils.js";

const props = defineProps({
    champ: { type: String, required: true },
    label: { type: String, required: true },
    unite: { type: String, required: true },
    valeur: { type: [Number, String], default: null }
});

const etat = computed(() => alerte(props.champ, props.valeur));
const absente = computed(() => props.valeur === null || props.valeur === undefined);
const seuil = SEUILS[props.champ];
const nombre = (n) => Number(n).toLocaleString("fr-FR"); // 36.8 → « 36,8 »
</script>

<template>
    <div class="mesure" :class="etat">
        <p class="label">{{ label }}</p>
        <p class="valeur">
            {{ absente ? "—" : nombre(valeur) }}<span v-if="!absente" class="unite">{{ unite }}</span>
        </p>
        <template v-if="etat">
            <p class="alerte">{{ etat === "haut" ? "↑ Trop haut" : "↓ Trop bas" }}</p>
            <p class="normal">normal : {{ nombre(seuil[0]) }} à {{ nombre(seuil[1]) }}</p>
        </template>
    </div>
</template>

<style scoped>
.mesure {
    border: 1px solid var(--line);
    border-radius: var(--radius-lg);
    padding: 0.7rem 0.8rem;
}

.label {
    color: var(--muted);
    font-size: 0.9rem;
}

.valeur {
    font-family: var(--font-display);
    font-weight: 700;
    font-size: 1.6rem;
    line-height: 1.2;
    color: var(--ink);
}

.unite {
    margin-left: 0.25rem;
    font-family: var(--font-body);
    font-size: 0.9rem;
    font-weight: 400;
    color: var(--muted);
}

.alerte {
    font-weight: 700;
    font-size: 0.9rem;
}

.normal {
    font-size: 0.8rem;
    color: var(--muted);
}

/* Trop haut : rouge. Trop bas : bleu. Bordure épaisse à gauche pour le voir de loin. */
.haut {
    border-color: var(--haut);
    border-left-width: 5px;
    background: var(--haut-bg);
}

.haut .valeur, .haut .alerte { color: var(--haut); }

.bas {
    border-color: var(--bas);
    border-left-width: 5px;
    background: var(--bas-bg);
}

.bas .valeur, .bas .alerte { color: var(--bas); }
</style>
