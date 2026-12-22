package app.recoveryboot.fastboot;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.hardware.usb.UsbDevice;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    private AdbUsbClient client;

    // --- i18n: Japanese default, English toggle ---
    private static boolean EN = !"ja".equals(java.util.Locale.getDefault().getLanguage());
    private static final java.util.Map<String, String> EN_MAP = new java.util.HashMap<String, String>();
    static {
        EN_MAP.put("Android システム", "Android System");
        EN_MAP.put("Androidの土台そのものです。無効化すると相手がまともに動かなくなります。", "This is the foundation of Android. Disabling it will break the other device.");
        EN_MAP.put("Bluetoothが使えなくなります。", "Bluetooth will stop working.");
        EN_MAP.put("DroidBridge（軽量版）", "DroidBridge (Lite)");
        EN_MAP.put("Fossify ギャラリー", "Fossify Gallery");
        EN_MAP.put("Fossify ファイル", "Fossify File Manager");
        EN_MAP.put("Fossify ボイスレコーダー", "Fossify Voice Recorder");
        EN_MAP.put("Fossify メッセージ", "Fossify Messages");
        EN_MAP.put("Fossify メモ", "Fossify Notes");
        EN_MAP.put("Fossify 時計", "Fossify Clock");
        EN_MAP.put("Fossify 連絡先", "Fossify Contacts");
        EN_MAP.put("Fossify 電卓", "Fossify Calculator");
        EN_MAP.put("Fossify 電話", "Fossify Phone");
        EN_MAP.put("Google Play 開発者サービス", "Google Play services");
        EN_MAP.put("Google カメラ", "Google Camera");
        EN_MAP.put("Google カレンダー", "Google Calendar");
        EN_MAP.put("Google ドライブ", "Google Drive");
        EN_MAP.put("Google フォト", "Google Photos");
        EN_MAP.put("Google マップ", "Google Maps");
        EN_MAP.put("Google メッセージ", "Google Messages");
        EN_MAP.put("Google系アプリが軒並み動かなくなります。", "Most Google apps will stop working.");
        EN_MAP.put("Google音声入力と読み上げが使えなくなります。", "Google voice input and text-to-speech will stop working.");
        EN_MAP.put("One UI ホーム", "One UI Home");
        EN_MAP.put("Pixel 天気", "Pixel Weather");
        EN_MAP.put("Play ストア", "Play Store");
        EN_MAP.put("Playストアが使えなくなります。", "The Play Store will stop working.");
        EN_MAP.put("SMSまわりが壊れる恐れがあります。", "SMS may break.");
        EN_MAP.put("USBの許可が下りました。もう一度ボタンを押すと接続します。", "USB permission granted. Tap the button again to connect.");
        EN_MAP.put("USBデバッグ経由の操作ができなくなり、このアプリから元に戻せなくなる恐れがあります。", "USB debugging may stop working, and you may not be able to undo this from this app.");
        EN_MAP.put("XAPK内にAPKがありません", "No APK inside the XAPK");
        EN_MAP.put("\nシステムアプリ", "\nSystem apps");
        EN_MAP.put("\nシステムアプリです。無効化すると相手の動作が不安定になったり、起動しなくなったりする恐れがあります。有効化で戻せますが、相手が起動しない場合はこのアプリからも戻せません。", "\nThis is a system app. Disabling it may make the other device unstable or unbootable. You can re-enable it, but if the device no longer boots, this app cannot fix it either.");
        EN_MAP.put("\nシステムアプリをこのユーザーから削除します。アプリ自体は残るので、このアプリの「復元」で戻せますが、相手の動作に影響する恐れがあります。", "\nThis removes the system app for this user. The app itself remains and can be restored with Restore in this app, but it may affect how the other device works.");
        EN_MAP.put("\nプライベートDNSを変更", "\nChange private DNS");
        EN_MAP.put("\nユーザーアプリ", "\nUser apps");
        EN_MAP.put("\n使い方：\n1. 相手のAndroidで開発者向けオプション→「USBデバッグ」をON\n2. このスマホと相手をUSBケーブル（OTG）で接続\n3. このアプリのUSBアクセス許可と、相手画面に出る「USBデバッグを許可しますか？」の両方を許可\n4. ボタンを押して操作します。再起動系は押すとすぐに実行されます\n\n注意：相手がGalaxyの場合は一般的なFastboot画面がなく、「ファストブート画面で起動」はSamsungのダウンロードモード画面になります。相手を再起動するとUSB接続は切れるので、次に操作するときは再接続してください。\n\n対応バージョン：操作する側はAndroid 4.1以降（USBホスト対応機種）。同梱アプリは相手側にAurora StoreがAndroid 6以降、Fossify系がAndroid 8以降必要で、相手がそれより古い場合はそのアプリだけ飛ばします。", "\nHow to use:\n1. On the other Android, turn ON Developer options -> USB debugging\n2. Connect this phone and the other device with a USB (OTG) cable\n3. Allow both this app's USB access and the 'Allow USB debugging?' prompt on the other device\n4. Then just press buttons. Reboot buttons act immediately.\n\nNote: Galaxy devices have no standard Fastboot screen, so 'Reboot to Fastboot' opens Samsung Download Mode instead. Rebooting the other device drops the USB connection; reconnect before the next operation.\n\nSupported versions: the host needs Android 4.1+ with USB host support. Bundled apps need Android 6+ (Aurora Store) or Android 8+ (Fossify) on the other device; older targets skip just those apps.");
        EN_MAP.put("\n同梱アプリ", "\nBundled apps");
        EN_MAP.put("\n同梱アプリについて：\n同梱アプリはすべて無改変のオープンソースで、GNU GPLv3で配布されています。ライセンス全文: https://www.gnu.org/licenses/gpl-3.0.html\n・Aurora Store 4.8.6 (GPL-3.0-or-later) ソース: https://gitlab.com/AuroraOSS/AuroraStore\n・Fossify系9アプリ (GPL-3.0-only) ソース: https://github.com/FossifyOrg\n　Gallery 1.14.3 / File Manager 1.6.5 / Voice Recorder 1.7.5 / Messages 1.10.3 / Notes 1.7.0 / Clock 1.6.0 / Contacts 1.6.0 / Calculator 1.4.0 / Phone 1.11.1\n各アプリの著作権はそれぞれの開発者に帰属します。本アプリは各プロジェクトの公式配布物ではありません。", "\nAbout the bundled apps:\nAll bundled apps are unmodified open-source software distributed under the GNU GPLv3. Full license: https://www.gnu.org/licenses/gpl-3.0.html\n- Aurora Store 4.8.6 (GPL-3.0-or-later) Source: https://gitlab.com/AuroraOSS/AuroraStore\n- 9 Fossify apps (GPL-3.0-only) Source: https://github.com/FossifyOrg\n  Gallery 1.14.3 / File Manager 1.6.5 / Voice Recorder 1.7.5 / Messages 1.10.3 / Notes 1.7.0 / Clock 1.6.0 / Contacts 1.6.0 / Calculator 1.4.0 / Phone 1.11.1\nCopyright of each app belongs to its developers. This app is not an official release of those projects.");
        EN_MAP.put("\n失敗：", "\nFailed: ");
        EN_MAP.put("\n無効化すると相手でこのアプリが使えなくなります（有効化で戻せます）。", "\nDisabling makes this app unusable on the other device (re-enable to undo).");
        EN_MAP.put("\n相手から完全に消えます（データも消えます）。", "\nIt will be completely removed from the other device (data too).");
        EN_MAP.put("\n相手から消えます（データも消えます）。同梱アプリなので、また入れ直せます。", "\nIt will be removed from the other device (data too). It is a bundled app, so you can reinstall it.");
        EN_MAP.put("\n相手のアプリ管理（システムアプリ含む）", "\nManage apps on the other device (incl. system apps)");
        EN_MAP.put("\n相手へのアプリインストール", "\nInstall apps to the other device");
        EN_MAP.put("pm install失敗: ", "pm install failed: ");
        EN_MAP.put("▶ 相手をファストブート画面で起動", "▶ Reboot other device to Fastboot");
        EN_MAP.put("⚠ 26個まとめて無効化する前に", "⚠ Before disabling all 26 apps");
        EN_MAP.put("⚠ アンインストールの警告", "⚠ Uninstall warning");
        EN_MAP.put("⚠ 無効化の警告", "⚠ Disable warning");
        EN_MAP.put("「状態を確認」を押すと、相手のアプリ全部（同梱・ユーザー・システム）が一覧に出ます。検索ボックスで名前やパッケージ名から探せます。各アプリの無効化／有効化／アンインストールができます。システムアプリの無効化は危ないので、実行前に警告が出ます。", "Tap 'Check status' to list every app on the other device (bundled, user, system). Search by name or package name. Each app can be disabled, enabled or uninstalled. Disabling system apps is dangerous, so you get a warning first.");
        EN_MAP.put("このアプリにUSBアクセスを許可してください。許可後、もう一度ボタンを押してください。", "Grant USB access to this app, then press the button again.");
        EN_MAP.put("これは軽量版（同梱アプリなし）です。まとめてインストールするには、約66MBのフル版を上書きインストールしてください。接続・再起動・無効化／有効化は軽量版でも使用できます。", "This is the Lite version (no bundled apps). Bulk install needs the full version (about 66MB) installed over this one. Connect, reboot and disable/enable work in Lite too.");
        EN_MAP.put("それでもアンインストールする", "Uninstall anyway");
        EN_MAP.put("それでも無効化する", "Disable anyway");
        EN_MAP.put("に失敗：", " failed: ");
        EN_MAP.put("まとめてインストール終了。完了 ", "Bulk install finished. Done: ");
        EN_MAP.put("まとめて有効化", "Enable all");
        EN_MAP.put("まとめて無効化", "Disable all");
        EN_MAP.put("やめる", "Cancel");
        EN_MAP.put("をアンインストール", ": uninstall");
        EN_MAP.put("を実行中…", ": running...");
        EN_MAP.put("を復元", ": restore");
        EN_MAP.put("を有効化", ": enable");
        EN_MAP.put("を無効化", ": disable");
        EN_MAP.put("アプリのインストールができなくなります。", "You will no longer be able to install apps.");
        EN_MAP.put("アプリ一覧の取得に失敗：", "Failed to get the app list: ");
        EN_MAP.put("アンインストール", "Uninstall");
        EN_MAP.put("アンインストールする", "Uninstall");
        EN_MAP.put("アンインストールの確認", "Confirm uninstall");
        EN_MAP.put("インストールセッションを作れませんでした: ", "Could not create install session: ");
        EN_MAP.put("インストール確定に失敗: ", "Install commit failed: ");
        EN_MAP.put("キャンセル", "Cancel");
        EN_MAP.put("システム", "System");
        EN_MAP.put("ステータスバー・通知・ナビゲーションボタンが消えます。", "The status bar, notifications and navigation buttons will disappear.");
        EN_MAP.put("ダウンロードモード起動", "Reboot to Download Mode");
        EN_MAP.put("パッケージインストーラー", "Package Installer");
        EN_MAP.put("ファストブート起動", "Reboot to Fastboot");
        EN_MAP.put("プライベートDNSをオフに", "Private DNS off");
        EN_MAP.put("プライベートDNSを自動に", "Private DNS automatic");
        EN_MAP.put("プライベートDNS変更", "Change private DNS");
        EN_MAP.put("プライベートDNS確認", "Check private DNS");
        EN_MAP.put("ホーム画面の検索やアシスタントに影響します。", "Home screen search and the assistant will be affected.");
        EN_MAP.put("ホーム画面（ランチャー）です。別のランチャーが無いとホーム画面が無くなり、操作不能になる恐れがあります。", "This is the home screen (launcher). Without another launcher, the home screen disappears and the device may become unusable.");
        EN_MAP.put("ユーザー", "User");
        EN_MAP.put("リカバリー起動", "Reboot to Recovery");
        EN_MAP.put("レコーダー", "Recorder");
        EN_MAP.put("・", " / ");
        EN_MAP.put("・Google音声入力と読み上げも止まります\n", "- Google voice input and text-to-speech also stop\n");
        EN_MAP.put("・キーボード（Gboard／Androidキーボード）も止まります。別のキーボードを先に有効化しましたか？\n", "- Keyboards (Gboard / Android Keyboard) also stop. Have you enabled another keyboard first?\n");
        EN_MAP.put("・電話・メッセージ・Playストアなども使えなくなります\n\n", "- Phone, Messages, Play Store and more also stop working\n\n");
        EN_MAP.put("個 / 元々入ってた ", " / already installed: ");
        EN_MAP.put("個 / 対象外 ", " / skipped: ");
        EN_MAP.put("個", "");
        EN_MAP.put("個を全部無効化します（入っていないものは飛ばします）。有効化で戻せます。", " bundled apps will be disabled (missing ones are skipped). You can re-enable them.");
        EN_MAP.put("個を相手から全部アンインストールします（入っていないものは飛ばします）。同梱アプリなので、また入れ直せます。", " bundled apps will be uninstalled from the other device (missing ones are skipped). They are bundled, so you can reinstall them.");
        EN_MAP.put("個中 ", " of ");
        EN_MAP.put("個入ってます", " installed");
        EN_MAP.put("個目）", ")");
        EN_MAP.put("個）", ")");
        EN_MAP.put("個）。下の「相手のアプリ管理」から無効化・アンインストールできます。", "). You can disable or uninstall them under 'Manage apps' below.");
        EN_MAP.put("全部アンインストールする", "Uninstall all");
        EN_MAP.put("全部アンインストールの確認", "Confirm uninstall all");
        EN_MAP.put("全部無効化する", "Disable all");
        EN_MAP.put("全部無効化の確認", "Confirm disable all");
        EN_MAP.put("分割APKの書き込みに失敗: ", "Failed to write split APK: ");
        EN_MAP.put("別のAndroidをUSB(OTG)でつないで操作する版\n※軽量版 v0.2：同梱アプリなし（インストールはフル版で）", "Control another Android over USB (OTG)\nLite v0.2: no bundled apps (use the full version to install)");
        EN_MAP.put("別のAndroidをUSB(OTG)でつないで操作する版（v0.2）", "Control another Android over USB (OTG) (v0.2)");
        EN_MAP.put("削除済み（復元可）", "Removed (restorable)");
        EN_MAP.put("同梱", "Bundled");
        EN_MAP.put("同梱アプリ", "Bundled apps");
        EN_MAP.put("同梱アプリなし（軽量版）— インストールはフル版で", "No bundled apps (Lite) - use the full version to install");
        EN_MAP.put("同梱アプリをまとめて相手にインストール", "Install all bundled apps to the other device");
        EN_MAP.put("同梱アプリを全部まとめてアンインストール", "Uninstall all bundled apps");
        EN_MAP.put("同梱アプリを全部まとめて有効化", "Enable all bundled apps");
        EN_MAP.put("同梱アプリを全部まとめて無効化", "Disable all bundled apps");
        EN_MAP.put("同梱アプリ全部アンインストール", "Uninstall all bundled apps");
        EN_MAP.put("同梱アプリ全部有効化", "Enable all bundled apps");
        EN_MAP.put("同梱アプリ全部無効化", "Disable all bundled apps");
        EN_MAP.put("復元", "Restore");
        EN_MAP.put("戻すときは「26個を全部まとめて元に戻す（有効化）」を押してください。", "To undo, tap 'Re-enable all 26 Google apps'.");
        EN_MAP.put("接続OK：", "Connected: ");
        EN_MAP.put("接続に失敗：", "Connection failed: ");
        EN_MAP.put("文字入力（キーボード）ができなくなります。別のキーボードを先に有効化してからにしてください。", "Text input (keyboard) will stop working. Enable another keyboard first.");
        EN_MAP.put("時計", "Clock");
        EN_MAP.put("有効", "Enabled");
        EN_MAP.put("有効化", "Enable");
        EN_MAP.put("未インストール", "Not installed");
        EN_MAP.put("未接続です。相手とUSBで接続してからボタンを押してください。", "Not connected. Plug in the other device by USB, then tap a button.");
        EN_MAP.put("無効化", "Disable");
        EN_MAP.put("無効化する", "Disable");
        EN_MAP.put("無効化の確認", "Confirm disable");
        EN_MAP.put("無効化中", "Disabled");
        EN_MAP.put("相手が見つかりません。USBケーブルで接続されているか、相手のUSBデバッグがONか確認してください。", "Other device not found. Check the cable and make sure USB debugging is ON on the other device.");
        EN_MAP.put("相手に接続（情報を見る）", "Connect to other device (view info)");
        EN_MAP.put("相手のGoogleアプリ26個を全部まとめて元に戻す（有効化）", "Re-enable all 26 Google apps on the other device");
        EN_MAP.put("相手のGoogleアプリ26個を全部まとめて無効化", "Disable all 26 Google apps on the other device");
        EN_MAP.put("相手のGoogleアプリ26個を無効化します。\n\n", "This disables 26 Google apps on the other device.\n\n");
        EN_MAP.put("相手のアプリ一覧を取得しました（", "Got the app list from the other device (");
        EN_MAP.put("相手のアプリ一覧を取得中…", "Getting the app list from the other device...");
        EN_MAP.put("相手のインストール状態を確認", "Check install status on the other device");
        EN_MAP.put("相手のプライベートDNSを dns.adguard-dns.com に変更", "Set other device's private DNS to dns.adguard-dns.com");
        EN_MAP.put("相手のプライベートDNSをオフにする", "Turn off other device's private DNS");
        EN_MAP.put("相手のプライベートDNSを自動に戻す", "Set other device's private DNS to automatic");
        EN_MAP.put("相手のプライベートDNS設定を確認", "Check other device's private DNS setting");
        EN_MAP.put("相手のプライベートDNS（Android 9以降）を変更します。dns.adguard-dns.com は広告・トラッカーをブロックするAdGuard DNSです。", "Changes the other device's private DNS (Android 9+). dns.adguard-dns.com is AdGuard DNS: blocks ads and trackers.");
        EN_MAP.put("相手の情報", "Other device info");
        EN_MAP.put("相手の電源オフ", "Power off other device");
        EN_MAP.put("相手へのインストールに失敗：", "Install to the other device failed: ");
        EN_MAP.put("相手へのインストール：接続中…", "Install to other device: connecting...");
        EN_MAP.put("相手をダウンロードモードで起動（Samsung）", "Reboot other device to Download Mode (Samsung)");
        EN_MAP.put("相手をリカバリーモードで起動", "Reboot other device to Recovery");
        EN_MAP.put("相手を通常再起動", "Reboot other device normally");
        EN_MAP.put("終了。完了 ", "Finished. Done: ");
        EN_MAP.put("緊急情報", "Emergency info");
        EN_MAP.put("設定", "Settings");
        EN_MAP.put("設定画面が開けなくなります。", "The Settings screen will no longer open.");
        EN_MAP.put("通常再起動", "Normal reboot");
        EN_MAP.put("通話サービス", "Call services");
        EN_MAP.put("連絡先", "Contacts");
        EN_MAP.put("電卓", "Calculator");
        EN_MAP.put("電源オフ", "Power off");
        EN_MAP.put("電話", "Phone");
        EN_MAP.put("電話の発着信ができなくなります。", "You will not be able to make or receive calls.");
        EN_MAP.put("電話サービス", "Phone services");
        EN_MAP.put("電話（Samsung）", "Phone (Samsung)");
        EN_MAP.put("（", " (");
        EN_MAP.put("（「相手のインストール状態を確認」を押すと相手のアプリ一覧が出ます）", "(Tap 'Check install status' to list the other device's apps)");
        EN_MAP.put("（あと", " (");
        EN_MAP.put("（全部入ってます！）", "(All installed!)");
        EN_MAP.put("（出力なし）", "(no output)");
        EN_MAP.put("（相手に接続して「状態を確認」を押すと表示されます）", "(Connect to the other device and tap 'Check status')");
        EN_MAP.put("（絞り込みに合うアプリがありません）", "(No apps match the filter)");
        EN_MAP.put("） ", ") ");
        EN_MAP.put("）をアンインストールします。\n", ") will be uninstalled.\n");
        EN_MAP.put("）を無効化します。\n", ") will be disabled.\n");
        EN_MAP.put("／うち無効化中 ", " / disabled: ");
        EN_MAP.put("：インストール完了（", ": install complete (");
        EN_MAP.put("：コマンドを送りました（相手が再起動に入ったはず）。", ": command sent (the other device should be rebooting).");
        EN_MAP.put("：失敗しました", ": failed");
        EN_MAP.put("：完了", ": done");
        EN_MAP.put("：完了\n", ": done\n");
        EN_MAP.put("：完了（相手が再起動します）。", ": done (the other device will reboot).");
        EN_MAP.put("：実行中…", ": running...");
        EN_MAP.put("：接続中…", ": connecting...");
        EN_MAP.put("：相手にインストール中…", ": installing to the other device...");
        EN_MAP.put("：相手へ送信中…", ": sending to the other device...");
        EN_MAP.put("：送信中 ", ": sending ");
        EN_MAP.put("🔍 アプリを検索（名前・パッケージ名）", "🔍 Search apps (name / package)");
        EN_MAP.put("相手のAndroidが古いため入れられません（要Android ", "The other device's Android is too old for this app (needs Android ");
        EN_MAP.put("以降）", "+)");
    }
    static {
        EN_MAP.put("Gboard（Googleキーボード）", "Gboard (Google Keyboard)");
        EN_MAP.put("Androidキーボード", "Android Keyboard");
        EN_MAP.put("Google音声入力・読み上げ", "Google voice input / text-to-speech");
        EN_MAP.put("無効化されるアプリ（26個）：\n", "Apps that will be disabled (26):\n");
        EN_MAP.put("キーボードは無効化されるので実行する前にキーボードアプリをインストールしたほうがいいです\n", "Keyboards will be disabled, so install another keyboard app before running this.\n");
    }
    static String L(String jp) {
        if (!EN || jp == null) return jp;
        String en = EN_MAP.get(jp);
        return en != null ? en : jp;
    }

    private static final String ACTION_USB_PERMISSION = "app.recoveryboot.fastboot.usb.USB_PERMISSION";

    private static final String[] TARGET_PKGS = {
        "com.google.android.GoogleCamera",
        "com.google.android.calendar",
        "com.google.android.apps.docs",
        "com.google.android.apps.photos",
        "com.google.android.apps.maps",
        "com.google.android.apps.messaging",
        "com.google.android.apps.recorder",
        "com.google.android.apps.safetyhub",
        "com.google.android.deskclock",
        "com.google.android.apps.weather",
        "com.google.android.calculator",
        "com.google.android.dialer",
        "com.google.android.contacts",
        "com.android.chrome",
        "com.google.android.gm",
        "com.google.android.googlequicksearchbox",
        "com.google.android.videos",
        "com.google.android.apps.meetings",
        "com.google.android.apps.tachyon",
        "com.google.android.apps.tips",
        "com.android.vending",
        "com.google.android.youtube",
        "com.google.android.apps.youtube.music",
        "com.google.android.inputmethod.latin",
        "com.android.inputmethod.latin",
        "com.google.android.tts"
    };

    // 相手へインストールできる同梱アプリ {packageName, assetFile, label, minSdk}
    private static final String[][] BUNDLED = {
        {"com.aurora.store", "aurora.apk", "Aurora Store", "23"},
        {"org.fossify.gallery", "gallery.apk", "Fossify ギャラリー", "26"},
        {"org.fossify.filemanager", "filemanager.apk", "Fossify ファイル", "26"},
        {"org.fossify.voicerecorder", "voicerecorder.apk", "Fossify ボイスレコーダー", "26"},
        {"org.fossify.messages", "messages.apk", "Fossify メッセージ", "26"},
        {"org.fossify.notes", "notes.apk", "Fossify メモ", "26"},
        {"org.fossify.clock", "clock.apk", "Fossify 時計", "26"},
        {"org.fossify.contacts", "contacts.apk", "Fossify 連絡先", "26"},
        {"org.fossify.math", "calculator.apk", "Fossify 電卓", "26"},
        {"org.fossify.phone", "phone.apk", "Fossify 電話", "26"}
    };
    private TextView targetAppsStatus;
    // 相手のアプリ一覧（同梱・ユーザー・システム全部）と管理UI
    private static class AppInfo {
        String pkg; String label;
        boolean system; boolean installed; boolean disabled; boolean bundled; boolean known;
    }
    private final java.util.List<AppInfo> appList = new java.util.ArrayList<AppInfo>();
    private LinearLayout rowsContainer;
    private android.widget.EditText filterBox;

    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (ACTION_USB_PERMISSION.equals(intent.getAction())) {
                setStatus(L("USBの許可が下りました。もう一度ボタンを押すと接続します。"));
            }
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String langPref = getSharedPreferences("ui", MODE_PRIVATE).getString("lang", null);
        if (langPref != null) EN = "en".equals(langPref);
        client = new AdbUsbClient(this);
        try {
            if (Build.VERSION.SDK_INT >= 33) registerReceiver(usbReceiver, new IntentFilter(ACTION_USB_PERMISSION), Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(usbReceiver, new IntentFilter(ACTION_USB_PERMISSION));
        } catch (Exception ignored) { }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        root.setPadding(48, 64, 48, 48);

        final boolean hasBundled = hasBundledAssets();
        TextView title = new TextView(this);
        title.setText(hasBundled ? "DroidBridge" : L("DroidBridge（軽量版）"));
        title.setTextSize(24); title.setTextColor(Color.BLACK);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText(hasBundled ? L("別のAndroidをUSB(OTG)でつないで操作する版（v0.2）") : L("別のAndroidをUSB(OTG)でつないで操作する版\n※軽量版 v0.2：同梱アプリなし（インストールはフル版で）"));
        sub.setTextSize(14); sub.setTextColor(Color.DKGRAY);
        root.addView(sub);

        Button langBtn = new Button(this);
        langBtn.setText(EN ? "日本語に切り替え" : "Switch to English");
        langBtn.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
            EN = !EN;
            getSharedPreferences("ui", MODE_PRIVATE).edit().putString("lang", EN ? "en" : "ja").apply();
            recreate();
        } });
        root.addView(langBtn);

        status = new TextView(this);
        status.setTextSize(15); status.setTextColor(Color.DKGRAY);
        status.setPadding(0, 24, 0, 32);
        root.addView(status);

        addBtn(root, L("相手に接続（情報を見る）"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("getprop ro.product.manufacturer; getprop ro.product.model; getprop ro.build.version.release; getprop ro.serialno", L("相手の情報"), false);
        } });
        Button fastboot = addBtn(root, L("▶ 相手をファストブート画面で起動"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("reboot bootloader", L("ファストブート起動"), true);
        } });
        fastboot.setTextSize(19);
        addBtn(root, L("相手をリカバリーモードで起動"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("reboot recovery", L("リカバリー起動"), true);
        } });
        addBtn(root, L("相手をダウンロードモードで起動（Samsung）"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("reboot download", L("ダウンロードモード起動"), true);
        } });
        addBtn(root, L("相手を通常再起動"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("reboot", L("通常再起動"), true);
        } });
        addBtn(root, L("相手の電源オフ"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("reboot -p", L("電源オフ"), true);
        } });
        addBtn(root, L("相手のGoogleアプリ26個を全部まとめて無効化"), new View.OnClickListener() { @Override public void onClick(View v) {
            confirmBulkDisable();
        } });
        addBtn(root, L("相手のGoogleアプリ26個を全部まとめて元に戻す（有効化）"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd(buildPmCmd(false), L("まとめて有効化"), false);
        } });

        TextView dnsTitle = new TextView(this);
        dnsTitle.setText(L("\nプライベートDNSを変更"));
        dnsTitle.setTextSize(20); dnsTitle.setTextColor(Color.BLACK);
        root.addView(dnsTitle);

        TextView dnsNote = new TextView(this);
        dnsNote.setText(L("相手のプライベートDNS（Android 9以降）を変更します。dns.adguard-dns.com は広告・トラッカーをブロックするAdGuard DNSです。"));
        dnsNote.setTextSize(13); dnsNote.setTextColor(Color.DKGRAY);
        root.addView(dnsNote);

        addBtn(root, L("相手のプライベートDNSを dns.adguard-dns.com に変更"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("settings put global private_dns_specifier dns.adguard-dns.com; settings put global private_dns_mode hostname; echo mode=$(settings get global private_dns_mode); echo specifier=$(settings get global private_dns_specifier)", L("プライベートDNS変更"), false);
        } });
        addBtn(root, L("相手のプライベートDNS設定を確認"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("echo mode=$(settings get global private_dns_mode); echo specifier=$(settings get global private_dns_specifier)", L("プライベートDNS確認"), false);
        } });
        addBtn(root, L("相手のプライベートDNSを自動に戻す"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("settings put global private_dns_mode opportunistic; echo mode=$(settings get global private_dns_mode); echo specifier=$(settings get global private_dns_specifier)", L("プライベートDNSを自動に"), false);
        } });
        addBtn(root, L("相手のプライベートDNSをオフにする"), new View.OnClickListener() { @Override public void onClick(View v) {
            runCmd("settings put global private_dns_mode off; echo mode=$(settings get global private_dns_mode); echo specifier=$(settings get global private_dns_specifier)", L("プライベートDNSをオフに"), false);
        } });

        TextView instTitle = new TextView(this);
        instTitle.setText(L("\n相手へのアプリインストール"));
        instTitle.setTextSize(20); instTitle.setTextColor(Color.BLACK);
        root.addView(instTitle);

        targetAppsStatus = new TextView(this);
        targetAppsStatus.setTextSize(14); targetAppsStatus.setTextColor(Color.DKGRAY);
        targetAppsStatus.setPadding(0, 12, 0, 16);
        targetAppsStatus.setText(L("（相手に接続して「状態を確認」を押すと表示されます）"));
        root.addView(targetAppsStatus);

        addBtn(root, L("相手のインストール状態を確認"), new View.OnClickListener() { @Override public void onClick(View v) {
            refreshTargetApps();
        } });
        addBtn(root, hasBundled ? L("同梱アプリをまとめて相手にインストール") : L("同梱アプリなし（軽量版）— インストールはフル版で"), new View.OnClickListener() { @Override public void onClick(View v) {
            installBundledToTarget();
        } });

        TextView licNote = new TextView(this);
        licNote.setText(L("\n同梱アプリについて：\n同梱アプリはすべて無改変のオープンソースで、GNU GPLv3で配布されています。ライセンス全文: https://www.gnu.org/licenses/gpl-3.0.html\n・Aurora Store 4.8.6 (GPL-3.0-or-later) ソース: https://gitlab.com/AuroraOSS/AuroraStore\n・Fossify系9アプリ (GPL-3.0-only) ソース: https://github.com/FossifyOrg\n　Gallery 1.14.3 / File Manager 1.6.5 / Voice Recorder 1.7.5 / Messages 1.10.3 / Notes 1.7.0 / Clock 1.6.0 / Contacts 1.6.0 / Calculator 1.4.0 / Phone 1.11.1\n各アプリの著作権はそれぞれの開発者に帰属します。本アプリは各プロジェクトの公式配布物ではありません。"));
        licNote.setTextSize(13); licNote.setTextColor(Color.DKGRAY);
        root.addView(licNote);

        TextView note = new TextView(this);
        note.setText(L("\n使い方：\n1. 相手のAndroidで開発者向けオプション→「USBデバッグ」をON\n2. このスマホと相手をUSBケーブル（OTG）で接続\n3. このアプリのUSBアクセス許可と、相手画面に出る「USBデバッグを許可しますか？」の両方を許可\n4. ボタンを押して操作します。再起動系は押すとすぐに実行されます\n\n注意：相手がGalaxyの場合は一般的なFastboot画面がなく、「ファストブート画面で起動」はSamsungのダウンロードモード画面になります。相手を再起動するとUSB接続は切れるので、次に操作するときは再接続してください。\n\n対応バージョン：操作する側はAndroid 4.1以降（USBホスト対応機種）。同梱アプリは相手側にAurora StoreがAndroid 6以降、Fossify系がAndroid 8以降必要で、相手がそれより古い場合はそのアプリだけ飛ばします。"));
        note.setTextSize(13); note.setTextColor(Color.DKGRAY);
        root.addView(note);

        ScrollView sv = new ScrollView(this); sv.addView(root);
        setContentView(sv);
        renderRows();
        setStatus(L("未接続です。相手とUSBで接続してからボタンを押してください。"));
    }

    private Button addBtn(LinearLayout root, String text, View.OnClickListener l) {
        Button btn = new Button(this);
        btn.setText(text); btn.setTextSize(16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 12, 0, 12);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(l);
        root.addView(btn);
        return btn;
    }

    private String bulkTargetList() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TARGET_PKGS.length; i++) {
            sb.append(i + 1).append(". ").append(L(knownLabel(TARGET_PKGS[i])));
            if (i < TARGET_PKGS.length - 1) sb.append("\n");
        }
        return sb.toString();
    }

    private void confirmBulkDisable() {
        new AlertDialog.Builder(this)
            .setTitle(L("⚠ 26個まとめて無効化する前に"))
            .setMessage(L("相手のGoogleアプリ26個を無効化します。\n\n")
                + L("キーボードは無効化されるので実行する前にキーボードアプリをインストールしたほうがいいです\n")
                + L("・キーボード（Gboard／Androidキーボード）も止まります。別のキーボードを先に有効化しましたか？\n")
                + L("・Google音声入力と読み上げも止まります\n")
                + L("・電話・メッセージ・Playストアなども使えなくなります\n\n")
                + L("戻すときは「26個を全部まとめて元に戻す（有効化）」を押してください。")
                + "\n\n" + L("無効化されるアプリ（26個）：\n") + bulkTargetList())
            .setNegativeButton(L("やめる"), null)
            .setPositiveButton(L("無効化する"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    runCmd(buildPmCmd(true), L("まとめて無効化"), false);
                }
            })
            .show();
    }

    private String buildPmCmd(boolean disable) {
        StringBuilder sb = new StringBuilder();
        for (String pkg : TARGET_PKGS) {
            if (sb.length() > 0) sb.append("; ");
            if (disable) sb.append("pm disable-user --user 0 ").append(pkg);
            else sb.append("pm enable ").append(pkg);
        }
        return sb.toString();
    }

    private void setStatus(final String s) {
        runOnUiThread(new Runnable() { @Override public void run() { if (status != null) status.setText(s); } });
    }

    // 未接続なら接続する。成功でnull、失敗なら理由を返す（バックグラウンド専用）
    private String ensureConnected() {
        if (client.isConnected()) return null;
        try {
            UsbDevice d = client.findAdbDevice();
            if (d == null) return L("相手が見つかりません。USBケーブルで接続されているか、相手のUSBデバッグがONか確認してください。");
            if (!client.hasPermission(d)) {
                UsbPermReceiver.callback = new Runnable() { @Override public void run() {
                    setStatus(L("USBの許可が下りました。もう一度ボタンを押すと接続します。"));
                } };
                Intent permIntent = new Intent(ACTION_USB_PERMISSION);
                permIntent.setClassName(getPackageName(), "app.recoveryboot.fastboot.UsbPermReceiver");
                PendingIntent pi = PendingIntent.getBroadcast(MainActivity.this, 0,
                    permIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
                client.requestPermission(d, pi);
                return L("このアプリにUSBアクセスを許可してください。許可後、もう一度ボタンを押してください。");
            }
            client.connect(d);
            return null;
        } catch (Exception e) {
            client.closeQuietly();
            return L("接続に失敗：") + e.getMessage();
        }
    }

    // 接続（未接続なら）→コマンド実行、をバックグラウンドで行う
    private void runCmd(final String cmd, final String label, final boolean rebootLike) {
        setStatus(label + L("：接続中…"));
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String err = ensureConnected();
                    if (err != null) { setStatus(err); return; }
                    setStatus(L("接続OK：") + client.getDeviceBanner() + "\n" + label + L("を実行中…"));
                    String out;
                    try {
                        out = client.shell(cmd);
                    } catch (Exception e) {
                        if (rebootLike) {
                            client.closeQuietly();
                            setStatus(label + L("：コマンドを送りました（相手が再起動に入ったはず）。"));
                            return;
                        }
                        throw e;
                    }
                    if (rebootLike) {
                        client.closeQuietly();
                        setStatus(label + L("：完了（相手が再起動します）。"));
                    } else {
                        setStatus(label + L("：完了\n") + (out == null || out.trim().length() == 0 ? L("（出力なし）") : out.trim()));
                    }
                } catch (Exception e) {
                    client.closeQuietly();
                    setStatus(label + L("に失敗：") + e.getMessage());
                }
            }
        }).start();
    }

    // ---- 相手への同梱アプリインストール ----
    private boolean targetHas(String pkg) throws Exception {
        String out = client.shell("pm list packages " + pkg);
        return out != null && out.contains("package:" + pkg);
    }

    // ---- 相手のアプリ一覧取得と管理（同梱・ユーザー・システム全部） ----
    private static final java.util.Map<String, String> KNOWN_LABELS = new java.util.HashMap<String, String>();
    static {
        for (String[] c : BUNDLED) KNOWN_LABELS.put(c[0], c[2]);
        KNOWN_LABELS.put("com.google.android.GoogleCamera", "Google カメラ");
        KNOWN_LABELS.put("com.google.android.calendar", "Google カレンダー");
        KNOWN_LABELS.put("com.google.android.apps.docs", "Google ドライブ");
        KNOWN_LABELS.put("com.google.android.apps.photos", "Google フォト");
        KNOWN_LABELS.put("com.google.android.apps.maps", "Google マップ");
        KNOWN_LABELS.put("com.google.android.apps.messaging", "Google メッセージ");
        KNOWN_LABELS.put("com.google.android.apps.recorder", "レコーダー");
        KNOWN_LABELS.put("com.google.android.apps.safetyhub", "緊急情報");
        KNOWN_LABELS.put("com.google.android.deskclock", "時計");
        KNOWN_LABELS.put("com.google.android.apps.weather", "Pixel 天気");
        KNOWN_LABELS.put("com.google.android.calculator", "電卓");
        KNOWN_LABELS.put("com.google.android.dialer", "電話");
        KNOWN_LABELS.put("com.google.android.contacts", "連絡先");
        KNOWN_LABELS.put("com.android.chrome", "Chrome");
        KNOWN_LABELS.put("com.google.android.gm", "Gmail");
        KNOWN_LABELS.put("com.google.android.googlequicksearchbox", "Google");
        KNOWN_LABELS.put("com.google.android.videos", "Google TV");
        KNOWN_LABELS.put("com.google.android.apps.meetings", "Meet");
        KNOWN_LABELS.put("com.google.android.apps.tachyon", "Meet");
        KNOWN_LABELS.put("com.google.android.apps.tips", "My Pixel");
        KNOWN_LABELS.put("com.android.vending", "Play ストア");
        KNOWN_LABELS.put("com.google.android.youtube", "YouTube");
        KNOWN_LABELS.put("com.google.android.apps.youtube.music", "YouTube Music");
        KNOWN_LABELS.put("com.google.android.inputmethod.latin", "Gboard（Googleキーボード）");
        KNOWN_LABELS.put("com.android.inputmethod.latin", "Androidキーボード");
        KNOWN_LABELS.put("com.google.android.tts", "Google音声入力・読み上げ");
        KNOWN_LABELS.put("android", "Android システム");
        KNOWN_LABELS.put("com.android.systemui", "System UI");
        KNOWN_LABELS.put("com.android.settings", "設定");
        KNOWN_LABELS.put("com.google.android.gms", "Google Play 開発者サービス");
        KNOWN_LABELS.put("com.android.shell", "Shell");
        KNOWN_LABELS.put("com.android.packageinstaller", "パッケージインストーラー");
        KNOWN_LABELS.put("com.google.android.packageinstaller", "パッケージインストーラー");
        KNOWN_LABELS.put("com.sec.android.app.launcher", "One UI ホーム");
        KNOWN_LABELS.put("com.google.android.apps.nexuslauncher", "Pixel Launcher");
        KNOWN_LABELS.put("com.android.phone", "電話サービス");
        KNOWN_LABELS.put("com.android.server.telecom", "通話サービス");
        KNOWN_LABELS.put("com.samsung.android.dialer", "電話（Samsung）");
        KNOWN_LABELS.put("com.android.bluetooth", "Bluetooth");
        KNOWN_LABELS.put("com.android.nfc", "NFC");
    }

    private String knownLabel(String pkg) {
        String l = KNOWN_LABELS.get(pkg);
        return l != null ? l : pkg;
    }

    private int bundledIndex(String pkg) {
        for (int i = 0; i < BUNDLED.length; i++) if (BUNDLED[i][0].equals(pkg)) return i;
        return BUNDLED.length;
    }

    // 無効化すると特に危ないアプリへの忠告。該当なしはnull
    private String dangerNote(String pkg) {
        if (pkg.equals("android")) return L("Androidの土台そのものです。無効化すると相手がまともに動かなくなります。");
        if (pkg.equals("com.android.systemui")) return L("ステータスバー・通知・ナビゲーションボタンが消えます。");
        if (pkg.equals("com.android.settings")) return L("設定画面が開けなくなります。");
        if (pkg.equals("com.android.shell")) return L("USBデバッグ経由の操作ができなくなり、このアプリから元に戻せなくなる恐れがあります。");
        if (pkg.equals("com.google.android.gms")) return L("Google系アプリが軒並み動かなくなります。");
        if (pkg.equals("com.android.vending")) return L("Playストアが使えなくなります。");
        if (pkg.equals("com.android.phone") || pkg.equals("com.android.server.telecom")
                || pkg.equals("com.google.android.dialer") || pkg.equals("com.samsung.android.dialer"))
            return L("電話の発着信ができなくなります。");
        if (pkg.equals("com.android.packageinstaller") || pkg.equals("com.google.android.packageinstaller"))
            return L("アプリのインストールができなくなります。");
        if (pkg.equals("com.microsoft.launcher") || pkg.equals("com.sec.android.app.launcher")
                || pkg.equals("com.google.android.apps.nexuslauncher"))
            return L("ホーム画面（ランチャー）です。別のランチャーが無いとホーム画面が無くなり、操作不能になる恐れがあります。");
        if (pkg.equals("com.android.inputmethod.latin") || pkg.equals("com.samsung.android.honeyboard")
                || pkg.equals("com.google.android.inputmethod.latin"))
            return L("文字入力（キーボード）ができなくなります。別のキーボードを先に有効化してからにしてください。");
        if (pkg.equals("com.google.android.tts")) return L("Google音声入力と読み上げが使えなくなります。");
        if (pkg.equals("com.android.providers.telephony")) return L("SMSまわりが壊れる恐れがあります。");
        if (pkg.equals("com.android.bluetooth")) return L("Bluetoothが使えなくなります。");
        if (pkg.equals("com.google.android.googlequicksearchbox")) return L("ホーム画面の検索やアシスタントに影響します。");
        return null;
    }

    // 相手のアプリ全部の状態を取得してappListに入れる（バックグラウンド専用）
    private void fetchApps() throws Exception {
        String out = client.shell("pm list packages -f; echo ===SYS===; pm list packages -s; echo ===DIS===; pm list packages -d; echo ===ALL===; pm list packages -u");
        java.util.Set<String> installed = new java.util.HashSet<String>();
        java.util.Set<String> system = new java.util.HashSet<String>();
        java.util.Set<String> disabled = new java.util.HashSet<String>();
        java.util.Set<String> all = new java.util.HashSet<String>();
        int section = 0;
        for (String line : (out == null ? "" : out).split("\n")) {
            line = line.trim();
            if (line.equals("===SYS===")) { section = 1; continue; }
            if (line.equals("===DIS===")) { section = 2; continue; }
            if (line.equals("===ALL===")) { section = 3; continue; }
            if (!line.startsWith("package:")) continue;
            String rest = line.substring("package:".length());
            int eq = rest.lastIndexOf('=');
            String pkg = (eq >= 0 ? rest.substring(eq + 1) : rest).trim();
            if (pkg.length() == 0) continue;
            if (section == 0) installed.add(pkg);
            else if (section == 1) system.add(pkg);
            else if (section == 2) disabled.add(pkg);
            else all.add(pkg);
        }
        all.addAll(installed);
        java.util.Set<String> bundledPkgs = new java.util.HashSet<String>();
        for (String[] c : BUNDLED) bundledPkgs.add(c[0]);
        java.util.List<AppInfo> list = new java.util.ArrayList<AppInfo>();
        for (String pkg : all) {
            AppInfo ai = new AppInfo();
            ai.pkg = pkg;
            ai.label = knownLabel(pkg);
            ai.system = system.contains(pkg);
            ai.installed = installed.contains(pkg);
            ai.disabled = disabled.contains(pkg);
            ai.bundled = bundledPkgs.contains(pkg);
            ai.known = true;
            list.add(ai);
        }
        // まだ入っていない同梱アプリも行として出す
        for (String[] c : BUNDLED) {
            if (!all.contains(c[0])) {
                AppInfo ai = new AppInfo();
                ai.pkg = c[0]; ai.label = c[2]; ai.bundled = true;
                ai.known = false; ai.installed = false; ai.system = false; ai.disabled = false;
                list.add(ai);
            }
        }
        java.util.Collections.sort(list, new java.util.Comparator<AppInfo>() {
            @Override public int compare(AppInfo a, AppInfo b) {
                int ga = a.bundled ? 0 : (a.system ? 2 : 1);
                int gb = b.bundled ? 0 : (b.system ? 2 : 1);
                if (ga != gb) return ga - gb;
                if (ga == 0) return bundledIndex(a.pkg) - bundledIndex(b.pkg);
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        synchronized (appList) { appList.clear(); appList.addAll(list); }
    }

    private void updateSummary() {
        int in = 0, dis = 0;
        synchronized (appList) {
            for (AppInfo ai : appList) if (ai.bundled && ai.installed) { in++; if (ai.disabled) dis++; }
        }
        final String s = L("同梱") + BUNDLED.length + L("個中 ") + in + L("個入ってます")
            + (in == BUNDLED.length ? L("（全部入ってます！）") : L("（あと") + (BUNDLED.length - in) + L("個）"))
            + (dis > 0 ? L("／うち無効化中 ") + dis + L("個") : "");
        runOnUiThread(new Runnable() { @Override public void run() {
            if (targetAppsStatus != null) targetAppsStatus.setText(s);
            renderRows();
        } });
    }

    private void renderRows() {
        if (rowsContainer == null) return;
        if (rowsContainer == null) return;
        rowsContainer.removeAllViews();
        String q = filterBox == null ? "" : filterBox.getText().toString().trim().toLowerCase();
        java.util.List<AppInfo> snapshot;
        synchronized (appList) { snapshot = new java.util.ArrayList<AppInfo>(appList); }
        if (snapshot.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText(L("（「相手のインストール状態を確認」を押すと相手のアプリ一覧が出ます）"));
            tv.setTextSize(13); tv.setTextColor(Color.DKGRAY);
            rowsContainer.addView(tv);
            return;
        }
        int lastGroup = -1, shown = 0;
        for (final AppInfo ai : snapshot) {
            if (q.length() > 0 && !ai.label.toLowerCase().contains(q) && !ai.pkg.toLowerCase().contains(q)) continue;
            int g = ai.bundled ? 0 : (ai.system ? 2 : 1);
            if (g != lastGroup) {
                lastGroup = g;
                TextView h = new TextView(this);
                h.setText(g == 0 ? L("\n同梱アプリ") : g == 1 ? L("\nユーザーアプリ") : L("\nシステムアプリ"));
                h.setTextSize(16); h.setTextColor(Color.BLACK);
                rowsContainer.addView(h);
            }
            shown++;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 8, 0, 8);
            TextView tv = new TextView(this);
            String state = !ai.known ? L("未インストール") : !ai.installed ? L("削除済み（復元可）")
                : ai.disabled ? L("無効化中") : L("有効");
            tv.setText(L(ai.label) + "\n" + ai.pkg + "\n" + (ai.system ? L("システム") : L("ユーザー")) + L("・") + state);
            tv.setTextSize(13);
            tv.setTextColor(ai.disabled || !ai.installed ? Color.GRAY : Color.BLACK);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(tv);
            Button toggle = new Button(this);
            toggle.setText(ai.disabled ? L("有効化") : L("無効化"));
            toggle.setTextSize(12);
            toggle.setEnabled(ai.installed);
            toggle.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                if (ai.disabled) doEnable(ai); else confirmDisable(ai);
            } });
            row.addView(toggle);
            Button un = new Button(this);
            un.setText(ai.known && !ai.installed ? L("復元") : L("アンインストール"));
            un.setTextSize(12);
            un.setEnabled(ai.known);
            un.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) {
                if (!ai.installed) doRestore(ai); else confirmUninstall(ai);
            } });
            row.addView(un);
            rowsContainer.addView(row);
        }
        if (shown == 0) {
            TextView tv = new TextView(this);
            tv.setText(L("（絞り込みに合うアプリがありません）"));
            tv.setTextSize(13); tv.setTextColor(Color.DKGRAY);
            rowsContainer.addView(tv);
        }
    }

    private void refreshTargetApps() {
        setStatus(L("相手のアプリ一覧を取得中…"));
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String err = ensureConnected();
                    if (err != null) { setStatus(err); return; }
                    fetchApps();
                    updateSummary();
                    int total;
                    synchronized (appList) { total = appList.size(); }
                    setStatus(L("相手のアプリ一覧を取得しました（") + total + L("個）。下の「相手のアプリ管理」から無効化・アンインストールできます。"));
                } catch (Exception e) {
                    client.closeQuietly();
                    setStatus(L("アプリ一覧の取得に失敗：") + e.getMessage());
                }
            }
        }).start();
    }

    // 1アプリへの操作を実行して一覧を取り直す
    private void runAppAction(final String label, final String cmd, final String okCheck) {
        runAppAction(label, cmd, okCheck, null);
    }

    private void runAppAction(final String label, final String cmd, final String okCheck, final Runnable onSuccess) {
        setStatus(label + L("：実行中…"));
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String err = ensureConnected();
                    if (err != null) { setStatus(err); return; }
                    String out = client.shell(cmd);
                    boolean ok = okCheck == null || (out != null && out.contains(okCheck));
                    if (ok && onSuccess != null) onSuccess.run();
                    fetchApps();
                    updateSummary();
                    setStatus(label + (ok ? L("：完了") : L("：失敗しました"))
                        + (out == null || out.trim().length() == 0 ? "" : "\n" + out.trim()));
                } catch (Exception e) {
                    client.closeQuietly();
                    setStatus(label + L("に失敗：") + e.getMessage());
                }
            }
        }).start();
    }

    private void doEnable(AppInfo ai) {
        runAppAction(L(ai.label) + L("を有効化"), "pm enable " + ai.pkg, "new state: enabled");
    }

    private void doRestore(AppInfo ai) {
        runAppAction(L(ai.label) + L("を復元"), "cmd package install-existing " + ai.pkg + "; pm enable " + ai.pkg, "installed for user");
    }

    private void confirmDisable(final AppInfo ai) {
        String danger = dangerNote(ai.pkg);
        StringBuilder msg = new StringBuilder();
        msg.append(L(ai.label)).append("（").append(ai.pkg).append(L("）を無効化します。\n"));
        if (danger != null) msg.append("\n⚠ ").append(danger).append("\n");
        if (ai.system) msg.append(L("\nシステムアプリです。無効化すると相手の動作が不安定になったり、起動しなくなったりする恐れがあります。有効化で戻せますが、相手が起動しない場合はこのアプリからも戻せません。"));
        else msg.append(L("\n無効化すると相手でこのアプリが使えなくなります（有効化で戻せます）。"));
        boolean scary = ai.system || danger != null;
        new AlertDialog.Builder(this)
            .setTitle(scary ? L("⚠ 無効化の警告") : L("無効化の確認"))
            .setMessage(msg.toString())
            .setNegativeButton(L("キャンセル"), null)
            .setPositiveButton(scary ? L("それでも無効化する") : L("無効化する"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    runAppAction(L(ai.label) + L("を無効化"), "pm disable-user --user 0 " + ai.pkg, "new state: disabled");
                }
            })
            .show();
    }

    private void confirmUninstall(final AppInfo ai) {
        String danger = dangerNote(ai.pkg);
        StringBuilder msg = new StringBuilder();
        msg.append(L(ai.label)).append("（").append(ai.pkg).append(L("）をアンインストールします。\n"));
        if (danger != null) msg.append("\n⚠ ").append(danger).append("\n");
        if (ai.system) msg.append(L("\nシステムアプリをこのユーザーから削除します。アプリ自体は残るので、このアプリの「復元」で戻せますが、相手の動作に影響する恐れがあります。"));
        else if (ai.bundled) msg.append(L("\n相手から消えます（データも消えます）。同梱アプリなので、また入れ直せます。"));
        else msg.append(L("\n相手から完全に消えます（データも消えます）。"));
        boolean scary = ai.system || danger != null;
        new AlertDialog.Builder(this)
            .setTitle(scary ? L("⚠ アンインストールの警告") : L("アンインストールの確認"))
            .setMessage(msg.toString())
            .setNegativeButton(L("キャンセル"), null)
            .setPositiveButton(scary ? L("それでもアンインストールする") : L("アンインストールする"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) {
                    runAppAction(L(ai.label) + L("をアンインストール"),
                        ai.system ? "pm uninstall --user 0 " + ai.pkg : "pm uninstall " + ai.pkg, "Success");
                }
            })
            .show();
    }

    private void confirmBulkBundled(final String mode) {
        boolean un = mode.equals("uninstall");
        new AlertDialog.Builder(this)
            .setTitle(un ? L("全部アンインストールの確認") : L("全部無効化の確認"))
            .setMessage(un
                ? L("同梱アプリ") + BUNDLED.length + L("個を相手から全部アンインストールします（入っていないものは飛ばします）。同梱アプリなので、また入れ直せます。")
                : L("同梱アプリ") + BUNDLED.length + L("個を全部無効化します（入っていないものは飛ばします）。有効化で戻せます。"))
            .setNegativeButton(L("キャンセル"), null)
            .setPositiveButton(un ? L("全部アンインストールする") : L("全部無効化する"), new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface d, int w) { bulkBundled(mode); }
            })
            .show();
    }

    private void bulkBundled(final String mode) {
        final String label = mode.equals("uninstall") ? L("同梱アプリ全部アンインストール")
            : mode.equals("disable") ? L("同梱アプリ全部無効化") : L("同梱アプリ全部有効化");
        setStatus(label + L("：実行中…"));
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String err = ensureConnected();
                    if (err != null) { setStatus(err); return; }
                    fetchApps();
                    int done = 0, skipped = 0;
                    StringBuilder failed = new StringBuilder();
                    java.util.List<AppInfo> snapshot;
                    synchronized (appList) { snapshot = new java.util.ArrayList<AppInfo>(appList); }
                    for (AppInfo ai : snapshot) {
                        if (!ai.bundled) continue;
                        if (!ai.installed) { skipped++; continue; }
                        String cmd, okCheck;
                        if (mode.equals("uninstall")) {
                            cmd = ai.system ? "pm uninstall --user 0 " + ai.pkg : "pm uninstall " + ai.pkg;
                            okCheck = "Success";
                        } else if (mode.equals("disable")) {
                            if (ai.disabled) { skipped++; continue; }
                            cmd = "pm disable-user --user 0 " + ai.pkg;
                            okCheck = "new state: disabled";
                        } else {
                            if (!ai.disabled) { skipped++; continue; }
                            cmd = "pm enable " + ai.pkg;
                            okCheck = "new state: enabled";
                        }
                        String out = client.shell(cmd);
                        if (out != null && out.contains(okCheck)) done++;
                        else failed.append(L(ai.label)).append("（").append(out == null ? "" : out.trim()).append("） ");
                    }
                    fetchApps();
                    updateSummary();
                    setStatus(label + L("終了。完了 ") + done + L("個 / 対象外 ") + skipped + L("個")
                        + (failed.length() > 0 ? L("\n失敗：") + failed.toString() : ""));
                } catch (Exception e) {
                    client.closeQuietly();
                    setStatus(label + L("に失敗：") + e.getMessage());
                }
            }
        }).start();
    }

    private java.io.File copyStreamToCache(java.io.InputStream in, String name) throws Exception {
        java.io.File f = new java.io.File(getCacheDir(), name);
        java.io.FileOutputStream out = new java.io.FileOutputStream(f);
        byte[] buf = new byte[65536]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        out.close(); // 入力は閉じない（XAPKのZipInputStreamを途中で閉じると次の分割APKが読めなくなる）
        return f;
    }

    private void pushToTarget(java.io.File f, final String label) throws Exception {
        final long total = f.length();
        java.io.FileInputStream in = new java.io.FileInputStream(f);
        final int[] lastPct = { -1 };
        client.pushFile(in, total, "/data/local/tmp/" + f.getName(), new AdbUsbClient.PushProgress() {
            @Override public void onProgress(long sent, long tot) {
                int pct = tot > 0 ? (int) (sent * 100 / tot) : 0;
                if (pct != lastPct[0] && pct % 10 == 0) { lastPct[0] = pct; setStatus(label + L("：送信中 ") + pct + "%"); }
            }
        });
        in.close();
    }

    private String densityBucket(String wmOut) {
        int dpi = 440;
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(wmOut == null ? "" : wmOut);
            if (m.find()) dpi = Integer.parseInt(m.group(1));
        } catch (Exception ignored) { }
        return dpi <= 120 ? "ldpi" : dpi <= 160 ? "mdpi" : dpi <= 240 ? "hdpi" : dpi <= 320 ? "xhdpi" : dpi <= 480 ? "xxhdpi" : "xxxhdpi";
    }

    private static String androidVersionName(int sdk) {
        if (sdk >= 26) return "8";
        if (sdk >= 24) return "7";
        if (sdk >= 23) return "6";
        if (sdk >= 21) return "5";
        return "" + sdk;
    }

    private boolean hasBundledAssets() {
        try {
            String[] names = getAssets().list("");
            if (names != null) for (String n : names) if ("aurora.apk".equals(n)) return true;
        } catch (Exception ignored) { }
        return false;
    }

    private void installBundledToTarget() {
        if (!hasBundledAssets()) {
            setStatus(L("これは軽量版（同梱アプリなし）です。まとめてインストールするには、約66MBのフル版を上書きインストールしてください。接続・再起動・無効化／有効化は軽量版でも使用できます。"));
            return;
        }
        setStatus(L("相手へのインストール：接続中…"));
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String err = ensureConnected();
                    if (err != null) { setStatus(err); return; }
                    int targetSdk = 0;
                    try { targetSdk = Integer.parseInt(client.shell("getprop ro.build.version.sdk").trim()); } catch (Exception ignored) { }
                    String abi = client.shell("getprop ro.product.cpu.abi").trim().replace('-', '_');
                    if (abi.length() == 0) abi = "arm64_v8a";
                    String density = densityBucket(client.shell("wm density"));
                    String locale = client.shell("getprop persist.sys.locale").trim();
                    String lang = locale.length() >= 2 ? locale.substring(0, 2) : "ja";
                    int done = 0, skipped = 0;
                    StringBuilder failed = new StringBuilder();
                    for (String[] c : BUNDLED) {
                        String pkg = c[0], asset = c[1], label = c[2];
                        try {
                            if (targetHas(pkg)) { skipped++; continue; }
                            int needSdk = c.length > 3 ? Integer.parseInt(c[3]) : 0;
                            if (targetSdk > 0 && targetSdk < needSdk) {
                                skipped++;
                                failed.append(label).append("（").append(L("相手のAndroidが古いため入れられません（要Android "))
                                    .append(androidVersionName(needSdk)).append(L("以降）")).append("） ");
                                continue;
                            }
                            setStatus(label + L("：相手へ送信中…"));
                            if (asset.endsWith(".xapk")) {
                                // XAPK: 相手の機種に合う分割APKだけ抜き出してセッションインストール
                                java.util.List<java.io.File> files = new java.util.ArrayList<java.io.File>();
                                java.util.zip.ZipInputStream zin = new java.util.zip.ZipInputStream(getAssets().open(asset));
                                java.util.zip.ZipEntry entry;
                                while ((entry = zin.getNextEntry()) != null) {
                                    String en = entry.getName();
                                    if (!en.toLowerCase().endsWith(".apk")) continue;
                                    String base = en.substring(en.lastIndexOf('/') + 1);
                                    if (base.startsWith("config.") && base.endsWith(".apk")) {
                                        String mid = base.substring(7, base.length() - 4);
                                        boolean isAbi = mid.equals("arm64_v8a") || mid.equals("armeabi_v7a") || mid.equals("x86_64") || mid.equals("x86") || mid.equals("armeabi");
                                        boolean isDensity = mid.equals("ldpi") || mid.equals("mdpi") || mid.equals("hdpi") || mid.equals("xhdpi") || mid.equals("xxhdpi") || mid.equals("xxxhdpi") || mid.equals("tvdpi");
                                        boolean isLang = mid.length() <= 3 && !isAbi && !isDensity;
                                        if (isAbi && !mid.equals(abi)) continue;
                                        if (isDensity && !mid.equals(density)) continue;
                                        if (isLang && !mid.equals(lang) && !mid.equals("en")) continue;
                                    }
                                    files.add(copyStreamToCache(zin, "bundle_" + base));
                                }
                                zin.close();
                                if (files.isEmpty()) throw new Exception(L("XAPK内にAPKがありません"));
                                for (java.io.File f : files) pushToTarget(f, label);
                                String createOut = client.shell("pm install-create -r");
                                java.util.regex.Matcher sm = java.util.regex.Pattern.compile("\\[(\\d+)\\]").matcher(createOut == null ? "" : createOut);
                                if (!sm.find()) throw new Exception(L("インストールセッションを作れませんでした: ") + createOut);
                                String session = sm.group(1);
                                for (java.io.File f : files) {
                                    String nm = f.getName().substring("bundle_".length());
                                    String splitName = nm.equals(pkg + ".apk") ? "base" : nm.replace(".apk", "");
                                    String w = client.shell("pm install-write -S " + f.length() + " " + session + " " + splitName + " /data/local/tmp/" + f.getName(), 300000);
                                    if (w != null && w.contains("Failure")) throw new Exception(L("分割APKの書き込みに失敗: ") + w.trim());
                                }
                                String commit = client.shell("pm install-commit " + session, 300000);
                                if (commit != null && commit.contains("Failure")) throw new Exception(L("インストール確定に失敗: ") + commit.trim());
                                for (java.io.File f : files) { client.shell("rm /data/local/tmp/" + f.getName()); f.delete(); }
                            } else {
                                java.io.InputStream ain = getAssets().open(asset);
                                java.io.File f = copyStreamToCache(ain, "bundle_" + asset);
                                ain.close();
                                pushToTarget(f, label);
                                setStatus(label + L("：相手にインストール中…"));
                                String out = client.shell("pm install -r /data/local/tmp/" + f.getName(), 300000);
                                client.shell("rm /data/local/tmp/" + f.getName());
                                f.delete();
                                if (out == null || !out.contains("Success")) throw new Exception(L("pm install失敗: ") + (out == null ? "" : out.trim()));
                            }
                            done++;
                            setStatus(label + L("：インストール完了（") + done + L("個目）"));
                        } catch (Exception e) {
                            failed.append(label).append("（").append(e.getMessage()).append("） ");
                        }
                    }
                    setStatus(L("まとめてインストール終了。完了 ") + done + L("個 / 元々入ってた ") + skipped + L("個") + (failed.length() > 0 ? L("\n失敗：") + failed.toString() : ""));
                    refreshTargetApps();
                } catch (Exception e) {
                    client.closeQuietly();
                    setStatus(L("相手へのインストールに失敗：") + e.getMessage());
                }
            }
        }).start();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        try { unregisterReceiver(usbReceiver); } catch (Exception ignored) { }
        if (client != null) client.closeQuietly();
    }
}
