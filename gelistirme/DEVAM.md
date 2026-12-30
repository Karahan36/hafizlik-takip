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

## Araçlar (`arac/`)
`S` geçici çalışma klasörüdür; içinde `t/`, `icon/`, `apk/assets/` ve depoya bağlı `srv/hafizlik` bulunmalı.
- `S=... arac/hepsi.sh`: bütün tarayıcı testleri (`T="29 27"` ile yalnızca seçilenler).
- `arac/ekran.js`: örnek verilerle ekran resimleri, üç ekran genişliği ve üç yazı boyunda taşma denetimi.
- `S=... arac/yayin.sh DAL KOD`: imzayı doğrular, `main`e alır, canlı dosyaları karşılaştırır. Temiz çalışma ağacı ister.

## Sürüm notları
- 2.7 yedek bildirimi (`YedekHatirlat.java`): son yedekten 3 gün sonra 18.00'de, sonra iki günde bir. iPhone'da sunucusuz bildirim olmaz.

- 2.8: yedek dosyası şifreli (PBKDF2 + AES-GCM; anahtar localStorage `-yedekAnahtar`, şifre saklanmaz, unutulursa dosya açılamaz). Yanlışlar dersin ilk kaydında `hata:{e,t,c}`. Deneme sınavı `sinav` kaydıdır, `puan` alanı vardır. HETS işaretleri yalnızca telefonda (`-hets`). 
- 2.9: ders girilince yoklama “Geldi” olur (`gecmis[].dv`, geri alınca silinir). “Veri aktarımı” dosyası isteğe bağlı şifrelenir (`hafizlik-sifreli-paket`).

- 3.0: açılış “Bugün” (`bugunSayfa`), telefonda alt menü (`#alt`, `altta()`), öğrenci sayfası `page="ogr"` + `bak` + `oSek` (özet, ders, harita, sinav), hazır puan ve not düğmeleri, yazı boyu (`hafizlik-yazi`, `#app` zoom). PIN ve veli telefonu istenmedi.

## Gerçek telefonda denenecekler
- 3.0 görünümü: alt menü telefonun kendi tuşlarıyla çakışıyor mu, klavye açılınca gizleniyor mu.
- 2.7 yedek bildirimi, 2.8 şifreli yedeği alıp yeniden yükleme, 2.9 şifreli veri aktarımı.
- iPhone'da kayıtların kapatıp açınca kalması.

## Kararlar
- PIN ile giriş istenmedi. Veli telefon numarası saklanmayacak, WhatsApp'a doğrudan açma yapılmayacak.
- Geçmiş tarihli “Dersi verdi” istenmedi; elle ders kaydı bu iş için yeterli.
- Görünüşü çok değiştiren sürümlerde yayından önce ekran resmi gösterilir.

## Fikirler
- Kurum adı ve logo için yazılı izin sorulmalı.
- Veli ve öğrenci hesaplarının sadeleştirilmesi (veriler telefonlar arasında paylaşılmıyor).
- Toplu yoklamada açılır kutu yerine tek dokunuşlu düğmeler.
