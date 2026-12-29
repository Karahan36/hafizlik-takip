#!/bin/bash
# Builds and signs the Android app
mkdir -p "$(dirname "$0")/out"; set -e; cd "$(dirname "$0")"; J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf out/*; mkdir -p out/c; javac -nowarn --release 8 -encoding UTF-8 -cp lib/a28.jar -d out/c src/tr/hafizlik/takip/*.java 2>&1 | grep -A3 'error' || true
dalvik-exchange --dex --min-sdk-version=24 --output=out/classes.dex out/c 2>&1 | grep -v Picked || true
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -F out/a.apk; (cd out; aapt add a.apk classes.dex >/dev/null); zipalign -f -p 4 out/a.apk out/b.apk
apksigner sign --v4-signing-enabled false --ks /home/user/imza/hafizlik-imza.p12 --ks-pass file:/home/user/imza/sifre.txt --out /home/user/hafizlik-takip.apk out/b.apk 2>/dev/null
apksigner verify -v /home/user/hafizlik-takip.apk 2>/dev/null | head -1; aapt dump badging /home/user/hafizlik-takip.apk | grep -E '^package|uses-perm' | cut -c1-90; dexdump out/classes.dex | grep 'Class desc' | grep -c takip
