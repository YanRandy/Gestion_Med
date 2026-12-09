CREATE TABLE IF NOT EXISTS etablissement (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(150) NOT NULL UNIQUE,
    adresse VARCHAR(255),
    telephone VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE medicament (
    id      SERIAL PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE consultation (
    id SERIAL PRIMARY KEY,
    id_patient INT NOT NULL,
    id_medecin INT NOT NULL,
    id_etablissement INT NOT NULL,
    date_heure_consultation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_patient) REFERENCES patient(id) ON DELETE RESTRICT,
    FOREIGN KEY (id_medecin) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (id_etablissement) REFERENCES etablissement(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_consultation_patient ON consultation(id_patient, date_heure_consultation DESC);

CREATE TABLE IF NOT EXISTS parametre (
    id SERIAL PRIMARY KEY,
    id_consultation INT NOT NULL UNIQUE,
    pouls SMALLINT CHECK (pouls BETWEEN 20 AND 250), --bpm
    temperature NUMERIC(3,1) CHECK (temperature BETWEEN 30 AND 45), --°C
    tension SMALLINT CHECK (tension BETWEEN 40 AND 250), --mmHg
    poids NUMERIC(5,2) CHECK (poids BETWEEN 1 AND 500), --kg
    taille NUMERIC(3,2) CHECK (taille BETWEEN 0.5 AND 3), --m
    FOREIGN KEY (id_consultation) REFERENCES consultation(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS ordonnance (
    id SERIAL PRIMARY KEY,
    id_consultation INT NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_consultation) REFERENCES consultation(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS ligne_ordonnance (
    id SERIAL PRIMARY KEY,
    id_ordonnance INT NOT NULL,
    id_medicament INT NOT NULL,
    quantite SMALLINT CHECK (quantite > 0),
    posologie VARCHAR(255),
    FOREIGN KEY (id_ordonnance) REFERENCES ordonnance(id) ON DELETE CASCADE,
    FOREIGN KEY (id_medicament) REFERENCES medicament(id) ON DELETE RESTRICT
);

INSERT INTO etablissement (nom, adresse) VALUES
    ('Hôpital principal', 'Antananarivo'),
    ('Centre de santé de base Analakely', 'Analakely, Antananarivo')
ON CONFLICT (nom) DO NOTHING;

INSERT INTO medicament (libelle) VALUES
    ('Paracétamol 500 mg'),
    ('Amoxicilline 500 mg'),
    ('Ibuprofène 400 mg'),
    ('Métronidazole 250 mg'),
    ('Artéméther-Luméfantrine 20/120 mg'),
    ('Sels de réhydratation orale'),
    ('Oméprazole 20 mg'),
    ('Cotrimoxazole 480 mg')
ON CONFLICT (libelle) DO NOTHING;