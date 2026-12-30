package tr.hafizlik.takip;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.net.Uri;
import android.os.Build;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

/** Once a day reads the public version number and shows a notification if a newer app exists. Sends no app data. */
public class Guncelleme extends JobService {
    static String SURUM = "https://karahan36.github.io/hafizlik-takip/surum.json";
    static String INDIR = "https://karahan36.github.io/hafizlik-takip/hafizlik-takip.apk";
    private static final String KANAL = "guncelleme";

    /** Newer version name, "" when up to date, null when it could not be checked. sayfa: already downloaded, only a reload is needed. */
    interface Sonuc { void bitti(String yeniAd, boolean sayfa); }
    interface Durum { void yaz(String metin, boolean bitti); }
    private static final java.util.concurrent.atomic.AtomicBoolean SURUYOR = new java.util.concurrent.atomic.AtomicBoolean();

    /** Downloads the new app and opens the system installer, which asks the user to confirm. */
    static void kur(final Context c, final Durum durum) {
        if (!SURUYOR.compareAndSet(false, true)) return;
        new Thread(new Runnable() { public void run() {
            String son;
            try {
                Uri u = PaylasProvider.yaz(c, "guncelleme.apk", cek(durum));
                File f = new File(new File(c.getCacheDir(), "paylas"), "guncelleme.apk");
                android.content.pm.PackageManager pm = c.getPackageManager();
                android.content.pm.PackageInfo y = pm.getPackageArchiveInfo(f.getPath(), 0);
                if (y == null || !c.getPackageName().equals(y.packageName)) throw new IOException("apk");
                if (y.versionCode <= pm.getPackageInfo(c.getPackageName(), 0).versionCode) son = "En güncel sürümü kullanıyorsunuz.";
                else {
                    Intent i = new Intent(Intent.ACTION_VIEW).setDataAndType(u, "application/vnd.android.package-archive")
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    i.setClipData(ClipData.newRawUri("guncelleme", u));
                    c.startActivity(i);
                    son = "Açılan ekranda “Güncelle”ye dokunun (yeniden açmak için buraya)";
                }
            } catch (Exception e) { son = "Güncellenemedi, tekrar denemek için dokunun"; }
            finally { SURUYOR.set(false); }
            durum.yaz(son, true);
        }}).start();
    }

    private static byte[] cek(Durum durum) throws IOException {
        HttpURLConnection b = (HttpURLConnection) new URL(INDIR).openConnection();
        try {
            b.setConnectTimeout(15000);
            b.setReadTimeout(20000);
            b.setUseCaches(false);
            if (b.getResponseCode() != 200) throw new IOException("http");
            int boy = b.getContentLength(), k, eski = -1;
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] t = new byte[16384];
            InputStream g = b.getInputStream();
            while ((k = g.read(t)) > 0) {
                o.write(t, 0, k);
                if (o.size() > 50000000) throw new IOException("boy");
                int y = boy > 0 ? (int) (o.size() * 100L / boy) : 0;
                if (y / 10 != eski) { eski = y / 10; durum.yaz("İndiriliyor… %" + y, false); }
            }
            if (boy > 0 && o.size() != boy) throw new IOException("eksik");
            return o.toByteArray();
        } finally { b.disconnect(); }
    }

    static void planla(Context c) {
        JobScheduler s = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        for (JobInfo i : s.getAllPendingJobs()) if (i.getId() == 1) return;
        s.schedule(new JobInfo.Builder(1, new ComponentName(c, Guncelleme.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(24L * 60 * 60 * 1000).setPersisted(true).build());
    }

    static void kanal(Context c) {
        if (Build.VERSION.SDK_INT >= 26)
            c.getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel(KANAL, "Güncellemeler", NotificationManager.IMPORTANCE_DEFAULT));
    }

    /** Calls back on a worker thread. calisan is the version now on screen, 0 when none is. */
    static void bak(final Context c, final int calisan, final Sonuc sonuc) {
        new Thread(new Runnable() { public void run() {
            boolean tamam = false;
            try { Sayfa.indir(c); tamam = true; } catch (Exception e) { /* offline or not genuine: try again next time */ }
            int en = Sayfa.enYeni(c);
            if (calisan > 0 && en > calisan) { sonuc.bitti(Sayfa.ad(c, en), true); return; }
            String ad = null;
            HttpURLConnection b = null;
            try {
                b = (HttpURLConnection) new URL(SURUM).openConnection();
                b.setConnectTimeout(10000);
                b.setReadTimeout(10000);
                b.setUseCaches(false);
                if (b.getResponseCode() == 200) {
                    byte[] t = new byte[2000];
                    int n = 0, k;
                    InputStream g = b.getInputStream();
                    while (n < t.length && (k = g.read(t, n, t.length - n)) > 0) n += k;
                    JSONObject o = new JSONObject(new String(t, 0, n, "UTF-8"));
                    int benim = en;
                    String a = o.getString("ad");
                    ad = o.getInt("kod") > benim && a.matches("[0-9.]{1,12}") ? a : "";
                }
            } catch (Exception e) { /* offline or unreadable: try again next time */ }
            finally { if (b != null) b.disconnect(); }
            sonuc.bitti("".equals(ad) && !tamam ? null : ad, false);
        }}).start();
    }

    private void bildir(String ad) {
        SharedPreferences p = getSharedPreferences("guncelleme", MODE_PRIVATE);
        if (ad.equals(p.getString("bildirilen", ""))) return;
        kanal(this);
        PendingIntent i = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class).putExtra("guncelle", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder n = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, KANAL) : new Notification.Builder(this);
        String m = "Güncellemek için dokunun. Kayıtlarınız silinmez.";
        n.setSmallIcon(android.R.drawable.stat_sys_download_done).setContentTitle("Hafızlık Takip " + ad + " hazır")
                .setContentText(m).setStyle(new Notification.BigTextStyle().bigText(m)).setContentIntent(i).setAutoCancel(true);
        NotificationManager y = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (!y.areNotificationsEnabled()) return;
        y.notify(1, n.build());
        p.edit().putString("bildirilen", ad).apply();
    }

    @Override public boolean onStartJob(final JobParameters j) {
        bak(this, 0, new Sonuc() { public void bitti(String ad, boolean sayfa) {
            if (ad != null && !ad.isEmpty()) bildir(ad);
            jobFinished(j, false);
        }});
        return true;
    }
    @Override public boolean onStopJob(JobParameters j) { return true; }
}
