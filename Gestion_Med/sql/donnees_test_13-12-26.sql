-- ============================================================
--  Données de test du 13-12-2026 : consultations, paramètres, ordonnances
--  À lancer après hopital_9-12-26.sql, hopital_10-12-26.sql et donnees_test_22-11-26.sql :
--  psql -h localhost -U postgres -d hopital -v ON_ERROR_STOP=1 -f sql/donnees_test_13-12-26.sql
--
--  Peut être relancé : une consultation déjà là (même patient, même date) est sautée.
--  Des valeurs exprès anormales (pouls, température, tension) pour voir les alertes ↑ ↓.
-- ============================================================

BEGIN;

INSERT INTO etablissement (nom, adresse) VALUES
    ('Centre de santé de base Isotry', 'Isotry, Antananarivo')
ON CONFLICT (nom) DO NOTHING;

INSERT INTO medicament (libelle) VALUES
    ('Amlodipine 5 mg'),
    ('Furosémide 40 mg'),
    ('Salbutamol 100 µg')
ON CONFLICT (libelle) DO NOTHING;

-- Un patient âgé, hypertendu (date de naissance présumée)
INSERT INTO patient (nom, prenoms, date_naissance, est_date_presumee, sexe, adresse,
                     id_situation_matrimoniale, id_nationalite)
SELECT 'Randria', 'Paul', DATE '1948-01-01', true, 'M', 'Isotry, Antananarivo',
       (SELECT id FROM situation_matrimoniale WHERE libelle = 'Veuf(ve)'),
       (SELECT id FROM nationalite WHERE libelle = 'Malagasy')
WHERE NOT EXISTS (SELECT 1 FROM patient WHERE nom = 'Randria' AND prenoms = 'Paul');

-- Une consultation complète, comme ConsultationService.creer() :
-- consultation + parametre (toujours) + ordonnance (toujours) + ses lignes.
-- lignes = {{médicament, quantité, posologie}, ...}
-- Un nom inconnu (patient, médecin, médicament...) donne NULL → erreur NOT NULL → tout est annulé.
CREATE FUNCTION pg_temp.consultation(
    p_patient TEXT, p_medecin TEXT, p_etablissement TEXT, p_date TIMESTAMP,
    p_pouls INT, p_temperature NUMERIC, p_tension INT, p_poids NUMERIC, p_taille NUMERIC,
    p_lignes TEXT[]
) RETURNS void AS $$
DECLARE
    v_patient INT := (SELECT id FROM patient WHERE nom || ' ' || prenoms = p_patient);
    v_consultation INT;
    v_ordonnance INT;
BEGIN
    IF EXISTS (SELECT 1 FROM consultation WHERE id_patient = v_patient AND date_heure_consultation = p_date) THEN
        RETURN;
    END IF;

    INSERT INTO consultation (id_patient, id_medecin, id_etablissement, date_heure_consultation)
    VALUES (v_patient,
            (SELECT id FROM users WHERE email = p_medecin),
            (SELECT id FROM etablissement WHERE nom = p_etablissement),
            p_date)
    RETURNING id INTO v_consultation;

    INSERT INTO parametre (id_consultation, pouls, temperature, tension, poids, taille)
    VALUES (v_consultation, p_pouls, p_temperature, p_tension, p_poids, p_taille);

    INSERT INTO ordonnance (id_consultation) VALUES (v_consultation)
    RETURNING id INTO v_ordonnance;

    FOR i IN 1 .. coalesce(array_length(p_lignes, 1), 0) LOOP
        INSERT INTO ligne_ordonnance (id_ordonnance, id_medicament, quantite, posologie)
        VALUES (v_ordonnance,
                (SELECT id FROM medicament WHERE libelle = p_lignes[i][1]),
                p_lignes[i][2]::SMALLINT,
                p_lignes[i][3]);
    END LOOP;
END $$ LANGUAGE plpgsql;

-- patient, médecin, établissement, date, pouls, temp., tension, poids, taille, lignes

-- Rakoto Jean : une visite normale, un paludisme (fièvre, pouls rapide), une tension basse
SELECT pg_temp.consultation('Rakoto Jean', 'medecin1@hopital.mg', 'Hôpital principal', '2026-10-05 09:10',
    72, 36.8, 120, 70.5, 1.72,
    ARRAY[['Paracétamol 500 mg', '10', '1 comprimé 3 fois par jour si douleur']]);
SELECT pg_temp.consultation('Rakoto Jean', 'medecin2@hopital.mg', 'Centre de santé de base Analakely', '2026-11-18 14:30',
    118, 40.2, 95, 68.0, 1.72,
    ARRAY[['Artéméther-Luméfantrine 20/120 mg', '24', '4 comprimés matin et soir pendant 3 jours'],
          ['Paracétamol 500 mg', '12', '1 comprimé toutes les 6 heures si fièvre']]);
SELECT pg_temp.consultation('Rakoto Jean', 'medecin1@hopital.mg', 'Hôpital principal', '2026-12-02 08:45',
    64, 37.1, 85, 68.4, 1.72,
    ARRAY[['Sels de réhydratation orale', '6', '1 sachet dans 1 litre d''eau par jour']]);

-- Rasoa Hanta : pouls très lent + hypothermie + tension basse, puis une infection, puis paramètres non pris
SELECT pg_temp.consultation('Rasoa Hanta', 'medecin2@hopital.mg', 'Hôpital principal', '2026-10-20 10:00',
    38, 35.2, 82, 54.0, 1.60,
    '{}'::TEXT[]);
SELECT pg_temp.consultation('Rasoa Hanta', 'medecin1@hopital.mg', 'Centre de santé de base Analakely', '2026-11-25 16:20',
    88, 38.6, 135, 55.2, 1.60,
    ARRAY[['Amoxicilline 500 mg', '21', '1 gélule 3 fois par jour pendant 7 jours']]);
SELECT pg_temp.consultation('Rasoa Hanta', 'medecin2@hopital.mg', 'Centre de santé de base Isotry', '2026-12-11 11:00',
    NULL, NULL, NULL, NULL, NULL,
    ARRAY[['Oméprazole 20 mg', '14', '1 gélule le matin à jeun']]);

-- Randria Paul : tension très haute, puis crise (pouls et tension au plus haut), puis tout s'effondre
SELECT pg_temp.consultation('Randria Paul', 'medecin1@hopital.mg', 'Hôpital principal', '2026-10-12 09:30',
    52, 36.4, 195, 82.0, 1.68,
    ARRAY[['Amlodipine 5 mg', '30', '1 comprimé le matin']]);
SELECT pg_temp.consultation('Randria Paul', 'medecin1@hopital.mg', 'Hôpital principal', '2026-11-09 10:15',
    145, 36.9, 230, 81.3, 1.68,
    ARRAY[['Amlodipine 5 mg', '30', '1 comprimé le matin'],
          ['Furosémide 40 mg', '10', '1 comprimé le matin pendant 10 jours']]);
SELECT pg_temp.consultation('Randria Paul', 'medecin2@hopital.mg', 'Centre de santé de base Isotry', '2026-12-10 15:40',
    30, 34.8, 62, 79.0, 1.68,
    '{}'::TEXT[]);

-- Nom des médecins de test (il faut d'abord la migration hopital_13-12-26.sql).
-- Ne touche qu'aux médecins sans nom.
UPDATE users SET nom = 'Rabe', prenoms = 'Hery'
WHERE email = 'medecin1@hopital.mg' AND nom IS NULL;
UPDATE users SET nom = 'Ravelo', prenoms = 'Nirina'
WHERE email = 'medecin2@hopital.mg' AND nom IS NULL;

COMMIT;
