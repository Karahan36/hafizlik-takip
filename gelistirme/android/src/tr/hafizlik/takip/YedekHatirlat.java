package tr.hafizlik.takip;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.os.Build;

/** Gentle reminder when no backup was taken for a few days. The page says when it is due; nothing leaves the phone. */
public class YedekHatirlat extends JobService {
    static final int IS = 2, BILDIRIM = 2;
    private static final String KANAL = "yedek";
    static final long GUN = 24L * 60 * 60 * 1000;
    static final String[][] METIN = {
        {"Yedek almayı unuttunuz sanırım 😊", "Öğrencilerinizin emeği güvende kalsın. Dokunun, bir dakikada yedek alalım."},
        {"Küçük bir hatırlatma 🌿", "Son girdiğiniz dersler henüz yedekte değil. Müsait olunca bir yedek alalım mı?"},
        {"Çayınızı alın, yedeği de alalım ☕", "Tek dokunuşla Drive’a veya WhatsApp’ta kendinize gönderebilirsiniz."},
        {"Bunca emek kaybolmasın 💛", "Bir süredir yedek almadınız. Dokunup hemen alabilirsiniz."}};

    static SharedPreferences kayit(Context c) { return c.getSharedPreferences("yedek", MODE_PRIVATE); }

    /** First reminder time: the due time itself, or the same hour on the next day that is still ahead. */
    static long sonraki(long zaman, long simdi) {
        return zaman > simdi ? zaman : zaman + ((simdi - zaman) / GUN + 1) * GUN;
    }

    /** Called by the page after every change. zaman: when a backup is due, 0 when none is needed. */
    static synchronized void durum(Context c, long zaman) {
        JobScheduler s = (JobScheduler) c.getSystemService(JOB_SCHEDULER_SERVICE);
        if (zaman <= 0) {
            s.cancel(IS);
            ((NotificationManager) c.getSystemService(NOTIFICATION_SERVICE)).cancel(BILDIRIM);
            kayit(c).edit().putLong("zaman", 0).apply();
            return;
        }
        if (kayit(c).getLong("zaman", 0) == zaman && s.getPendingJob(IS) != null) return;
        kayit(c).edit().putLong("zaman", zaman).apply();
        kur(c, s, sonraki(zaman, System.currentTimeMillis()) - System.currentTimeMillis());
    }

    private static void kur(Context c, JobScheduler s, long bekle) {
        s.schedule(new JobInfo.Builder(IS, new ComponentName(c, YedekHatirlat.class))
                .setMinimumLatency(bekle).setOverrideDeadline(bekle + 3 * 60 * 60 * 1000).setPersisted(true).build());
    }

    @Override public boolean onStartJob(JobParameters j) {
        if (kayit(this).getLong("zaman", 0) > 0) {
            bildir();
            kur(this, (JobScheduler) getSystemService(JOB_SCHEDULER_SERVICE), 2 * GUN); // again in two days until a backup is taken
        }
        return false;
    }

    @Override public boolean onStopJob(JobParameters j) { return true; }

    private void bildir() {
        NotificationManager y = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26)
            y.createNotificationChannel(new NotificationChannel(KANAL, "Yedek hatırlatması", NotificationManager.IMPORTANCE_DEFAULT));
        if (!y.areNotificationsEnabled()) return;
        int n = kayit(this).getInt("sira", 0);
        kayit(this).edit().putInt("sira", (n + 1) % METIN.length).apply();
        String[] m = METIN[n % METIN.length];
        PendingIntent i = PendingIntent.getActivity(this, 2, new Intent(this, MainActivity.class).putExtra("yedek", true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, KANAL) : new Notification.Builder(this);
        y.notify(BILDIRIM, b.setSmallIcon(android.R.drawable.ic_menu_save).setContentTitle(m[0]).setContentText(m[1])
                .setStyle(new Notification.BigTextStyle().bigText(m[1])).setContentIntent(i).setAutoCancel(true).build());
    }
}
