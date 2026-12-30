package tr.hafizlik.takip;
import static org.junit.Assert.*;
import android.app.*; import android.content.*; import android.content.pm.*;
import com.sun.net.httpserver.*; import java.net.*; import java.nio.file.*; import java.util.*; import java.util.concurrent.*;
import java.io.File; import org.junit.*; import static org.mockito.Mockito.*; import static org.mockito.ArgumentMatchers.*;
public class KurTest {
  HttpServer h; byte[] veri; int kod = 200; boolean kes; String surum = "{\"kod\":10,\"ad\":\"1.9\"}";
  @Before public void b() throws Exception {
    veri = Files.readAllBytes(Paths.get(System.getProperty("apk", "/home/user/hafizlik-takip/hafizlik-takip.apk")));
    h = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    h.createContext("/a.apk", x -> { x.sendResponseHeaders(kod, veri.length); x.getResponseBody().write(veri, 0, kes ? veri.length / 2 : veri.length); x.close(); });
    h.createContext("/s.json", x -> { byte[] s = surum.getBytes(); x.sendResponseHeaders(kod, s.length); x.getResponseBody().write(s); x.close(); });
    h.start(); String u = "http://127.0.0.1:" + h.getAddress().getPort();
    Guncelleme.INDIR = u + "/a.apk"; Guncelleme.SURUM = u + "/s.json";
  }
  @After public void s() { h.stop(0); }
  PackageManager pm = mock(PackageManager.class);
  PackageInfo bilgi(String p, int v) { PackageInfo i = new PackageInfo(); i.packageName = p; i.versionCode = v; return i; }
  // Like Android: an archive that is not a complete app cannot be read.
  void kurulu(String paket, int v) throws Exception { doReturn(bilgi(paket, v)).when(pm).getPackageInfo(anyString(), anyInt());
    doAnswer(x -> Arrays.equals(Files.readAllBytes(Paths.get((String) x.getArgument(0))), veri) ? bilgi("tr.hafizlik.takip", 10) : null).when(pm).getPackageArchiveInfo(anyString(), anyInt()); }
  Context as(String paket) { return new ContextWrapper(null) { @Override public String getPackageName() { return paket; } @Override public PackageManager getPackageManager() { return pm; } @Override public File getFilesDir() { return new File("target/bos"); } @Override public SharedPreferences getSharedPreferences(String n, int k) { return mock(SharedPreferences.class); } @Override public File getCacheDir() { return new File("target/cache"); } @Override public void startActivity(Intent i) { acilan = i; } }; }
  Intent acilan; List<String> m = Collections.synchronizedList(new ArrayList<>());
  String kur(String paket) throws Exception { CountDownLatch l = new CountDownLatch(1); String[] r = {null}; Guncelleme.kur(as(paket), (t, bitti) -> { m.add(t); if (bitti) { r[0] = t; l.countDown(); } }); assertTrue(l.await(15, TimeUnit.SECONDS)); return r[0]; }
  @Test public void yeni() throws Exception { kurulu("tr.hafizlik.takip", 9); String s = kur("tr.hafizlik.takip"); System.out.println(m); assertTrue(s, s.startsWith("Açılan")); assertEquals("application/vnd.android.package-archive", acilan.getType()); assertEquals("content://tr.hafizlik.takip.paylas/guncelleme.apk", acilan.getDataString()); assertTrue((acilan.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0); }
  @Test public void ayni() throws Exception { kurulu("tr.hafizlik.takip", 10); assertTrue(kur("tr.hafizlik.takip").startsWith("En güncel")); assertNull(acilan); }
  @Test public void baskaUygulama() throws Exception { kurulu("baska.uygulama", 1); assertTrue(kur("baska.uygulama").startsWith("Güncellenemedi")); assertNull(acilan); }
  @Test public void yarim() throws Exception { kurulu("tr.hafizlik.takip", 9); kes = true; assertTrue(kur("tr.hafizlik.takip").startsWith("Güncellenemedi")); assertNull(acilan); kes = false; assertTrue(kur("tr.hafizlik.takip").startsWith("Açılan")); }
  @Test public void yok() throws Exception { kurulu("tr.hafizlik.takip", 9); kod = 404; assertTrue(kur("tr.hafizlik.takip").startsWith("Güncellenemedi")); assertNull(acilan); }
  String bak(int v) throws Exception { kurulu("tr.hafizlik.takip", v); CountDownLatch l = new CountDownLatch(1); String[] r = {"-"}; Sayfa.ADRES = Guncelleme.SURUM.replace("s.json", "yok"); Guncelleme.bak(as("tr.hafizlik.takip"), 0, (x, sy) -> { r[0] = x; l.countDown(); }); assertTrue(l.await(10, TimeUnit.SECONDS)); return r[0]; }
  @Test public void denetle() throws Exception { assertEquals("1.9", bak(9)); assertEquals("", bak(10)); kod = 500; assertNull(bak(9)); kod = 200; surum = "{\"kod\":99,\"ad\":\"');kotu('\"}"; assertEquals("", bak(9)); }
}
