# Uygulama Kilidi (AppLock)

Android'de seçtiğiniz uygulamaları PIN ile korur. Kilitli bir uygulama açılmaya
çalışıldığında üzerine bir kilit ekranı biner ve doğru PIN girilmeden
uygulamaya geçilemez.

**Dil:** Kotlin · **Min SDK:** 24 · **Target SDK:** 34 · **UI:** XML + View Binding

---

## Nasıl çalışır

Android'de root olmadan başka bir uygulamanın verilerini gerçekten
şifrelemek mümkün değildir — her uygulama kendi korumalı alanında
(sandbox) çalışır ve diğer uygulamaların dosyalarına erişemez. Bu proje,
piyasadaki "AppLock" uygulamalarının kullandığı gerçekçi yöntemi izler:

1. Bir **Erişilebilirlik (Accessibility) Servisi**, hangi uygulamanın ön
   planda olduğunu tespit eder.
2. Ön plana gelen uygulama kilitli listede ise, üzerine tam ekran bir
   **kilit ekranı** bindirilir.
3. Doğru PIN girilene kadar arkadaki uygulamaya geçiş engellenir; yanlış
   PIN'de ekran titrer ve tekrar dener.
4. Kilidi açılan uygulama, kullanıcı başka bir uygulamaya/ana ekrana
   geçene kadar açık kalır; oradan çıkıp tekrar girildiğinde PIN yeniden
   sorulur.

PIN hiçbir yerde düz metin olarak tutulmaz: cihazda Android Keystore
destekli `EncryptedSharedPreferences` içinde, tuzlanmış (salted) SHA-256
hash olarak saklanır.

## Ekranlar

| Ekran | Görev |
|---|---|
| `MainActivity` | Yüklü uygulamaları listeler, kilitlenecekleri işaretlersiniz |
| `SetPinActivity` | 4-6 haneli PIN belirleme/değiştirme |
| `LockScreenActivity` | Kilitli bir uygulama açıldığında görünen PIN ekranı |
| `LockAccessibilityService` | Ön plandaki uygulamayı izleyip kilit ekranını tetikler |

## Kurulum

1. Bu depoyu klonlayın ve Android Studio ile açın (**File → Open**).
2. Android Studio ilk açılışta Gradle wrapper dosyalarını indirip
   senkronize edecektir (internet bağlantısı gerekir).
3. Bir cihaz veya emülatör seçip **Run ▶** ile uygulamayı yükleyin.

```bash
git clone https://github.com/yavasemirhan/applock-android.git
```

## Kullanım

1. Uygulamayı açın, listeden kilitlemek istediğiniz uygulama(lar)ın
   yanındaki kutucuğu işaretleyin.
2. İlk işaretlemede PIN belirlemeniz istenir — **PIN Belirle** ekranından
   4-6 haneli bir PIN girin.
3. Ekranın üstünde **Erişilebilirlik Servisini Etkinleştir** uyarısı
   görünüyorsa butona basıp açılan Ayarlar sayfasından bu uygulamanın
   erişilebilirlik servisini açın (Android bu izni güvenlik nedeniyle
   manuel onay ister, otomatikleştirilemez).
4. Artık kilitli işaretlediğiniz bir uygulamayı her açmaya çalıştığınızda
   PIN ekranı devreye girer.

## Proje yapısı

```
app/src/main/java/com/applock/simple/
├── MainActivity.kt              # Uygulama listesi ve kilit seçimi
├── SetPinActivity.kt            # PIN belirleme ekranı
├── LockScreenActivity.kt        # Kilit/PIN doğrulama ekranı
├── LockAccessibilityService.kt  # Ön plan uygulama takibi
├── SecurityPrefs.kt             # Şifreli PIN & kilitli paket listesi deposu
├── UnlockSession.kt             # Oturum içi kilit açma durumu (bellekte)
├── AppInfo.kt                   # Uygulama listesi veri modeli
└── AppListAdapter.kt            # RecyclerView adapter
```

## Sınırlamalar

- Gerçek dosya/veri şifreleme değildir; erişim kontrolü (kilit ekranı)
  sağlar.
- Erişilebilirlik servisi kullanıcı tarafından manuel olarak kapatılabilir;
  bu Android'in platform kısıtlamasıdır ve uygulama tarafından
  engellenemez.
- Cihazda birden fazla kullanıcı/profil varsa kilit yalnızca kurulu
  olduğu profildeki uygulamalar için geçerlidir.

## Lisans

Bu proje kişisel/eğitim amaçlı olarak paylaşılmıştır.
