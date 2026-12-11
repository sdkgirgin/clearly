# Clearly — Reklamsız Android Temizleyici

- Reklam yok, takip yok, **INTERNET izni yok** (AndroidManifest.xml'e bakın).
- Dahili depolamayı tarar: geçici dosyalar, log, küçük resim önbelleği, boş klasörler,
  APK'lar, birebir kopya dosyalar (SHA-256), 100 MB üzeri büyük dosyalar.
- Uygulama önbelleği ekranı: hangi uygulama ne kadar önbellek tutuyor.
- Hiçbir şey otomatik silinmez; her silme öncesi onay istenir.

## Kurulum (Mac'te)
1. Android Studio'yu kurun (developer.android.com/studio).
2. File > Open > bu `Clearly` klasörünü seçin. Gradle senkronizasyonu bitsin.
3. Telefonda: Ayarlar > Telefon hakkında > MIUI/HyperOS sürümüne 7 kez dokunun,
   sonra Geliştirici seçenekleri > USB hata ayıklama'yı açın.
4. Telefonu USB ile bağlayın, Android Studio'da ▶ Run.
5. Kalıcı APK için: Build > Build Bundle(s)/APK(s) > Build APK(s).

## Gereksinim
Android 11 (API 30) ve üzeri.

## Bilinen sınırlar
- Android 11+ başka uygulamaların önbelleğini silmeye izin vermez; uygulama o
  uygulamanın sistem ayarı sayfasını açar.
- Android/data ve Android/obb klasörleri Android 11+ ile erişilemez.
- Silinen dosyalar çöp kutusuna gitmez, kalıcı silinir.

## GitHub ile derleme (Android Studio gerekmez)
1. GitHub'da **private** bir depo açın, proje dosyalarını yükleyin (main dalı).
2. Actions sekmesinde "APK derle" çalışır (yaklaşık 3-5 dk).
3. Telefona kurmak için: Releases > "Create a new release" > etiket `v1.0` > Publish.
   Birkaç dakika sonra sürüm sayfasında `app-debug.apk` belirir; telefondan indirip açın.
