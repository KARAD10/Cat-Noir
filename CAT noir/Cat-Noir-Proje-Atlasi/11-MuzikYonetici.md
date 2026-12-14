# MuzikYonetici.java — Harici müzik süreci

**Kaynak:** `src/GameFiles/MuzikYonetici.java` · 65 satır

| Satırlar | Açıklama |
|---|---|
| 1-4 | Paket, dosya ve IO hata sınıfları. |
| 6-7 | `ffplay` üzerinden MP3 çalan müzik yöneticisi. `final` sınıfın miras alınmasını engeller. |
| 8-10 | Çalışan işletim sistemi süreci, aktif dosya ve son denenen dosya adları. |
| 12 | Private kurucu: Bu sınıftan nesne oluşturulmasını engeller; metotlar statiktir. |
| 14-45 | `guncelle(dosyaAdi, acik)`: Müzik kapalıysa durdurur; aynı dosya zaten çalıyorsa tekrar başlatmaz; dosya varsa `ffplay` süreci başlatır. |
| 15-18 | `acik=false` durumunda çalan süreci durdurur ve deneme bilgisini sıfırlar. |
| 20-23 | Dosya adı null mı, aynı parça zaten çalıyor mu veya daha önce başarısız denenmiş mi kontrol eder. |
| 25-30 | Önce eski süreci durdurur, `muzik` klasöründe dosyayı arar. Dosya yoksa deneme adını kaydeder ve çıkar. |
| 31-38 | `ProcessBuilder` ile `ffplay` komutunu çalıştırır. `-loop 0` tekrar, `-volume 40` ses seviyesi ayarıdır. |
| 39-44 | `IOException` oluşursa oynatıcı alanlarını temizler; oyun müziksiz devam eder. |
| 47-49 | Genel kapatma metodu. |
| 51-64 | Çalışan süreci sonlandırır; gerekirse zorla kapatır ve alanları temizler. |

## Kavramlar

- **static method:** Sınıf üzerinden çağrılır; `new MuzikYonetici()` gerekmez.
- **synchronized:** Aynı anda birden fazla iş parçacığının bu metotlara eşzamanlı girmesini sınırlar.
- **Process:** Java dışındaki işletim sistemi programının çalışan örneği.
- **ProcessBuilder:** Harici programı ve argümanlarını başlatır.
- **isAlive():** Sürecin hâlâ çalışıp çalışmadığını kontrol eder.
- **destroy():** Sürece sonlanma isteği gönderir.
- **destroyForcibly():** Süreci zorla sonlandırır.
- **waitFor():** Sürecin bitmesini belirli süre bekleyebilir.
- **IOException:** Dosya/işlem başlatma gibi giriş-çıkış işlemlerinde oluşabilen hata türü.
- **Thread.currentThread().interrupt():** Yakalanan kesilme durumunun thread kesilme bayrağını yeniden işaretler.

## Sistem gereksinimi

Bu sınıf Java'nın kendi MP3 oynatıcısını kullanmaz. Makinede `ffplay` komutunun bulunması gerekir. Bulunmazsa hata yakalanır ve oyun sessiz çalışmayı sürdürür.
