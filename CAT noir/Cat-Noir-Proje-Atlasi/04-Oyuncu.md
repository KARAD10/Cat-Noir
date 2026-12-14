# Oyuncu.java — Dedektif kedinin hareketi ve çizimi

**Kaynak:** `src/GameFiles/Oyuncu.java` · 133 satır

| Satırlar | Açıklama |
|---|---|
| 1-6 | Paket ve grafik/çarpışma/transform sınıfları. `AffineTransform` görseli aynalamak için kullanılır. |
| 8-9 | Oyuncu sınıfı. |
| 10-16 | X/Y konumu, hız, animasyon sayacı, hareket durumu ve bakış yönü. Yön kodları yorumda açıklanır: 0 aşağı, 1 yukarı, 2 sol, 3 sağ. |
| 18-21 | Kurucu başlangıç koordinatlarını alıp `x` ve `y` alanlarına atar. |
| 27-54 | Dış haritada hareket etme. |
| 57-77 | İç mekânda hareket etme. |
| 79-85 | Harita sınırları içinde X/Y değerini tutan metotlar. |
| 87-89 | Karakterin alt gövdesi için çarpışma dikdörtgeni üretir. |
| 91-93 | Hareket animasyonunu durdurmak için `hareketEdiyor=false` yapar. |
| 95-120 | Karakter görselini seçer, yükler ve ekrana çizer. |
| 122-124 | Mevcut konuma göre çarpışma kutusunu döndürür. |
| 126-127 | X/Y koordinatlarını verir. |
| 129-132 | Oyuncuyu verilen koordinata taşır. |

## `hareketEt(dx, dy, Harita)` — 27-54

1. 28-29: `dx` ve `dy` sıfır mı diye bakarak hareket durumunu belirler. İkisi de sıfırsa çıkar.
2. 31-34: Hareket yönünü belirler.
3. 36: `Math.sqrt(dx * dx + dy * dy)` hareket vektörünün uzunluğunu hesaplar.
4. 37-38: X/Y hareketini uzunluğa bölerek çapraz hareketin daha hızlı olmasını engeller; sonra hızla çarpar.
5. 41-44: Önce yatay hareketi dener. Yeni çarpışma kutusu engelle kesişmiyorsa X koordinatını günceller.
6. 48-51: Sonra dikey hareketi dener. Böylece yatay yön duvara çarpsa bile dikey yönde kayabilir.
7. 53: Animasyon sayacını artırır.

## `hareketEt(dx, dy, IcMekan)` — 57-77

Aynı yön ve hız hesabını iç mekân için yapar; ancak koordinatları `mekan.getGenislik()` ve `mekan.getYukseklik()` ile oda sınırlarında tutar. Çarpışma kontrolünü `IcMekan.carpisiyor()` yapar.

## Çarpışma kutusu — 87-89

```java
return new Rectangle((int) konumX + 18, (int) konumY + 58, 46, 42);
```

Görünen karakter PNG'sinin tamamı çarpışma alanı değildir. Yalnızca ayak/alt gövde çevresindeki 46×42 alan kullanılır. `(int)` double koordinatı tam sayıya dönüştürür; çünkü `Rectangle` koordinatları int alır.

## Karakter çizimi — 95-120

- 96: Varsayılan görsel `kediIdle.png`.
- 97-100: Hareket varsa animasyon sayacına göre `kediadim1.png` ve `kediadim2.png` arasında geçiş yapar.
- 102-106: Görseli yükler; yüklenemezse basit dikdörtgen çizer ve çıkar.
- 108: Grafik bağlamının kopyasını oluşturur.
- 109-115: Sola bakıyorsa `AffineTransform` ile yatay aynalama yapar.
- 116-118: Diğer yönlerde görseli 81×108 boyutunda çizer.
- 119: Kopya grafik bağlamını serbest bırakır.

## Kavramlar

- **double:** Ondalıklı sayıları tutar. Karakterin hareketinde kesirli konumları korumak için kullanılır.
- **int:** Tam sayı türü.
- **Math.sqrt():** Kareköklü değer hesaplar.
- **Math.max/min():** Bir değeri alt/üst sınırlar arasında tutmak için kullanılır.
- **Overload (aşırı yükleme):** Aynı isimli metodun farklı parametre türleriyle birden fazla tanımı. Burada `hareketEt` hem `Harita` hem `IcMekan` alır.
- **AffineTransform:** Resim çizilirken ölçekleme/öteleme/aynalanma dönüşümü yapar.
