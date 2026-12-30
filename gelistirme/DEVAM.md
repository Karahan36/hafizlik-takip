# Kaldığımız yer

**Son sürüm: 3.0** (`sw.js` önbelleği `hafizlik-24`, sayfa kodu 21, en az APK 18; APK 2.7, versionCode 18)

2.4: Haftalık değerlendirme yalnızca cumartesi açılır (elle ders kaydı 2.5'ten beri her gün açık), `db.hafta` koleksiyonu (test: `t24.js`).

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

## Android'de kurulumsuz güncelleme (2.2'den beri)
Uygulama `sayfa.json` + `sayfa.html` dosyalarını indirir, uygulamayı imzalayan anahtarla doğrular ve sayfayı yeniler; kurulum ekranı çıkmaz. Sayfa açılmazsa ya da kayıtları göremezse öncekine döner (`Sayfa.java`, testler: `SayfaTest.java`, `t22.js`).

- **Yalnızca sayfa değiştiyse:** 1–3. adımlardan sonra (AndroidManifest hariç) `android/sayfa-imzala.sh KOD AD EN_AZ_APK` çalıştır (ör. `14 2.3 13`), oluşan iki dosyayı yayınla. `surum.json` ve APK aynı kalabilir.
- **Java tarafı değiştiyse:** yeni APK ve `surum.json` ile 4–5. adımlar gerekir. Yeni sayfa eski APK'da çalışmıyorsa `EN_AZ_APK` değerini artır.
- KOD ortak sayaçtır: hem APK versionCode hem sayfa kodu için hep bir sonraki sayı kullanılır.
- Java testleri: `android/src` → `src/main/java`, `test/java` → `src/test/java` kopyalanır; `target/a.p12` ve `target/b.p12` keytool ile üretilir (şifre `deneme12`, ad `a`, RSA).

## Denenmeyi bekleyenler (gerçek telefon)
- Android'de kurulumsuz sayfa güncellemesi (2.2'den sonraki ilk sürümde). APK güncelleme düğmesi 2.0 → 2.1'de gerçek telefonda çalıştı.
- İki telefon arasında kayıt dosyası gönderip birleştirme.
- iPhone'da kayıtların kapatıp açınca kalması.

- 2.7 yedek bildirimi (`YedekHatirlat.java`): son yedekten 3 gün sonra 18.00'de, sonra iki günde bir. iPhone'da sunucusuz bildirim olmaz.

- 2.8: yedek dosyası şifreli (PBKDF2 + AES-GCM; anahtar localStorage `-yedekAnahtar`, şifre saklanmaz, unutulursa dosya açılamaz). Yanlışlar dersin ilk kaydında `hata:{e,t,c}`. Deneme sınavı `sinav` kaydıdır, `puan` alanı vardır. HETS işaretleri yalnızca telefonda (`-hets`). 
- 2.9: ders girilince yoklama “Geldi” olur (`gecmis[].dv`, geri alınca silinir). “Veri aktarımı” dosyası isteğe bağlı şifrelenir (`hafizlik-sifreli-paket`).

- 3.0: açılış “Bugün” (`bugunSayfa`), telefonda alt menü (`#alt`, `altta()`), öğrenci sayfası `page="ogr"` + `bak` + `oSek` (özet, ders, harita, sinav), hazır puan ve not düğmeleri, yazı boyu (`hafizlik-yazi`, `#app` zoom). PIN ve veli telefonu istenmedi.

## Fikirler
- Parmak izi veya yüz ile giriş (Android).
