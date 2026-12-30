package tr.hafizlik.takip;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final int DOSYA_SEC = 1, DOSYA_KAYDET = 2;
    private WebView web;
    private ValueCallback<Uri[]> secim;
    private byte[] bekleyen;
    private volatile int calisan;
    private final Runnable vazgec = new Runnable() { public void run() { geriDon(); }};

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        setContentView(web);
        WebSettings a = web.getSettings();
        a.setJavaScriptEnabled(true);
        a.setDomStorageEnabled(true);
        a.setAllowFileAccess(true); // the page itself is a bundled asset
        a.setBlockNetworkLoads(true);
        web.addJavascriptInterface(new Kopru(), "Telefon");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return true; }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (secim != null) secim.onReceiveValue(null);
                secim = cb;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                try { startActivityForResult(i, DOSYA_SEC); return true; }
                catch (Exception e) { secim = null; bildir("Dosya seçici açılamadı."); return false; }
            }
        });
        Guncelleme.kanal(this);
        Guncelleme.planla(this);
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 3);
        ac();
    }

    /** Opens the newest page. A page that is new here must report that it is ready, otherwise the previous one returns. */
    private void ac() {
        web.removeCallbacks(vazgec);
        calisan = Sayfa.sec(this);
        if (!Sayfa.denenmis(this, calisan)) web.postDelayed(vazgec, 25000);
        web.loadUrl(Sayfa.url(this, calisan));
    }

    private void geriDon() { Sayfa.boz(this, calisan); ac(); }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); }

    /** Tapping the notification starts the update once the page is ready. */
    @Override protected void onResume() {
        super.onResume();
        if (getIntent().getBooleanExtra("yedek", false)) {
            getIntent().removeExtra("yedek");
            web.postDelayed(new Runnable() { public void run() { js("window.yedekAc&&yedekAc()"); }}, 1500);
        }
        if (!getIntent().getBooleanExtra("guncelle", false)) return;
        getIntent().removeExtra("guncelle");
        web.postDelayed(new Runnable() { public void run() { kur(); }}, 2000);
    }

    private void kur() {
        Guncelleme.kur(this, new Guncelleme.Durum() { public void yaz(final String m, final boolean bitti) {
            js("window.guncelDurum&&guncelDurum(" + org.json.JSONObject.quote(m) + "," + bitti + ")");
        }});
    }

    private void js(final String kod) {
        runOnUiThread(new Runnable() { public void run() { web.evaluateJavascript(kod, null); }});
    }

    @Override protected void onStart() {
        super.onStart();
        Guncelleme.bak(this, calisan, new Guncelleme.Sonuc() { public void bitti(final String ad, final boolean sayfa) {
            if (ad != null && !ad.isEmpty()) web.postDelayed(new Runnable() { public void run() {
                web.evaluateJavascript("window.yeniSurum&&yeniSurum('" + ad + "'," + sayfa + ")", null);
            }}, 1500);
        }});
    }

    private void bildir(String t) { Toast.makeText(this, t, Toast.LENGTH_LONG).show(); }

    private class Kopru {
        @JavascriptInterface public void hazir(final boolean kayitVar) {
            runOnUiThread(new Runnable() { public void run() {
                web.removeCallbacks(vazgec);
                if (!Sayfa.hazir(MainActivity.this, calisan, kayitVar)) geriDon();
            }});
        }
        @JavascriptInterface public void yedekDurum(double zaman) { YedekHatirlat.durum(MainActivity.this, (long) zaman); }
        @JavascriptInterface public void yenile() {
            runOnUiThread(new Runnable() { public void run() { ac(); }});
        }
        @JavascriptInterface public void guncelle() {
            kur();
        }
        @JavascriptInterface public void denetle() {
            Guncelleme.bak(MainActivity.this, calisan, new Guncelleme.Sonuc() { public void bitti(String ad, boolean sayfa) {
                js(ad == null ? "msg('Bakılamadı. İnternet bağlantınızı kontrol edin.')" : ad.isEmpty() ? "msg('En güncel sürümü kullanıyorsunuz.')"
                        : "yeniSurum('" + ad + "'," + sayfa + ");msg('Yeni sürüm hazır, üstteki düğmeye dokunun.')");
            }});
        }
        @JavascriptInterface public void paylasDosya(final String veri, final String ad, final String tur) {
            runOnUiThread(new Runnable() { public void run() {
                try {
                    Uri u = PaylasProvider.yaz(MainActivity.this, ad, Base64.decode(veri, Base64.DEFAULT));
                    Intent i = new Intent(Intent.ACTION_SEND).setType(tur).putExtra(Intent.EXTRA_STREAM, u)
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    i.setClipData(android.content.ClipData.newRawUri(ad, u));
                    startActivity(Intent.createChooser(i, "Dosyayı gönder"));
                } catch (Exception e) { bildir("Dosya paylaşılamadı."); }
            }});
        }
        @JavascriptInterface public void paylas(final String metin) {
            runOnUiThread(new Runnable() { public void run() {
                Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, metin);
                try { startActivity(Intent.createChooser(i, "Özeti gönder")); }
                catch (Exception e) { bildir("Paylaşılamadı."); }
            }});
        }
        @JavascriptInterface public void kaydet(final String veri, final String ad, final String tur) {
            runOnUiThread(new Runnable() { public void run() {
                bekleyen = Base64.decode(veri, Base64.DEFAULT);
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                        .setType(tur).putExtra(Intent.EXTRA_TITLE, ad);
                try { startActivityForResult(i, DOSYA_KAYDET); }
                catch (Exception e) { bekleyen = null; bildir("Dosya kaydedilemedi."); }
            }});
        }
    }

    @Override protected void onActivityResult(int istek, int sonuc, Intent d) {
        Uri u = sonuc == RESULT_OK && d != null ? d.getData() : null;
        if (istek == DOSYA_SEC && secim != null) {
            secim.onReceiveValue(u == null ? null : new Uri[]{u});
            secim = null;
        }
        if (istek == DOSYA_KAYDET) {
            byte[] v = bekleyen;
            bekleyen = null;
            if (u == null) { bildir("Dosya kaydedilmedi."); return; }
            if (v == null) { bildir("Dosya kaydedilemedi, tekrar deneyin."); return; }
            try (OutputStream o = getContentResolver().openOutputStream(u)) { o.write(v); bildir("Dosya kaydedildi."); }
            catch (Exception e) { bildir("Dosya kaydedilemedi."); }
        }
    }

    // Back closes the menu, then returns to the home page, then puts the app away without closing it.
    @Override public void onBackPressed() {
        web.evaluateJavascript("!!(window.geri&&geri())", new ValueCallback<String>() {
            @Override public void onReceiveValue(String v) { if (!"true".equals(v)) moveTaskToBack(true); }
        });
    }
}
