#!/usr/bin/env bash
# Builds the RoadSafe AI release artifacts:
#   dist/RoadSafe-AI.aab          app bundle for Google Play (videos in the install-time asset pack)
#   dist/RoadSafe-AI.apk          ONE installable universal APK (base + videos) for direct download
#
# Why the universal APK: a plain `assembleRelease` APK cannot carry the demo_videos asset pack, so
# the simulation videos would be missing. bundletool's universal mode merges the pack back in.
#
# Signing: with keystore.properties (or RS_KEYSTORE_* env vars) both files are signed with the real
# release key. Without it the AAB stays unsigned and the APK is signed with the local DEBUG key and
# named RoadSafe-AI-TEST-ONLY.apk: fine for testing, never for distribution (users could not
# update it with a properly signed build later).
#
# Usage: tools/release/build_release.sh   (from the project root; needs JDK and the Android SDK)
set -euo pipefail
cd "$(dirname "$0")/../.."

BUNDLETOOL_VERSION=1.18.3
BT=$(find "$HOME/.gradle/caches/modules-2/files-2.1/com.android.tools.build/bundletool/$BUNDLETOOL_VERSION" \
        -name "bundletool-$BUNDLETOOL_VERSION.jar" 2>/dev/null | head -1 || true)
if [ -z "$BT" ]; then
  mkdir -p build/tools
  BT=build/tools/bundletool-$BUNDLETOOL_VERSION.jar
  [ -f "$BT" ] || curl -fsSL -o "$BT" \
    "https://github.com/google/bundletool/releases/download/$BUNDLETOOL_VERSION/bundletool-all-$BUNDLETOOL_VERSION.jar"
fi

./gradlew bundleRelease --no-daemon "$@"

AAB=app/build/outputs/bundle/release/app-release.aab
mkdir -p dist
rm -f dist/RoadSafe-AI.aab dist/RoadSafe-AI.apk dist/RoadSafe-AI-TEST-ONLY.apk dist/universal.apks
cp "$AAB" dist/RoadSafe-AI.aab

prop() { [ -f keystore.properties ] && grep -E "^$1=" keystore.properties | head -1 | cut -d= -f2- || true; }
KS=${RS_KEYSTORE_FILE:-$(prop storeFile)}
if [ -n "$KS" ] && [ -f "$KS" ]; then
  java -jar "$BT" build-apks --bundle="$AAB" --output=dist/universal.apks --mode=universal \
    --ks="$KS" --ks-pass="pass:${RS_KEYSTORE_PASSWORD:-$(prop storePassword)}" \
    --ks-key-alias="${RS_KEY_ALIAS:-$(prop keyAlias)}" --key-pass="pass:${RS_KEY_PASSWORD:-$(prop keyPassword)}"
  OUT=dist/RoadSafe-AI.apk
else
  echo "WARNING: no release key found; signing a TEST-ONLY APK with the debug key." >&2
  java -jar "$BT" build-apks --bundle="$AAB" --output=dist/universal.apks --mode=universal
  OUT=dist/RoadSafe-AI-TEST-ONLY.apk
fi
unzip -p dist/universal.apks universal.apk > "$OUT"
rm -f dist/universal.apks
ls -l dist
