package app.recoveryboot.fastboot;

import android.content.Context;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.util.Base64;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;

// Android同士をUSB(OTG)でつなぎ、相手端末のadbdとADBプロトコルで直接話すクライアント
public class AdbUsbClient {
    static final int A_CNXN = 0x4e584e43;
    static final int A_AUTH = 0x48545541;
    static final int A_OPEN = 0x4e45504f;
    static final int A_OKAY = 0x59414b4f;
    static final int A_CLSE = 0x45534c43;
    static final int A_WRTE = 0x45545257;
    static final int A_VERSION = 0x01000000;
    static final int MAX_PAYLOAD = 256 * 1024;
    static final int AUTH_TOKEN = 1, AUTH_SIGNATURE = 2, AUTH_RSAPUBLICKEY = 3;

    private final Context ctx;
    private UsbManager usbManager;
    private UsbDevice device;
    private UsbInterface iface;
    private UsbEndpoint epIn, epOut;
    private UsbDeviceConnection conn;
    private boolean connected = false;
    private int nextLocalId = 1;
    private PrivateKey privKey;
    private PublicKey pubKey;
    private String deviceBanner = "";

    public AdbUsbClient(Context ctx) { this.ctx = ctx; }

    public boolean isConnected() { return connected && conn != null; }
    public String getDeviceBanner() { return deviceBanner; }

    // ADBインターフェースを持つUSB機器を探す
    public UsbDevice findAdbDevice() {
        if (usbManager == null) usbManager = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
        if (usbManager == null) return null;
        for (UsbDevice d : usbManager.getDeviceList().values()) {
            if (findAdbInterface(d) != null) return d;
        }
        return null;
    }

    private UsbInterface findAdbInterface(UsbDevice d) {
        for (int i = 0; i < d.getInterfaceCount(); i++) {
            UsbInterface f = d.getInterface(i);
            if (f.getInterfaceClass() == 255 && f.getInterfaceSubclass() == 66 && f.getInterfaceProtocol() == 1) return f;
        }
        return null;
    }

    public boolean hasPermission(UsbDevice d) {
        if (usbManager == null) usbManager = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
        return usbManager != null && usbManager.hasPermission(d);
    }

    public void requestPermission(UsbDevice d, android.app.PendingIntent pi) {
        if (usbManager == null) usbManager = (UsbManager) ctx.getSystemService(Context.USB_SERVICE);
        if (usbManager != null) usbManager.requestPermission(d, pi);
    }

    public synchronized void connect(UsbDevice d) throws Exception {
        closeQuietly();
        device = d;
        iface = findAdbInterface(d);
        if (iface == null) throw new Exception("相手にADBインターフェースが見つかりません（相手側でUSBデバッグをONにしてください）");
        for (int i = 0; i < iface.getEndpointCount(); i++) {
            UsbEndpoint ep = iface.getEndpoint(i);
            if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                if (ep.getDirection() == UsbConstants.USB_DIR_IN) epIn = ep;
                else if (ep.getDirection() == UsbConstants.USB_DIR_OUT) epOut = ep;
            }
        }
        if (epIn == null || epOut == null) throw new Exception("USBエンドポイントが見つかりません");
        conn = usbManager.openDevice(d);
        if (conn == null) throw new Exception("USB機器を開けませんでした");
        if (!conn.claimInterface(iface, true)) throw new Exception("USBインターフェースを確保できませんでした");
        ensureKeys();
        handshake();
        connected = true;
    }

    private void handshake() throws Exception {
        writeMessage(A_CNXN, A_VERSION, MAX_PAYLOAD, "host::\0".getBytes("UTF-8"));
        boolean sentPubKey = false;
        boolean triedSig = false;
        for (int i = 0; i < 40; i++) {
            Msg m = readMessage();
            if (m.command == A_CNXN) {
                deviceBanner = m.payload == null ? "" : new String(m.payload, "UTF-8").replace("\0", " ").trim();
                return;
            } else if (m.command == A_AUTH) {
                if (m.arg0 == AUTH_TOKEN && !triedSig) {
                    byte[] sig = signToken(m.payload);
                    writeMessage(A_AUTH, AUTH_SIGNATURE, 0, sig);
                    triedSig = true;
                } else {
                    // 署名が受け付けられなかった場合は公開鍵を送る→相手画面に許可ダイアログが出る
                    writeMessage(A_AUTH, AUTH_RSAPUBLICKEY, 0, adbPublicKeyPayload());
                    sentPubKey = true;
                }
            }
        }
        throw new Exception("ADB接続が確立しませんでした（相手画面の「USBデバッグを許可しますか？」で許可してください）");
    }

    // シェルコマンドを実行して出力を返す。再起動系は途中で切れるので呼び出し側で例外を握る
    public synchronized String shell(String cmd) throws Exception { return shell(cmd, 60000); }

    public synchronized String shell(String cmd, long timeoutMs) throws Exception {
        if (!isConnected()) throw new Exception("未接続です");
        final int localId = nextLocalId++;
        byte[] dest = ("shell:" + cmd + "\0").getBytes("UTF-8");
        writeMessage(A_OPEN, localId, 0, dest);
        StringBuilder out = new StringBuilder();
        int remoteId = 0;
        boolean opened = false;
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            Msg m = readMessage();
            if (m.arg1 != localId && m.command != A_CNXN) continue;
            if (m.command == A_OKAY) {
                remoteId = m.arg0; opened = true;
            } else if (m.command == A_WRTE) {
                if (m.payload != null) out.append(new String(m.payload, "UTF-8"));
                writeMessage(A_OKAY, localId, remoteId, null);
            } else if (m.command == A_CLSE) {
                try { writeMessage(A_CLSE, localId, remoteId, null); } catch (Exception ignored) { }
                break;
            }
        }
        if (!opened && out.length() == 0) throw new Exception("相手がコマンド受け付けませんでした");
        return out.toString();
    }

    // ---- ADBメッセージの読み書き ----
    private static class Msg { int command, arg0, arg1; byte[] payload; }

    private void writeMessage(int command, int arg0, int arg1, byte[] payload) throws Exception {
        int len = payload == null ? 0 : payload.length;
        ByteBuffer hdr = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN);
        int check = 0;
        if (payload != null) for (byte b : payload) check += (b & 0xff);
        hdr.putInt(command); hdr.putInt(arg0); hdr.putInt(arg1);
        hdr.putInt(len); hdr.putInt(check); hdr.putInt(command ^ -1);
        writeExact(hdr.array());
        if (len > 0) writeExact(payload);
    }

    private void writeExact(byte[] data) throws Exception {
        int off = 0;
        while (off < data.length) {
            // bulkTransfer with an offset needs API 18+; copy the tail instead (API 12+ overload).
            byte[] tail = data;
            if (off > 0) {
                tail = new byte[data.length - off];
                System.arraycopy(data, off, tail, 0, tail.length);
            }
            int n = conn.bulkTransfer(epOut, tail, tail.length, 5000);
            if (n < 0) throw new IOException("USB書き込みに失敗しました");
            off += n;
        }
    }

    private byte[] readExact(int len) throws Exception {
        byte[] buf = new byte[len];
        int off = 0; int zeroStreak = 0;
        while (off < len) {
            // bulkTransfer with an offset needs API 18+; read into a scratch buffer instead.
            byte[] scratch = new byte[len - off];
            int n = conn.bulkTransfer(epIn, scratch, scratch.length, 30000);
            if (n > 0) System.arraycopy(scratch, 0, buf, off, n);
            if (n < 0) throw new IOException("USB読み取りに失敗しました（相手が切断したか、応答がありません）");
            if (n == 0) { if (++zeroStreak > 10) throw new IOException("USB読み取りが進みません"); continue; }
            zeroStreak = 0;
            off += n;
        }
        return buf;
    }

    private Msg readMessage() throws Exception {
        byte[] hdr = readExact(24);
        ByteBuffer bb = ByteBuffer.wrap(hdr).order(ByteOrder.LITTLE_ENDIAN);
        Msg m = new Msg();
        m.command = bb.getInt(); m.arg0 = bb.getInt(); m.arg1 = bb.getInt();
        int len = bb.getInt(); bb.getInt(); int magic = bb.getInt();
        if (magic != (m.command ^ -1)) throw new IOException("ADBメッセージが壊れています");
        if (len < 0 || len > 1024 * 1024 * 4) throw new IOException("ADBメッセージの長さが異常です: " + len);
        m.payload = len > 0 ? readExact(len) : new byte[0];
        return m;
    }

    // ---- sync: サービスでファイルを相手へ送る ----
    public interface PushProgress { void onProgress(long sent, long total); }

    private int syncLocalId, syncRemoteId;
    private byte[] syncStash;

    private void waitSyncOkay() throws Exception {
        long deadline = System.currentTimeMillis() + 120000;
        while (System.currentTimeMillis() < deadline) {
            Msg m = readMessage();
            if (m.command == A_OKAY && m.arg1 == syncLocalId) { syncRemoteId = m.arg0; return; }
            if (m.command == A_WRTE && m.arg1 == syncLocalId) { syncStash = m.payload; writeMessage(A_OKAY, syncLocalId, m.arg0, null); return; }
            if (m.command == A_CLSE && m.arg1 == syncLocalId) throw new IOException("相手がsync接続を閉じました");
        }
        throw new IOException("syncの応答待ちでタイムアウトしました");
    }

    private byte[] readSyncResult() throws Exception {
        if (syncStash != null) { byte[] r = syncStash; syncStash = null; return r; }
        long deadline = System.currentTimeMillis() + 120000;
        while (System.currentTimeMillis() < deadline) {
            Msg m = readMessage();
            if (m.command == A_WRTE && m.arg1 == syncLocalId) {
                writeMessage(A_OKAY, syncLocalId, m.arg0, null);
                return m.payload;
            }
            if (m.command == A_CLSE && m.arg1 == syncLocalId) throw new IOException("相手がsync接続を閉じました");
            // A_OKAYはフロー制御の確認なので読み飛ばす
        }
        throw new IOException("sync結果の受信でタイムアウトしました");
    }

    private void sendSyncPacket(String id, int arg, byte[] data, int dataOff, int dataLen) throws Exception {
        ByteBuffer bb = ByteBuffer.allocate(8 + dataLen).order(ByteOrder.LITTLE_ENDIAN);
        bb.put(id.getBytes("UTF-8"));
        if (id.equals("DONE")) { bb.putInt(arg); }
        else { bb.putInt(dataLen); if (dataLen > 0) bb.put(data, dataOff, dataLen); }
        writeMessage(A_WRTE, syncLocalId, syncRemoteId, bb.array());
        waitSyncOkay();
    }

    public synchronized void pushFile(java.io.InputStream in, long size, String remotePath, PushProgress cb) throws Exception {
        if (!isConnected()) throw new Exception("未接続です");
        syncLocalId = nextLocalId++; syncRemoteId = 0; syncStash = null;
        writeMessage(A_OPEN, syncLocalId, 0, "sync:\0".getBytes("UTF-8"));
        waitSyncOkay();
        if (syncRemoteId == 0) throw new Exception("sync接続が開けませんでした");
        byte[] pathBytes = (remotePath + ",0666").getBytes("UTF-8");
        sendSyncPacket("SEND", 0, pathBytes, 0, pathBytes.length);
        byte[] chunk = new byte[32768];
        long sent = 0; int n;
        while ((n = in.read(chunk)) > 0) {
            sendSyncPacket("DATA", 0, chunk, 0, n);
            sent += n;
            if (cb != null) cb.onProgress(sent, size);
        }
        sendSyncPacket("DONE", (int) (System.currentTimeMillis() / 1000), null, 0, 0);
        byte[] res = readSyncResult();
        try { writeMessage(A_CLSE, syncLocalId, syncRemoteId, null); } catch (Exception ignored) { }
        if (res.length >= 4 && new String(res, 0, 4, "UTF-8").equals("FAIL")) {
            String msg = res.length > 8 ? new String(res, 8, res.length - 8, "UTF-8") : "";
            throw new Exception("相手へのファイル送信に失敗: " + msg);
        }
        if (res.length < 4 || !new String(res, 0, 4, "UTF-8").equals("OKAY")) {
            throw new Exception("相手へのファイル送信で不明な応答が返りました");
        }
    }

    public synchronized void closeQuietly() {
        connected = false;
        try { if (conn != null && iface != null) conn.releaseInterface(iface); } catch (Exception ignored) { }
        try { if (conn != null) conn.close(); } catch (Exception ignored) { }
        conn = null; epIn = null; epOut = null;
    }

    // ---- RSA鍵（初回だけ生成して端末内に保存し、相手の許可ダイアログを毎回出さない） ----
    private void ensureKeys() throws Exception {
        if (privKey != null && pubKey != null) return;
        File pf = new File(ctx.getFilesDir(), "adbkey.pk8");
        File uf = new File(ctx.getFilesDir(), "adbkey.pub");
        KeyFactory kf = KeyFactory.getInstance("RSA");
        if (pf.exists() && uf.exists()) {
            privKey = kf.generatePrivate(new PKCS8EncodedKeySpec(readFile(pf)));
            pubKey = kf.generatePublic(new X509EncodedKeySpec(readFile(uf)));
            return;
        }
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        KeyPair kp;
        do { kp = g.generateKeyPair(); }
        while (((RSAPublicKey) kp.getPublic()).getModulus().bitLength() != 2048);
        privKey = kp.getPrivate(); pubKey = kp.getPublic();
        writeFile(pf, privKey.getEncoded());
        writeFile(uf, pubKey.getEncoded());
    }

    private byte[] readFile(File f) throws Exception {
        FileInputStream in = new FileInputStream(f);
        byte[] buf = new byte[(int) f.length()];
        int off = 0, n;
        while ((n = in.read(buf, off, buf.length - off)) > 0) off += n;
        in.close();
        return buf;
    }

    private void writeFile(File f, byte[] data) throws Exception {
        FileOutputStream out = new FileOutputStream(f);
        out.write(data); out.close();
    }

    // ADBのAUTH tokenへの署名（token自体をSHA-1ダイジェストとして扱うのがADBの仕様）
    private byte[] signToken(byte[] token) throws Exception {
        byte[] prefix = { 0x30, 0x1f, 0x30, 0x07, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14 };
        byte[] digestInfo = new byte[prefix.length + token.length];
        System.arraycopy(prefix, 0, digestInfo, 0, prefix.length);
        System.arraycopy(token, 0, digestInfo, prefix.length, token.length);
        Cipher c = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        c.init(Cipher.ENCRYPT_MODE, privKey);
        return c.doFinal(digestInfo);
    }

    // mincrypt形式のRSAPublicKey構造体をBase64化したもの＋名前
    private byte[] adbPublicKeyPayload() throws Exception {
        RSAPublicKey rp = (RSAPublicKey) pubKey;
        BigInteger n = rp.getModulus();
        BigInteger e = rp.getPublicExponent();
        int words = 64; // 2048bit
        BigInteger[] nWords = toWords(n, words);
        BigInteger mod32 = BigInteger.ONE.shiftLeft(32);
        BigInteger n0 = n.mod(mod32);
        BigInteger inv = n0.modInverse(mod32);
        long n0inv = mod32.subtract(inv).mod(mod32).longValue();
        BigInteger rr = BigInteger.ONE.shiftLeft(4096).mod(n);
        BigInteger[] rrWords = toWords(rr, words);
        ByteBuffer bb = ByteBuffer.allocate(4 + 4 + words * 4 + words * 4 + 4).order(ByteOrder.LITTLE_ENDIAN);
        bb.putInt(words);
        bb.putInt((int) n0inv);
        for (BigInteger w : nWords) bb.putInt((int) w.longValue());
        for (BigInteger w : rrWords) bb.putInt((int) w.longValue());
        bb.putInt(e.intValue());
        String b64 = Base64.encodeToString(bb.array(), Base64.NO_WRAP);
        return (b64 + " muse@android\0").getBytes("UTF-8");
    }

    private BigInteger[] toWords(BigInteger v, int words) {
        BigInteger[] out = new BigInteger[words];
        BigInteger mask = BigInteger.valueOf(0xffffffffL);
        for (int i = 0; i < words; i++) { out[i] = v.and(mask); v = v.shiftRight(32); }
        return out;
    }
}
