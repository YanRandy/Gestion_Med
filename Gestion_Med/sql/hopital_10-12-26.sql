-- Migration du 10-12-2026 : un code d'accès secret par patient, pour le lien du QR code.
-- À lancer après hopital_9-12-26.sql. Peut être relancée sans risque (IF NOT EXISTS).
--
-- Ce qu'elle touche : seulement la nouvelle colonne code_acces et son index.
-- - ADD COLUMN ajoute la colonne à la fin : les autres colonnes, leurs valeurs et leur ordre ne bougent pas.
-- - DEFAULT gen_random_uuid() donne un code à chaque patient déjà en base, et à chaque nouveau.
-- - Le Java ne connaît pas cette colonne dans Patient : save() et update() ne l'écrivent jamais,
--   donc un code n'est jamais remplacé par NULL ni changé par une modification de la fiche.
-- gen_random_uuid() est intégré à PostgreSQL depuis la version 13.

BEGIN;

ALTER TABLE patient ADD COLUMN IF NOT EXISTS code_acces UUID NOT NULL DEFAULT gen_random_uuid();
CREATE UNIQUE INDEX IF NOT EXISTS idx_patient_code_acces ON patient (code_acces);

COMMIT;
