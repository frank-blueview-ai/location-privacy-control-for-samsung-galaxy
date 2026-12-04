#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_JAR:?Set ANDROID_JAR to an Android 35 or later platform jar}"
: "${BUILD_TOOLS:?Set BUILD_TOOLS to an Android SDK build-tools directory}"
: "${SIGNING_KEY:?Set SIGNING_KEY to the local PKCS12 keystore}"
: "${SIGNING_PASS_FILE:?Set SIGNING_PASS_FILE to the keystore password file}"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir "$work/classes" "$work/dex" "$work/generated"
"$BUILD_TOOLS/aapt2" compile --dir res -o "$work/resources.zip"
"$BUILD_TOOLS/aapt2" link --java "$work/generated" -I "$ANDROID_JAR" --manifest AndroidManifest.xml -o "$work/app.apk" "$work/resources.zip"
javac --release 8 -classpath "$ANDROID_JAR" -d "$work/classes" src/local/galaxy/switches/*.java "$work/generated/local/galaxy/switches/R.java"
jar cf "$work/classes.jar" -C "$work/classes" .
"$BUILD_TOOLS/d8" --min-api 31 --lib "$ANDROID_JAR" --output "$work/dex" "$work/classes.jar"
(cd "$work/dex" && zip -q "$work/app.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$work/app.apk" "$work/aligned.apk"
"$BUILD_TOOLS/apksigner" sign --ks "$SIGNING_KEY" --ks-key-alias galaxy-switches \
    --ks-pass "file:$SIGNING_PASS_FILE" --out LocationPrivacyControlForSamsungGalaxy.apk "$work/aligned.apk"
"$BUILD_TOOLS/apksigner" verify LocationPrivacyControlForSamsungGalaxy.apk
