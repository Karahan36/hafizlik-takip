package tr.hafizlik.takip;
import static org.junit.Assert.*; import static org.mockito.ArgumentMatchers.*; import static org.mockito.Mockito.*;
import android.app.*; import android.app.job.*; import android.content.*; import org.junit.*;
/** Yedek bildirimi zamanı. */
public class YedekTest {
  @Test public void sonraki() { long g = YedekHatirlat.GUN; assertEquals(100, YedekHatirlat.sonraki(100, 50)); assertEquals(100 + g, YedekHatirlat.sonraki(100, 100)); assertEquals(100 + 3 * g, YedekHatirlat.sonraki(100, 101 + 2 * g)); }
  @Test public void gerekYoksaIptal() { JobScheduler s = mock(JobScheduler.class); NotificationManager n = mock(NotificationManager.class); SharedPreferences p = mock(SharedPreferences.class); SharedPreferences.Editor e = mock(SharedPreferences.Editor.class); when(p.edit()).thenReturn(e); when(e.putLong(any(), anyLong())).thenReturn(e);
    Context c = mock(Context.class); when(c.getSystemService(Context.JOB_SCHEDULER_SERVICE)).thenReturn(s); when(c.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(n); when(c.getSharedPreferences(anyString(), anyInt())).thenReturn(p); when(c.getPackageName()).thenReturn("tr.hafizlik.takip");
    YedekHatirlat.durum(c, 0); verify(s).cancel(2); verify(n).cancel(2); verify(s, never()).schedule(any());
    long z = System.currentTimeMillis() + 5000000; org.mockito.ArgumentCaptor<JobInfo> j = org.mockito.ArgumentCaptor.forClass(JobInfo.class); YedekHatirlat.durum(c, z); verify(s).schedule(j.capture()); JobInfo i = j.getValue(); assertTrue(i.getMinLatencyMillis() > 4900000 && i.getMinLatencyMillis() <= 5000000); assertTrue(i.isPersisted()); assertEquals(2, i.getId()); verify(e).putLong("zaman", z);
    when(p.getLong(eq("zaman"), anyLong())).thenReturn(z); when(s.getPendingJob(2)).thenReturn(i); YedekHatirlat.durum(c, z); verify(s, times(1)).schedule(any()); }
}
