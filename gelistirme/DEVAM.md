# Kaldığımız yer

**Son sürüm: 2.0** (Android versionCode 11, `sw.js` önbelleği `hafizlik-14`)

## Dosyalar
- `../index.html`: iPhone ve tarayıcı sürümü. `../sw.js`: internetsiz çalışma.
- `android/`: Android uygulamasının kaynağı. `android/assets/index.html` aynı sayfanın Android hâlidir; her değişiklik ikisine de yapılır (farklar: ekleme rehberi, servis çalışanı, dosya kaydetme).
- `test/`: testler. Yollar eski çalışma klasörüne göredir, taşınınca düzeltilmelidir.
- İmza anahtarı burada **yoktur** ve bu depoya konmamalıdır. Anahtar olmadan Android güncellemesi eskisinin üzerine kurulamaz.

## Yeni sürüm çıkarma
1. Değişikliği iki `index.html` dosyasına yap; `SURUM`, `YENI` ve alttaki sürüm yazısını değiştir.
2. `sw.js` önbellek adını, `AndroidManifest.xml` sürümlerini artır.
3. Testler: `srv/hafizlik` altında 8123 kapısından sun, `node -r ./menu.js tN.js` ile çalıştır. `t9.js` içindeki sürüm yazılarını da artır.
4. `android/yap.sh` ile derle (`lib/a28.jar`: Maven'deki `org.robolectric:android-all:9-robolectric-4913185-2`), APK'yı ana klasöre kopyala.
5. `surum.json` içindeki `kod` ve `ad` değerlerini artır; uygulamadaki güncelleme düğmesi bunu okur.

## Denenmeyi bekleyenler (gerçek telefon)
- Android'de uygulama içinden güncelleme düğmesi ve bildirim (2.0'dan sonraki ilk sürümde).
- İki telefon arasında kayıt dosyası gönderip birleştirme.
- iPhone'da kayıtların kapatıp açınca kalması.

## Fikirler
- Veliye haftalık özet: haftanın dersleri, puanı ve devamı tek mesajda.
- Günlük ders listesi: bugün dersi girilmeyenler sırayla açılır.
- Hedef tarihi: bu hızla hafızlığın yaklaşık ne zaman biteceği.
- Yanlış türleri (tecvid, mahreç, takılma) ve en çok yanlış yapılan sayfalar.
- Parmak izi veya yüz ile giriş (Android).
