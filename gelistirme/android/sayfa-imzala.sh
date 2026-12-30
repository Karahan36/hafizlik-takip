#!/bin/bash
# Prepares the installer-free update: ./sayfa-imzala.sh KOD AD EN_AZ_APK_KODU   e.g. 14 2.3 13
set -e; [[ $1 =~ ^[0-9]+$ && $2 =~ ^[0-9.]+$ && $3 =~ ^[0-9]+$ ]] || { sed -n 2p "$0"; exit 1; }
cd "$(dirname "$0")"; H=../..; I=${IMZA:-/home/user/imza}
grep -q "SURUM='$2'" assets/index.html || { echo "assets/index.html sürümü $2 değil"; exit 1; }
cp assets/index.html $H/sayfa.html
V="{\"tur\":\"hafizlik-sayfa\",\"kod\":$1,\"ad\":\"$2\",\"apk\":$3,\"sha256\":\"$(sha256sum < $H/sayfa.html | cut -d' ' -f1)\"}"
B=$(printf %s "$V" | openssl dgst -sha256 -sign <(openssl pkcs12 -in $I/hafizlik-imza.p12 -nocerts -nodes -passin file:$I/sifre.txt 2>/dev/null) | base64 -w0)
[ ${#B} -gt 300 ] || { echo "imzalanamadı"; exit 1; }
printf '{"veri":"%s","imza":"%s"}\n' "${V//\"/\\\"}" "$B" > $H/sayfa.json; cat $H/sayfa.json
