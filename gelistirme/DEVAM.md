# Kaldığımız yer

**Son sürüm: 2.1** (`sw.js` önbelleği `hafizlik-15`, Android versionCode 12)

**2.1 Android APK'sı henüz yayınlanmadı:** kaynak hazır, imza anahtarı bekleniyor. İmzalanınca `hafizlik-takip.apk` değiştirilir ve **aynı anda** `surum.json` `{"kod":12,"ad":"2.1"}` yapılır. Önce `surum.json` değişirse telefonlar olmayan sürümü indirmeye çalışır.

2.1 ile gelenler: Günün dersleri sayfası, veliye haftalık özet, tahmini bitiş tarihi (test: `t21.js`).

## Dosyalar
- `../index.html`: iPhone ve tarayıcı sürümü. `../sw.js`: internetsiz çalışma.
- `android/`: Android uygulamasının kaynağı. `android/assets/index.html` aynı sayfanın Android hâlidir; her değişiklik ikisine de yapılır (farklar: ekleme rehberi, servis çalışanı, dosya kaydetme).
- `test/`: testler. Yollar eski çalışma klasörüne göredir, taşınınca düzeltilmelidir.
- İmza anahtarı burada **yoktur** ve bu depoya konmamalıdır. Anahtar olmadan Android güncellemesi eskisinin üzerine kurulamaz.

## Yeni sürüm çıkarma
1. Değişikliği iki `index.html` dosyasına yap; `SURUM`, `YENI` ve alttaki sürüm yazısını değiştir.
2. `sw.js` önbellek adını, `AndroidManifest.xml` sürümlerini artır.
3. Testler: `srv/hafizlik` altında 8123 kapısından sun, `node -r ./menu.js tN.js` ile çalıştır. `t9.js` içindeki sürüm yazılarını da artır.
4. `android/yap.sh` ile derle (`lib/a28.jar`: Maven'deki `org.robolectric:android-all:9-robolectric-4913185-2`), APK'yı ana klasöre kopyala. `android-23` platformu kurulamazsa `yap.sh` içindeki `J` için de `lib/a28.jar` kullanılabilir.
5. `surum.json` içindeki `kod` ve `ad` değerlerini artır; uygulamadaki güncelleme düğmesi bunu okur.

## Denenmeyi bekleyenler (gerçek telefon)
- Android'de uygulama içinden güncelleme düğmesi ve bildirim (2.0'dan sonraki ilk sürümde).
- İki telefon arasında kayıt dosyası gönderip birleştirme.
- iPhone'da kayıtların kapatıp açınca kalması.

## Fikirler
- Yanlış türleri (tecvid, mahreç, takılma) ve en çok yanlış yapılan sayfalar.
- Parmak izi veya yüz ile giriş (Android).
