# Harita.java — Dış dünya haritaları

**Kaynak:** `src/GameFiles/Harita.java` · 101 satır

| Satırlar | Açıklama |
|---|---|
| 1-7 | Paket, çizim, resim, dikdörtgen ve liste importları. |
| 9-10 | Harita sınıfı. |
| 11-12 | Haritanın 2000×2000 boyutundaki sabitleri. `public static final` sabit alanlardır. |
| 14-17 | Harita adı, arka plan dosyası, bina listesi ve engel listesi. |
| 19-22 | Kurucu harita adı ve arka plan dosyasını alır. |
| 24-28 | `binaEkle()` listeye bina ekler. Çarpışma alanları burada otomatik üretilmez; ayrıca tanımlanır. |
| 30-32 | `engelEkle()` verilen dikdörtgenin kopyasını engel listesine ekler. |
| 34-41 | Arka plan görselini yükleyip 2000×2000 boyutunda çizer; yoksa düz dikdörtgen çizer. |
| 43-53 | Binaları oyuncunun önünde/arkasında kalma durumuna göre iki katmanda çizer. |
| 55-59 | Oyuncunun ayak Y koordinatını saklar; derinlik sıralaması için kullanılır. |
| 61-69 | Oyuncu alanı herhangi bir engelle kesişiyorsa `true` döndürür. |
| 71-79 | G tuşuyla kullanılacak aktif otobüs gibi yakın nesneyi bulur. |
| 81-88 | Oyuncu bir bina kapı giriş alanındaysa o binayı döndürür. |
| 90-92 | Herhangi bir giriş alanında olup olmadığını kontrol eder. |
| 94-98 | Adı eşleşen binayı aktif/pasif yapar. |
| 100 | Harita adını verir. |

## Önemli ayrım: çizim ve çarpışma

`Bina` görseli çizer; `Harita` ise engeller listesindeki `Rectangle` nesnelerini kontrol eder. Bu iki yapı ayrı olduğu için bir binanın PNG'si büyük olsa bile kapı boşluğu veya geçilebilir alan ayrıca ayarlanabilir.

## Kavramlar

- **ArrayList:** Boyutu çalışma sırasında büyüyüp küçülebilen liste.
- **List:** Liste davranışını tanımlayan arayüz türü.
- **for-each:** `for (Bina bina : binalar)` biçiminde koleksiyonun her elemanını sırayla dolaşır.
- **intersects():** İki dikdörtgenin kesişmesini kontrol eder.
- **static final:** Sınıfa ait, değiştirilmeyen sabit.
- **return:** Sonucu döndürür ve metottan çıkar.
