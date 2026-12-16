# Building Neilson Care Wales
Android 8.0+ (minSdk 26), targetSdk 34, no third-party dependencies, no INTERNET permission.
Manual build used for 1.0.0 (JDK 17 + Android SDK build-tools 34.0.0):
1. aapt2 link -I android.jar --manifest app/src/main/AndroidManifest.xml --java build/gen -o build/unsigned.apk
2. javac -encoding UTF-8 -source 17 -target 17 -cp android.jar -d build/classes (all .java under app/src/main/java and build/gen)
3. d8 --lib android.jar --output build build/classes/dev/neilsoncare/wales/*.class
4. zip classes.dex into unsigned.apk, zipalign -f -p 4, then apksigner sign with the release keystore.
The release keystore is deliberately NOT in git. Keep it backed up securely; updates must be signed with the same key.
Gradle files are included for Android Studio import.
