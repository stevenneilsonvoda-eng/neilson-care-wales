#!/bin/bash
set -e
export JAVA_HOME=$HOME/workspace/tools/jdk17; export PATH=$JAVA_HOME/bin:$PATH
SDK=$HOME/workspace/tools/android-sdk; BT=$SDK/build-tools/34.0.0; AJAR=$SDK/platforms/android-34/android.jar
cd "$(dirname "$0")"
VER=$(grep -o 'android:versionName="[^"]*"' app/src/main/AndroidManifest.xml | cut -d'"' -f2)
rm -rf build && mkdir -p build/classes build/gen
$BT/aapt2 compile --dir app/src/main/res -o build/res.zip
$BT/aapt2 link -I $AJAR --manifest app/src/main/AndroidManifest.xml --java build/gen -o build/unsigned.apk build/res.zip
javac -encoding UTF-8 -source 17 -target 17 -cp $AJAR -d build/classes $(find app/src/main/java build/gen -name '*.java')
$BT/d8 --lib $AJAR --output build build/classes/dev/neilsoncare/wales/*.class
cd build && zip -q unsigned.apk classes.dex && cd ..
$BT/zipalign -f -p 4 build/unsigned.apk build/aligned.apk
mkdir -p ~/workspace/your_files
$BT/apksigner sign --ks neilson-care.keystore --ks-pass pass:neilsoncare --key-pass pass:neilsoncare --out ~/workspace/your_files/NeilsonCareWales-$VER.apk build/aligned.apk
$BT/apksigner verify ~/workspace/your_files/NeilsonCareWales-$VER.apk && echo SIGNATURE_OK
$BT/aapt dump badging ~/workspace/your_files/NeilsonCareWales-$VER.apk | head -5
echo PERMISSIONS:; $BT/aapt dump permissions ~/workspace/your_files/NeilsonCareWales-$VER.apk
ls -lh ~/workspace/your_files/NeilsonCareWales-$VER.apk; sha256sum ~/workspace/your_files/NeilsonCareWales-$VER.apk
