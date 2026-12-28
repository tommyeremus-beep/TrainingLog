#!/usr/bin/env bash
set -euo pipefail
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
jar="$ANDROID_HOME/platforms/android-35/android.jar"
mkdir -p build/{classes,dex}
javac -source 8 -target 8 -bootclasspath "$jar:$ANDROID_HOME/build-tools/35.0.0/core-lambda-stubs.jar" -d build/classes android/Main.java
d8 --lib "$jar" --min-api 26 --output build/dex build/classes/com/tommy/traininglog/*.class
aapt2 compile --dir android/res -o build/res.zip
aapt2 link -I "$jar" --manifest android/AndroidManifest.xml --version-code "${GITHUB_RUN_NUMBER:-1}" --version-name "1.3.${GITHUB_RUN_NUMBER:-1}" -A docs -o build/raw.apk build/res.zip
(cd build/dex && zip -q ../raw.apk classes.dex)
zipalign -f 4 build/raw.apk build/aligned.apk
if [[ -z "${KEYSTORE_B64:-}" ]]; then echo "Unsigned build only"; exit 0; fi
umask 077
key=$(mktemp)
trap 'rm -f "$key"' EXIT
printf %s "$KEYSTORE_B64" | base64 -d >"$key"
apksigner sign --ks "$key" --ks-pass env:KEYSTORE_PASSWORD --out build/TrainingLog.apk build/aligned.apk
apksigner verify build/TrainingLog.apk
