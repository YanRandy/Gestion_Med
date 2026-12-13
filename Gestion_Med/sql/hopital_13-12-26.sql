-- Migration du 13-12-2026 : un vrai nom pour les médecins (affiché « Dr Nom Prénoms »).
-- À lancer après hopital_10-12-26.sql. Peut être relancée sans risque (IF NOT EXISTS).
--
-- Ce qu'elle touche : seulement 2 nouvelles colonnes de users, vides (NULL) au départ.
-- - Les autres colonnes, leurs valeurs et leur ordre ne bougent pas.
-- - Le Java ne connaît pas ces colonnes dans User : save() et update() ne les écrivent jamais,
--   donc un nom n'est jamais remplacé par NULL (même principe que patient.code_acces).
-- - Sans nom, l'affichage prend le début du username (avant le @) : jamais l'email entier.

BEGIN;

ALTER TABLE users ADD COLUMN IF NOT EXISTS nom VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS prenoms VARCHAR(150);

COMMIT;
