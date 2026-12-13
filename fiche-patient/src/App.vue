<script setup>
// La page : lit ?code= dans le lien du QR, demande la fiche au serveur Node, affiche le patient.
import { computed, onMounted, ref } from "vue";
import Consultation from "./components/Consultation.vue";
import { age, dateLongue } from "./format.js";

const fiche = ref(null);
const erreur = ref("");

onMounted(async () => {
    const code = new URLSearchParams(location.search).get("code") ?? "";
    try {
        const reponse = await fetch(`/api/fiche?code=${encodeURIComponent(code)}`);
        const data = await reponse.json();
        if (!reponse.ok) throw new Error(data.message);
        fiche.value = data;
        document.title = `${nom.value} · Fiche patient`;
    } catch (e) {
        erreur.value = e.message || "Service indisponible, réessayez plus tard.";
    }
});

const patient = computed(() => fiche.value?.patient);
const nom = computed(() => [patient.value.nom, patient.value.prenoms].filter(Boolean).join(" "));
const identite = computed(() => {
    const p = patient.value;
    const ans = age(p.dateNaissance);
    return [
        { F: "Femme", M: "Homme" }[p.sexe],
        ans === null ? null : `${ans} ans`,
        `né(e) le ${dateLongue(p.dateNaissance)}${p.estDatePresumee ? " (présumée)" : ""}`
    ].filter(Boolean).join(" · ");
});
</script>

<template>
    <header class="bandeau">
        <p class="marque">Gestion Med · Fiche patient</p>
        <template v-if="patient">
            <h1>{{ nom }}</h1>
            <p class="identite">{{ identite }}</p>
        </template>
    </header>

    <main>
        <p v-if="erreur" class="message">{{ erreur }}</p>
        <p v-else-if="!fiche" class="message">Chargement…</p>
        <template v-else>
            <h2>Consultations <span class="compte">{{ fiche.consultations.length }}</span></h2>
            <p v-if="!fiche.consultations.length" class="message">Aucune consultation.</p>
            <Consultation v-for="c in fiche.consultations" :key="c.id" :c="c" />
        </template>
    </main>
</template>

<style scoped>
.bandeau {
    background: var(--ink);
    color: var(--on-ink);
    padding: 1.25rem 1rem 1.5rem;
}

.bandeau > * {
    max-width: 40rem;
    margin-inline: auto;
}

.marque {
    color: var(--on-ink-muted);
    font-size: 0.85rem;
    letter-spacing: 0.04em;
    text-transform: uppercase;
}

h1 {
    color: var(--on-ink);
    font-size: 1.75rem;
    margin-top: 0.4rem;
}

.identite { color: var(--on-ink-muted); }

main {
    max-width: 40rem;
    margin: 0 auto;
    padding: 1.25rem 1rem 3rem;
}

h2 {
    font-size: 1.25rem;
    margin-bottom: 0.75rem;
    display: flex;
    align-items: center;
    gap: 0.5rem;
}

.compte {
    background: var(--action-soft);
    color: var(--action);
    border-radius: 999px;
    padding: 0 0.6rem;
    font-size: 0.95rem;
}

.message {
    background: var(--paper);
    border-radius: var(--radius-lg);
    padding: 1rem;
    color: var(--muted);
    box-shadow: var(--shadow-sm);
}
</style>
