# DroidBridge

![DroidBridge icon](icon_final.png)

**PCなしで、Android同士をUSBでつないで操作するアプリ。**
**Control another Android over USB — no PC needed.**

- 日本語 / English UI（画面上部のボタンで切り替え / switch with the button at the top）
- 広告なし・トラッカーなし / No ads, no trackers
- ルート不要（相手側はUSBデバッグONのみ）/ No root required (just USB debugging on the other device)

---

## できること / Features

- 相手をFastboot / リカバリー / ダウンロードモード（Samsung）で起動、通常再起動、電源オフ
  Reboot the other device to Fastboot / Recovery / Download Mode (Samsung), normal reboot, power off
- 相手のGoogleアプリ26個をまとめて無効化／有効化（キーボード・音声入力含む。実行前に警告あり）
  Disable/enable 26 Google apps on the other device in bulk (incl. keyboards and voice input, with a warning first)
- 相手のプライベートDNS変更（AdGuard DNS / 自動 / オフ）
  Change the other device's private DNS (AdGuard DNS / automatic / off)
- 同梱アプリ（Aurora Store + Fossify系9アプリ）をまとめて相手にインストール
  Install bundled apps (Aurora Store + 9 Fossify apps) to the other device in bulk

## 使い方 / How to use

1. 相手のAndroidで開発者向けオプション →「USBデバッグ」をON
   On the other Android, turn ON Developer options → USB debugging
2. このスマホと相手をUSBケーブル（OTG）で接続
   Connect this phone and the other device with a USB (OTG) cable
3. このアプリのUSBアクセス許可と、相手画面に出る「USBデバッグを許可しますか？」の両方を許可
   Allow both this app's USB access and the "Allow USB debugging?" prompt on the other device
4. ボタンを押して操作します。再起動系は押すとすぐに実行されます
   Tap a button. Reboot actions run immediately.

注意：Galaxyには一般的なFastboot画面がないため、「ファストブート画面で起動」はSamsungのダウンロードモードになります。相手を再起動するとUSB接続は切れるので、次に操作するときは再接続してください。

Note: Galaxy devices have no standard Fastboot screen, so "Reboot to Fastboot" opens Samsung Download Mode instead. Rebooting the other device drops the USB connection; reconnect before the next operation.

## 動作環境 / Requirements

- 操作する側：Android 4.1〜最新（API 16〜）、USBホスト（OTG）対応
  Host device: Android 4.1-latest (API 16+) with USB host (OTG) support
- 操作される側：USBデバッグが使えるAndroid（〜最新。プライベートDNS変更はAndroid 9〜最新）
  Target device: any Android with USB debugging, up to the latest (private DNS change: Android 9-latest)
- 同梱アプリのインストール先：Aurora StoreはAndroid 6〜最新、Fossify系はAndroid 8〜最新。相手がそれより古い場合は、そのアプリだけ飛ばして理由を表示します
  Bundled apps on the target: Aurora Store Android 6-latest, Fossify apps Android 8-latest; older targets skip just those apps, with the reason shown

## インストールについて / Installation

GitHub Releasesから `DroidBridge_v0.2.apk` をダウンロードしてインストールしてください。

Download `DroidBridge_v0.2.apk` from GitHub Releases and install it.

- サイズ / Size: 66,058,446 bytes
- SHA-256: `1231ae51f8d0dbf5c1215170af58b3eba09299b67b618c4d65e2c92b229cfff2`
- 署名証明書 SHA-256 / Signing certificate SHA-256: `b0b8fce125d6d17bbe75a57d860a12e4d1d6a97889591848b7812822e218e948`

初回インストール時にGoogle Playプロテクトのスキャン確認が表示されることがあります（Playストア外の新しいアプリでは一般的な表示です）。「スキャン」を選んで問題がなければ、そのままインストールできます。Playプロテクトを無効化する必要はありません。

On first install, Google Play Protect may show a scan prompt (normal for new apps from outside the Play Store). Choose "Scan"; if it reports no problem, install as usual. There is no need to disable Play Protect.

## 警告 / Warning

Googleアプリ26個の無効化では、GboardやAndroidキーボードなどのキーボードアプリも無効化されます。実行前に、無効化される26個の一覧がアプリ内の警告に表示されます。キーボードが使えなくなる前に、別のキーボードアプリをインストールしておくことをおすすめします。システムアプリの無効化は相手の端末を不安定にする恐れがあるため、自己責任で使用してください。

Disabling the 26 Google apps also disables keyboard apps such as Gboard and the Android keyboard. Before it runs, the warning in the app lists all 26 apps that will be disabled. Install another keyboard app first so you are not left without one. Disabling system apps can make the other device unstable; use at your own risk.

## 同梱アプリとライセンス / Bundled apps & licenses

同梱アプリはすべて無改変のオープンソースで、GNU GPLv3で配布されています。
ライセンス全文: https://www.gnu.org/licenses/gpl-3.0.html

All bundled apps are unmodified open-source software distributed under the GNU GPLv3.
Full license: https://www.gnu.org/licenses/gpl-3.0.html

- Aurora Store 4.8.6 (GPL-3.0-or-later) — https://gitlab.com/AuroraOSS/AuroraStore
- Fossify Gallery 1.14.3 / File Manager 1.6.5 / Voice Recorder 1.7.5 / Messages 1.10.3 / Notes 1.7.0 / Clock 1.6.0 / Contacts 1.6.0 / Calculator 1.4.0 / Phone 1.11.1 (GPL-3.0-only) — https://github.com/FossifyOrg

各アプリの著作権はそれぞれの開発者に帰属します。本アプリは各プロジェクトの公式配布物ではありません。

Copyright of each bundled app belongs to its developers. This app is not an official release of those projects.

## 検索キーワード / Keywords

USBデバッグ スマホ同士 PCなし ADB Android同士 Googleアプリ無効化 プライベートDNS Aurora Store Fossify 一括インストール
ADB without PC, phone to phone USB debugging, disable Google apps, private DNS, bulk install APK
