#!/bin/sh
# Builds leave-planner.apk without Android Studio. On Ubuntu:
#   apt install aapt apksigner dalvik-exchange zipalign libandroid-23-java openjdk-21-jdk-headless
# Usage: KEYSTORE=/path/key.p12 KEYPASS=... ./build.sh      (never commit the key)
set -e
cd "$(dirname "$0")"
JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
rm -rf build && mkdir -p build/gen build/cls
aapt package -f -m -M AndroidManifest.xml -S res -I "$JAR" -J build/gen -F build/a.apk
javac -nowarn -source 8 -target 8 -bootclasspath "$JAR" -d build/cls $(find src build/gen -name '*.java')
dalvik-exchange --dex --min-sdk-version=23 --output=build/classes.dex build/cls
(cd build && aapt add -k a.apk classes.dex >/dev/null)
zipalign -f 4 build/a.apk build/b.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYPASS --out build/leave-planner.apk build/b.apk
apksigner verify --verbose --print-certs build/leave-planner.apk
