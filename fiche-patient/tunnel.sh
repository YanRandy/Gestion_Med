#!/usr/bin/env bash
# Met la fiche patient sur Internet avec un tunnel rapide Cloudflare (gratuit, sans domaine).
# L'adresse (https://xxxx.trycloudflare.com) change à chaque lancement :
# le script la met dans QRCodeGen/config.ini, puis refait tous les QR.
#
# Avant : npm start (dans un autre terminal) et Tomcat lancé.
# Lancer : npm run tunnel. Arrêter : Ctrl+C.

set -u
cd "$(dirname "$0")"

PORT=${PORT:-3000}
CONFIG=$(realpath "${CONFIG:-../QRCodeGen/config.ini}")
QRCODEGEN=$(realpath ../QRCodeGen/build/QRCodeGen)
LOG=$(mktemp)

cloudflared tunnel --url "http://localhost:$PORT" >"$LOG" 2>&1 &
PID=$!
trap 'kill $PID 2>/dev/null; rm -f "$LOG"' EXIT

# cloudflared écrit l'adresse dans son journal au bout de quelques secondes
URL=""
for _ in $(seq 30); do
    URL=$(grep -o 'https://[a-z0-9-]*\.trycloudflare\.com' "$LOG" | head -1)
    [ -n "$URL" ] && break
    kill -0 $PID 2>/dev/null || break
    sleep 1
done
if [ -z "$URL" ]; then
    echo "Pas d'adresse reçue de Cloudflare :"
    cat "$LOG"
    exit 1
fi

echo "Adresse publique : $URL"
sed -i "s|^lien=.*|lien=$URL/patient?code=|" "$CONFIG"
echo "config.ini : lien=$URL/patient?code="

if "$QRCODEGEN" --force --config "$CONFIG"; then
    echo "QR refaits avec la nouvelle adresse."
else
    echo "QR NON refaits (Tomcat arrêté ?). Après l'avoir lancé : $QRCODEGEN --force --config $CONFIG"
fi

echo "Tunnel ouvert. Ctrl+C pour l'arrêter."
wait $PID
