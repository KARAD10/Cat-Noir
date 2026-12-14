# HikayeAkisi.java — Görev sırasını tutan durum makinesi

**Kaynak:** `src/GameFiles/HikayeAkisi.java` · 42 satır

| Satırlar | Açıklama |
|---|---|
| 1 | Paket bildirimi. |
| 3-6 | Sınıfın amacını açıklayan yorum. Olaylar sıralı; önceki olay tamamlanmadan sonraki aşama açılmaz. |
| 7 | Hikâye akışı sınıfı. |
| 8-25 | `Asama` enum'u. Komşu 1'den başlayıp çocukların kurtarılması ve `TAMAMLANDI` aşamasına kadar sıralı hikâye aşamalarını tanımlar. |
| 27 | Başlangıç aşaması `KOMSU_1`. |
| 29 | Mevcut aşamayı döndürür. |
| 31-33 | `ilerle(beklenen, sonraki)`: Mevcut aşama beklenen aşamaya eşitse sonraki aşamaya geçer. Değilse hiçbir şey yapmaz. |
| 35-37 | `enAz(hedef)`: Enum sırasına göre mevcut aşama hedef aşamaya eşit veya ileride mi kontrol eder. |
| 39 | Hikâye `TAMAMLANDI` aşamasında mı kontrol eder. |
| 41 | Hikâyeyi ilk aşamaya döndürür. |

## Kavramlar

- **Durum makinesi:** Sistem, tanımlı durumlardan yalnızca birinde bulunur ve belirli koşullarda başka duruma geçer. Hikâye aşamaları bunun basit örneğidir.
- **enum:** Aşama adlarını sabit seçenekler hâlinde tanımlar.
- **ordinal():** Enum sabitinin tanımlandığı sıra numarasını verir. Bu nedenle enum sırasını değiştirmek `enAz()` davranışını etkiler.
- **==:** Enum sabitleri için doğrudan karşılaştırma uygundur.

## Dikkat

`enAz()` aşama sırasını `ordinal()` ile karşılaştırır. Enum'a yeni aşama eklenirse veya mevcut aşamalar yeniden sıralanırsa bu karşılaştırmanın anlamı değişebilir. Aşama sırasını değiştirmek yalnızca görünüşte bir düzenleme değildir.
