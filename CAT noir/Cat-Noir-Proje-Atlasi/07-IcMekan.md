# IcMekan.java — Bina içi odalar

**Kaynak:** `src/GameFiles/IcMekan.java` · 95 satır

| Satırlar | Açıklama |
|---|---|
| 1-7 | Paket, grafik, resim, dikdörtgen ve liste importları. |
| 9-10 | İç mekân sınıfı. |
| 11-19 | Oda adı, arka plan görseli, boyut, oyuncu başlangıç koordinatı, çıkış alanı, dekor listesi ve engel listesi. |
| 21-37 | Sınıf içinde tanımlı `Dekor` adlı küçük yardımcı sınıf. Görseli ve çizileceği dikdörtgeni saklar; `ciz()` görseli çizer. |
| 39-48 | İç mekân kurucusu. Oda özelliklerini saklar ve çıkış alanının kopyasını alır. |
| 50-53 | `dekorEkle()`: Aynı görsel adına sahip eski dekoru kaldırıp yeni konum/boyutla ekler. |
| 55-57 | `dekorGizle()`: Görsel adı eşleşen dekorları `removeIf` ile listeden çıkarır. |
| 59-61 | Engel dikdörtgeni ekler; aynı dikdörtgen zaten varsa yeniden eklemez. |
| 63-65 | Eşit olan engeli listeden kaldırır. |
| 67-71 | Oda arka planını ve dekor listesindeki görselleri çizer. |
| 73-82 | Oyuncu odanın dışına çıkıyor mu veya bir mobilya engeline çarpıyor mu kontrol eder. |
| 84-86 | Oyuncu dikdörtgeni çıkış alanıyla kesişiyor mu kontrol eder. |
| 88-94 | Oda adı, boyutu, başlangıç konumu ve ekran ortalama ofsetleri için getter metotları. |

## İç sınıf: `Dekor`

`IcMekan` içinde tanımlanmıştır çünkü dekor, bağımsız bir oyun sistemi değil, iç mekânın çizilecek görsel öğesidir. `private static final class` dışarıdan erişimi kapatır; `static` olması için bir `IcMekan` örneğine bağlı özel dış-sınıf referansı gerekmez.

## `removeIf()` ve lambda

56. satırdaki `dekorlar.removeIf(dekor -> dekor.gorsel.equals(gorsel));` ifadesi, koşulu sağlayan dekorları listeden siler. `dekor -> ...` lambda ifadesidir; her dekor için çalıştırılan koşulu tarif eder.

## Çarpışma kontrolü

74-81. satırlar önce oyuncu alanının oda sınırları dışına taşıp taşmadığını kontrol eder. Ardından her engel için `intersects()` çağrılır. İlk kesişmede `true`, hiçbirinde kesişme yoksa `false` döner.
