# DiyalogYonetici.java — Konuşma satırlarının sırası

**Kaynak:** `src/GameFiles/DiyalogYonetici.java` · 59 satır

| Satırlar | Açıklama |
|---|---|
| 1-6 | Paket ve liste yardımcıları import edilir. |
| 8-9 | Diyalog yöneticisi sınıfı. |
| 10-21 | `Satir` adlı iç sınıf. Her satırda konuşmacı adı ve konuşma metni bulunur. Kurucu değerleri alır; getter metotları geri verir. |
| 23 | Aktif diyalog satırlarının listesi; başlangıçta boş liste. |
| 24 | Şu anda gösterilen satırın sıra numarası. |
| 25 | Aktif sahnenin adı. `null` ise aktif sahne yoktur. |
| 27-31 | `baslat()`: Sahne adını ve değişken sayıda diyalog satırını alır; listeye dönüştürür ve indeksi sıfırlar. |
| 33-35 | Diyalog aktif mi? Sahne adı null değil ve indeks satır sayısından küçük olmalı. |
| 38-46 | `ilerlet()`: Bir sonraki satıra geçer. Son satırdan sonra `temizle()` çağırır. `true` döndürmesi diyalog tamamlandı demektir. |
| 48-50 | Aktif satırı döndürür; aktif değilse `null`. |
| 52 | Aktif sahnenin adını verir. |
| 54-58 | Diyalog listesini boşaltır, indeksi sıfırlar ve sahne adını null yapar. |

## Önemli Java kavramları

- **İç sınıf:** Bir sınıfın başka sınıf içinde tanımlanması. `Satir`, yalnızca diyalog sistemiyle ilgili veri taşıdığı için burada tanımlanmıştır.
- **static nested class:** Dış sınıf nesnesine bağlı olmayan iç sınıf.
- **final alan:** Kurucuda atandıktan sonra tekrar değiştirilemez.
- **List:** Koleksiyon arayüzü.
- **Collections.emptyList():** Değiştirilemeyen boş liste döndürür.
- **Arrays.asList(...):** Varargs dizisini liste görünümüne çevirir.
- **new ArrayList<>(...)**: Verilen koleksiyondan değiştirilebilir liste oluşturur.
- **Varargs (`Satir...`)**: Metoda sıfır veya daha fazla `Satir` argümanı göndermeyi sağlar. Derleyici bunları dizi gibi ele alır.

## GamePanel ile bağlantısı

`GamePanel`, `baslat()` ile konuşmayı başlatır, `aktifMi()` ile konuşma var mı kontrol eder, `getAktifSatir()` ile gösterilecek satırı alır, Enter/Space girdisinde `ilerlet()` çağırır. Diyalog tamamlanınca hikâye ilerlemesi `GamePanel.diyalogTamamlandi()` içinde işlenir.
