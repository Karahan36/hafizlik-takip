package tr.hafizlik.takip;
import static org.junit.Assert.*; import static org.mockito.ArgumentMatchers.*; import static org.mockito.Mockito.*;
import android.content.*; import android.content.pm.*; import com.sun.net.httpserver.*;
import java.io.*; import java.net.*; import java.nio.file.*; import java.security.*; import java.util.*; import java.util.concurrent.*; import org.junit.*;
/** Kurulumsuz sayfa güncellemesi. Anahtarlar: keytool ile target/a.p12 ve target/b.p12 (bkz. DEVAM.md). */
public class SayfaTest {
  static KeyStore ks(String f) throws Exception { KeyStore k = KeyStore.getInstance("PKCS12"); k.load(new FileInputStream(f), "deneme12".toCharArray()); return k; }
  HttpServer h; Map<String, byte[]> d = new ConcurrentHashMap<>(); int kodu = 200, apk = 13; File yer; Map<String, Object> pr = new HashMap<>(); Context c; String u;
  @Before public void b() throws Exception {
    yer = Files.createTempDirectory("sayfa").toFile();
    h = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    h.createContext("/", x -> { byte[] v = d.get(x.getRequestURI().getPath()); int k = v == null ? 404 : kodu; x.sendResponseHeaders(k, v == null ? -1 : v.length); if (v != null) x.getResponseBody().write(v); x.close(); });
    h.start(); u = "http://127.0.0.1:" + h.getAddress().getPort(); Sayfa.ADRES = u + "/sayfa.json"; Sayfa.DOSYA = u + "/sayfa.html"; Guncelleme.SURUM = u + "/surum.json";
    PackageManager pm = mock(PackageManager.class); android.content.pm.Signature im = mock(android.content.pm.Signature.class); when(im.toByteArray()).thenReturn(ks("target/a.p12").getCertificate("a").getEncoded());
    when(pm.getPackageInfo(anyString(), anyInt())).thenAnswer(x -> { PackageInfo i = new PackageInfo(); i.packageName = "tr.hafizlik.takip"; i.versionCode = apk; i.signatures = new android.content.pm.Signature[]{im}; return i; });
    SharedPreferences p = mock(SharedPreferences.class); SharedPreferences.Editor e = mock(SharedPreferences.Editor.class); when(p.edit()).thenReturn(e); when(e.commit()).thenReturn(true);
    when(e.putBoolean(any(), anyBoolean())).thenAnswer(x -> { pr.put(x.getArgument(0), x.getArgument(1)); return e; }); when(e.putInt(any(), anyInt())).thenAnswer(x -> { pr.put(x.getArgument(0), x.getArgument(1)); return e; }); when(e.putString(any(), any())).thenAnswer(x -> { pr.put(x.getArgument(0), x.getArgument(1)); return e; });
    when(p.getBoolean(any(), anyBoolean())).thenAnswer(x -> pr.getOrDefault(x.getArgument(0), x.getArgument(1))); when(p.getInt(any(), anyInt())).thenAnswer(x -> pr.getOrDefault(x.getArgument(0), x.getArgument(1))); when(p.getString(any(), any())).thenAnswer(x -> pr.getOrDefault(x.getArgument(0), x.getArgument(1)));
    c = new ContextWrapper(null) { @Override public String getPackageName() { return "tr.hafizlik.takip"; } @Override public PackageManager getPackageManager() { return pm; } @Override public File getFilesDir() { return yer; } @Override public SharedPreferences getSharedPreferences(String n, int m) { return p; } };
    d.put("/surum.json", "{\"kod\":13,\"ad\":\"2.2\"}".getBytes());
  }
  @After public void s() { h.stop(0); }
  void yayin(String ks, int kod, int enAz, String icerik) throws Exception {
    byte[] b = icerik.getBytes("UTF-8"); StringBuilder x = new StringBuilder(); for (byte q : MessageDigest.getInstance("SHA-256").digest(b)) x.append(String.format("%02x", q));
    String v = "{\"tur\":\"hafizlik-sayfa\",\"kod\":" + kod + ",\"ad\":\"3." + kod + "\",\"apk\":" + enAz + ",\"sha256\":\"" + x + "\"}";
    java.security.Signature g = java.security.Signature.getInstance("SHA256withRSA"); g.initSign((PrivateKey) ks(ks).getKey("a", "deneme12".toCharArray())); g.update(v.getBytes("UTF-8"));
    d.put("/sayfa.html", b); d.put("/sayfa.json", ("{\"veri\":\"" + v.replace("\"", "\\\"") + "\",\"imza\":\"" + Base64.getEncoder().encodeToString(g.sign()) + "\"}").getBytes("UTF-8")); }
  void olmaz() { try { Sayfa.indir(c); fail("kabul edildi"); } catch (Exception e) { } assertEquals(13, Sayfa.enYeni(c)); }
  String bak(int calisan) throws Exception { CountDownLatch l = new CountDownLatch(1); String[] r = {null}; Guncelleme.bak(c, calisan, (a, s) -> { r[0] = a + "/" + s; l.countDown(); }); assertTrue(l.await(10, TimeUnit.SECONDS)); return r[0]; }
  @Test public void gelir() throws Exception { assertEquals("/false", bak(13)); yayin("target/a.p12", 14, 13, "yeni sayfa çğı"); assertEquals("3.14/true", bak(13)); assertEquals("/false", bak(14)); assertEquals("/false", bak(0));
    assertEquals(14, Sayfa.sec(c)); assertTrue(Sayfa.url(c, 14).endsWith("/sayfa/14.html")); assertEquals("yeni sayfa çğı", new String(Files.readAllBytes(Sayfa.dosya(c, 14).toPath()), "UTF-8"));
    d.put("/surum.json", "{\"kod\":14,\"ad\":\"3.14\"}".getBytes()); assertEquals("/false", bak(14)); d.put("/surum.json", "{\"kod\":15,\"ad\":\"3.15\"}".getBytes()); assertEquals("3.15/false", bak(14)); }
  @Test public void sahteImza() throws Exception { yayin("target/b.p12", 14, 13, "kötü"); olmaz(); assertEquals("null/false", bak(13)); }
  @Test public void degismisSayfa() throws Exception { yayin("target/a.p12", 14, 13, "iyi"); d.put("/sayfa.html", "kötü".getBytes("UTF-8")); olmaz(); }
  @Test public void degismisBilgi() throws Exception { yayin("target/a.p12", 14, 13, "iyi"); d.put("/sayfa.json", new String(d.get("/sayfa.json"), "UTF-8").replace(":14,", ":15,").getBytes()); olmaz(); }
  @Test public void eskiVeUygunsuz() throws Exception { yayin("target/a.p12", 12, 1, "eski"); Sayfa.indir(c); yayin("target/a.p12", 20, 15, "yeni apk ister"); Sayfa.indir(c); assertEquals(13, Sayfa.enYeni(c)); assertEquals(Sayfa.GOMULU, Sayfa.url(c, Sayfa.sec(c))); }
  @Test public void internetYok() throws Exception { h.stop(0); assertEquals("null/false", bak(13)); }
  @Test public void acilmazsaDoner() throws Exception { yayin("target/a.p12", 14, 13, "x"); Sayfa.indir(c); for (int i = 0; i < 3; i++) assertEquals(14, Sayfa.sec(c)); assertEquals(13, Sayfa.sec(c)); Sayfa.indir(c); assertEquals(13, Sayfa.enYeni(c)); yayin("target/a.p12", 15, 13, "y"); Sayfa.indir(c); assertEquals(15, Sayfa.sec(c)); }
  @Test public void oncekineDoner() throws Exception { yayin("target/a.p12", 14, 13, "x"); Sayfa.indir(c); assertTrue(Sayfa.hazir(c, 14, true)); for (int i = 0; i < 9; i++) assertEquals(14, Sayfa.sec(c)); yayin("target/a.p12", 15, 13, "y"); Sayfa.indir(c); assertFalse(Sayfa.hazir(c, 15, false)); Sayfa.boz(c, 15); assertEquals(14, Sayfa.sec(c));
    yayin("target/a.p12", 16, 13, "z"); Sayfa.indir(c); assertTrue(Sayfa.dosya(c, 14).exists()); Sayfa.hazir(c, 16, true); yayin("target/a.p12", 17, 13, "w"); Sayfa.indir(c); assertFalse(Sayfa.dosya(c, 14).exists()); apk = 18; assertEquals(18, Sayfa.sec(c)); assertEquals(Sayfa.GOMULU, Sayfa.url(c, 18)); }
  @Test public void ilkAcilis() { assertTrue(Sayfa.hazir(c, 13, false)); assertTrue(Sayfa.hazir(c, 13, true)); assertTrue(Sayfa.hazir(c, 13, false)); }
}
