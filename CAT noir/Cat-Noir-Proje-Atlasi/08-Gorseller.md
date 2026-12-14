# Gorseller.java — PNG yükleme ve önbellek

**Kaynak:** `src/GameFiles/Gorseller.java` · 44 satır

| Satırlar | Açıklama |
|---|---|
| 1-8 | Paket; Image, File, URL, HashMap/Map ve ImageIO sınıfları. |
| 10-12 | Görseller sınıfı ve dosya adı → Image eşlemesi tutan HashMap. |
| 14-17 | `yukle(dosyaAdi)`: Görsel daha önce yüklendiyse önbellekten döndürür. |
| 19 | Başlangıçta görsel referansını `null` yapar. |
| 20-25 | Dosya adını kontrol eder; Türkçe karakter içeren iki dosyanın arşivde kodlanmış gerçek adını eşler; kaynak yolunu `/png/` olarak kurar. |
| 26-29 | Classpath içindeki kaynağı bulur ve `ImageIO.read()` ile okur. |
| 30-34 | Classpath kaynağı bulunamazsa çalışma klasöründeki `png` dizininde dosyayı arar. |
| 35-37 | Yükleme sırasında hata olursa hata mesajı yazar. |
| 39-41 | Görsel başarıyla yüklendiyse önbelleğe ekler. |
| 42 | Görseli veya yüklenememişse `null` döndürür. |

## Kavramlar

- **Map:** Anahtar-değer eşlemesi. Burada anahtar dosya adı (`String`), değer görsel (`Image`).
- **HashMap:** Map arayüzünün yaygın uygulaması; anahtara göre hızlı erişim sağlar.
- **containsKey():** İstenen dosya adının önbellekte olup olmadığını kontrol eder.
- **get()/put():** Değeri alma / eşlemeye ekleme.
- **Classpath resource:** Uygulama paketine dahil edilen kaynak dosyası.
- **File:** Dosya sistemi üzerindeki dosya yolunu temsil eder.
- **URL:** Kaynağın adresini temsil eder; burada classpath kaynağını okumak için kullanılır.
- **try/catch:** Hata oluşabilecek işlemi kontrol altında çalıştırır. `catch` hatayı yakalar.

## Neden önbellek?

Aynı PNG her karede yeniden diskten okunmasın diye. İlk yüklemeden sonra aynı dosya adı tekrar istenirse `HashMap` içindeki `Image` döndürülür.
