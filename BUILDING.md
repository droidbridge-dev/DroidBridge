# Building / ビルド方法

DroidBridge is built with the Android SDK command-line tools (aapt2, d8, apksigner) and javac.
No Gradle is required.

DroidBridgeはAndroid SDKのコマンドラインツール（aapt2、d8、apksigner）とjavacでビルドします。Gradleは不要です。

1. Compile `src/` with javac (bootclasspath: android.jar, API 34)
2. Convert classes to dex with d8
3. Compile and link resources with aapt2 (manifest: AndroidManifest.xml, assets: bundled APKs)
4. zipalign and sign with your own keystore

Note: the bundled apps (Aurora Store, Fossify apps) are separate GPLv3 APKs placed in `assets/`.
They are not included in this repository; download them from their official sources (see README).

注意：同梱アプリ（Aurora Store、Fossify系）は別配布のGPLv3 APKで、`assets/` に配置します。
このリポジトリには含まれていません。公式配布元から取得してください（README参照）。
