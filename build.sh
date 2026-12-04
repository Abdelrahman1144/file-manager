#!/bin/bash
# Build + sign. Needs: Android SDK (build-tools 33, platform 33), JDK 17.
# Release signing: KEYSTORE=/path/to.jks KEYSTORE_PASSWORD=... [KEY_ALIAS=filemanager] ./build.sh
set -e
cd "$(dirname "$0")"
SDK=${ANDROID_HOME:-$HOME/sdk}; BT=$SDK/build-tools/33.0.2; AJ=$SDK/platforms/android-33/android.jar
JAVA_HOME=${JAVA_HOME:-$(ls -d $HOME/jdk-17* 2>/dev/null | head -1)}; export PATH=$JAVA_HOME/bin:$PATH
LIBS=$(ls libs/*.jar | tr '\n' ':')
rm -rf build && mkdir -p build/classes
mkdir -p build/gen && $BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link --auto-add-overlay -o build/base.apk -I $AJ --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 33 --version-code 34 --version-name 4.3 -A assets -R build/res.zip --java build/gen
$BT/aidl -o build/gen -I src src/com/abdelrahman/filemanager/IFileService.aidl
javac --release 8 -encoding UTF-8 -Xlint:-options -cp $AJ:$LIBS -d build/classes $(find src build/gen -name '*.java')
$BT/d8 --release --min-api 24 --lib $AJ --output build $(find build/classes -name '*.class') $(ls libs/*.jar)
cd build && cp base.apk app.apk && zip -q -j app.apk classes.dex && cd ..
# 7-Zip native library (RAR 5, 7z, tar): ARM ABIs only
(cd nativelibs && zip -q -r ../build/app.apk lib && cd .. ) ; cd build && python3 -c "import zipfile;z=zipfile.ZipFile('app.apk');print([n for n in z.namelist() if n.endswith('.so')])" && cd ..
$BT/zipalign -f 4 build/app.apk build/aligned.apk
: "${KEYSTORE:?set KEYSTORE and KEYSTORE_PASSWORD}"
$BT/apksigner sign --ks "$KEYSTORE" --ks-pass env:KEYSTORE_PASSWORD --ks-key-alias ${KEY_ALIAS:-filemanager} --out build/FileManager.apk build/aligned.apk
$BT/apksigner verify --print-certs build/FileManager.apk | head -3
ls -la build/FileManager.apk
