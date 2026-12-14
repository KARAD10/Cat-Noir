# OyunDurumu.java — Ekran ve ayar durumları

**Kaynak:** `src/GameFiles/OyunDurumu.java` · 17 satır

| Satırlar | Açıklama |
|---|---|
| 1 | Paket bildirimi. |
| 3-4 | Sınıfın amacı: ana menü, ayarlar ve oyun durumunu tutmak. |
| 5 | `Ekran` enum'u. `ANA_MENU`, `AYARLAR`, `ISIM_GIRISI`, `OYUN` seçenekleri vardır. |
| 7 | Başlangıç ekranı `ANA_MENU` olarak atanır. |
| 8 | Müzik varsayılan olarak açık. |
| 9 | WASD kontrolü varsayılan olarak açık. |
| 11-12 | Ekran bilgisini okumak ve değiştirmek için getter/setter metotları. |
| 13-14 | Müzik ayarını okumak ve değiştirmek. |
| 15-16 | WASD kontrol ayarını okumak ve değiştirmek. |

## Kavramlar

- **enum:** Değişkenin alabileceği sınırlı ve adlandırılmış seçenekleri tanımlar. Ekran adlarını metinle karşılaştırma hatalarını azaltır.
- **Getter:** Bir alanın değerini dışarıya kontrollü biçimde verir. Örnek `getEkran()`.
- **Setter:** Bir alanın değerini değiştirir. Örnek `setEkran(...)`.
- **Encapsulation (kapsülleme):** Alanları `private` tutup erişimi metotlarla sağlama yaklaşımıdır.
- **boolean:** Yalnızca `true` veya `false` değerini tutar.

## Oyuncu adıyla bağlantısı

İsim ekranı bu enum'a 5. satırda eklenmiştir. `GamePanel`, ekranın `ISIM_GIRISI` olup olmadığını kontrol ederek çizim ve klavye davranışını değiştirir. Oyuncunun adı bu sınıfta saklanmaz; burada yalnızca ekran/ayar durumu vardır.
