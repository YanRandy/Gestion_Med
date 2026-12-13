# Gestion_Med

Application web de gestion hospitalière : patients, consultations, ordonnances, QR code et fiche patient lisible au téléphone.

Stack : Randy Framework, Spring (IoC, JDBC), PostgreSQL. Autour : QRCodeGen (C++), RabbitMQ, fiche-patient (Node + Vue), Cloudflare.

## Prérequis

- JDK 21, Maven 3.8+, Tomcat 10.1+, PostgreSQL 14+
- Randy Framework installé dans le dépôt Maven local
- Docker (RabbitMQ)
- QRCodeGen : `sudo apt install cmake libcurl4-openssl-dev libjpeg-dev nlohmann-json3-dev libqrencode-dev librabbitmq-dev`
- fiche-patient : Node.js 22.9+
- Internet (option) : `cloudflared`

## Installation (une fois)

**Base**, dans `Gestion_Med/` :
```bash
psql -U postgres -c "CREATE DATABASE hopital;"
for f in hopital_22-11-26 donnees_test_22-11-26 hopital_9-12-26 hopital_10-12-26 hopital_13-12-26 donnees_test_13-12-26; do
  psql -U postgres -d hopital -v ON_ERROR_STOP=1 -f sql/$f.sql
done
```

**Configuration** (copier chaque `.example`, puis remplir) :

| Fichier | Contenu |
|---|---|
| `Gestion_Med/src/main/resources/db.properties` | base (garder `?stringtype=unspecified`) |
| `Gestion_Med/src/main/resources/rabbitmq.properties` | RabbitMQ |
| `Gestion_Med/src/main/resources/api.properties` | clé d'API |
| `QRCodeGen/config.ini` | même clé + `lien=` |
| `fiche-patient/.env` | même clé |

**Compiler** :
```bash
cmake -S QRCodeGen -B QRCodeGen/build && cmake --build QRCodeGen/build
cd fiche-patient && npm install
```

## Lancer

| # | Où | Commande | Rôle |
|---|---|---|---|
| 1 | partout | `docker start rabbitmq` | messages entre Gestion_Med et QRCodeGen |
| 2 | `Gestion_Med/` | `bash deploy.sh` | compile, déploie et démarre Tomcat |
| 3 | `QRCodeGen/` | `./build/QRCodeGen --ecoute` | crée les QR (nouveaux patients) |
| 4 | `fiche-patient/` | `npm start` | fiche au téléphone, port 3000 |
| 5 | `fiche-patient/` | `npm run tunnel` | option : accès Internet, refait les QR |

- Gestion_Med : http://localhost:8080/hopital/ (médecin de test : `medecin1@hopital.mg` / `medecin123`)
- Fiche : `http://IP_DU_PC:3000/patient?code=...` (le lien du QR)
- Tomcat déjà déployé : `tomcat` (choisir l'installation), puis `tomcat start` / `tomcat stop`.

## Tester sans Cloudflare

Le tunnel est **optionnel** : il sert seulement à ouvrir la fiche depuis Internet.

1. Lancer les étapes 1 à 4 (pas la 5).
2. Prendre un code d'accès : `psql -U postgres -d hopital -c "SELECT nom, code_acces FROM patient;"`
3. Ouvrir la fiche :
   - sur le PC : `http://localhost:3000/patient?code=LE_CODE`
   - au téléphone, sur le même Wi-Fi : `http://IP_DU_PC:3000/patient?code=LE_CODE` (IP : `hostname -I`)
4. Pour que le QR marche en Wi-Fi : `lien=http://IP_DU_PC:3000/patient?code=` dans `QRCodeGen/config.ini`, puis `./build/QRCodeGen --force`.

Pour Internet : installer `cloudflared`, puis l'étape 5. Pas de compte ni de domaine nécessaires.

Détails : `modeles/GUIDE_*.md`.
