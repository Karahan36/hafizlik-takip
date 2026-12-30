package tr.hafizlik.takip;

import android.content.*;
import android.content.pm.PackageManager;
import android.util.Base64;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.*;
import org.json.JSONObject;

/**
 * Updates only the page inside the app, so no installer is needed. A page is accepted only when its
 * description is signed with the key that signed this app. Pages are kept as files/sayfa/KOD.html.
 */
class Sayfa {
    static String ADRES = "https://karahan36.github.io/hafizlik-takip/sayfa.json";
    static String DOSYA = "https://karahan36.github.io/hafizlik-takip/sayfa.html";
    static final String GOMULU = "file:///android_asset/index.html";
    private static final int DENEME = 3;

    static SharedPreferences kayit(Context c) { return c.getSharedPreferences("sayfa", Context.MODE_PRIVATE); }
    static File klasor(Context c) { return new File(c.getFilesDir(), "sayfa"); }
    static File dosya(Context c, int kod) { return new File(klasor(c), kod + ".html"); }

    static int apk(Context c) {
        try { return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionCode; }
        catch (PackageManager.NameNotFoundException e) { return Integer.MAX_VALUE; }
    }

    /** Newest usable downloaded page, or the version of the app itself when the built-in page is newest. */
    static int enYeni(Context c) {
        int en = apk(c);
        String[] l = klasor(c).list();
        if (l != null) for (String a : l) if (a.matches("\\d{1,8}\\.html")) {
            int k = Integer.parseInt(a.substring(0, a.length() - 5));
            if (k > en && !kayit(c).getBoolean("bozuk" + k, false)) en = k;
        }
        return en;
    }

    static String url(Context c, int kod) { return kod > apk(c) ? "file://" + dosya(c, kod).getPath() : GOMULU; }
    static String ad(Context c, int kod) { return kayit(c).getString("ad" + kod, ""); }
    static boolean denenmis(Context c, int kod) { return kod <= apk(c) || kayit(c).getBoolean("iyi" + kod, false); }

    /** Picks the page to open. One that never became ready in a few starts is given up. */
    static int sec(Context c) {
        while (true) {
            int k = enYeni(c);
            if (denenmis(c, k)) return k;
            int n = kayit(c).getInt("deneme" + k, 0);
            if (n < DENEME) { kayit(c).edit().putInt("deneme" + k, n + 1).commit(); return k; }
            boz(c, k);
        }
    }

    static void boz(Context c, int kod) { if (kod > apk(c)) kayit(c).edit().putBoolean("bozuk" + kod, true).commit(); }

    /** The page reports that it opened. False when it cannot see records that earlier pages could see. */
    static boolean hazir(Context c, int kod, boolean kayitVar) {
        if (!kayitVar && kod > apk(c) && kayit(c).getBoolean("kayitVar", false)) return false;
        SharedPreferences.Editor e = kayit(c).edit().putBoolean("iyi" + kod, true);
        if (kayitVar) e.putBoolean("kayitVar", true);
        e.apply();
        return true;
    }

    /** Downloads a newer page if there is one. Throws when it could not be checked or is not genuine. */
    static synchronized void indir(Context c) throws Exception {
        byte[] b = cek(ADRES, 20000);
        if (b == null) return; // nothing published
        JSONObject dis = new JSONObject(new String(b, "UTF-8"));
        byte[] veri = dis.getString("veri").getBytes("UTF-8");
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initVerify(anahtar(c));
        s.update(veri);
        if (!s.verify(Base64.decode(dis.getString("imza"), Base64.DEFAULT))) throw new SignatureException("imza");
        JSONObject o = new JSONObject(new String(veri, "UTF-8"));
        int kod = o.getInt("kod");
        String ad = o.getString("ad");
        if (!"hafizlik-sayfa".equals(o.getString("tur")) || !ad.matches("[0-9.]{1,12}") || kod < 1 || kod > 99999999) throw new IOException("tur");
        if (o.getInt("apk") > apk(c) || kod <= enYeni(c) || kayit(c).getBoolean("bozuk" + kod, false)) return;
        byte[] h = cek(DOSYA + "?k=" + kod, 5000000);
        if (h == null || !onalti(MessageDigest.getInstance("SHA-256").digest(h)).equals(o.getString("sha256"))) throw new IOException("sayfa");
        File k = klasor(c), g = new File(k, "inen.tmp");
        if (!k.isDirectory() && !k.mkdirs()) throw new IOException("klasor");
        try (FileOutputStream y = new FileOutputStream(g)) { y.write(h); y.getFD().sync(); }
        int onceki = enYeni(c);
        kayit(c).edit().putString("ad" + kod, ad).commit();
        if (!g.renameTo(dosya(c, kod))) throw new IOException("ad");
        // Keep the page in use to fall back on, drop older ones.
        String[] l = k.list();
        if (l != null) for (String a : l) if (a.matches("\\d{1,8}\\.html") && Integer.parseInt(a.substring(0, a.length() - 5)) < onceki) new File(k, a).delete();
    }

    private static PublicKey anahtar(Context c) throws Exception {
        android.content.pm.Signature[] i = c.getPackageManager().getPackageInfo(c.getPackageName(), PackageManager.GET_SIGNATURES).signatures;
        return CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(i[0].toByteArray())).getPublicKey();
    }

    private static String onalti(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) s.append(String.format("%02x", x));
        return s.toString();
    }

    /** Null when the file does not exist. */
    private static byte[] cek(String adres, int sinir) throws IOException {
        HttpURLConnection b = (HttpURLConnection) new URL(adres).openConnection();
        try {
            b.setConnectTimeout(10000);
            b.setReadTimeout(20000);
            b.setUseCaches(false);
            int k = b.getResponseCode();
            if (k == 404) return null;
            if (k != 200) throw new IOException("http");
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] t = new byte[16384];
            InputStream g = b.getInputStream();
            while ((k = g.read(t)) > 0) { o.write(t, 0, k); if (o.size() > sinir) throw new IOException("boy"); }
            return o.toByteArray();
        } finally { b.disconnect(); }
    }
}
