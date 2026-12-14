# Bina.java — Haritadaki bina ve geçiş nesnesi

**Kaynak:** `src/GameFiles/Bina.java` · 88 satır

| Satırlar | Açıklama |
|---|---|
| 1-5 | Paket ve çizim/resim/dikdörtgen sınıfları. |
| 7-8 | Harita üzerindeki bina, araç veya geçiş noktasını temsil eden sınıf. |
| 9-15 | Nesnenin adı, görsel dosyası, kapladığı alan, hedef harita, aktiflik, görseli çizme seçeneği ve giriş alanı. |
| 17-20 | Kısa kurucu. Aktif ve görünür varsayılan değerleri `true` olan diğer kurucuyu çağırır. |
| 22-37 | Asıl kurucu. Parametreleri alanlara atar ve binanın alt cephesinde kapı giriş dikdörtgeni hesaplar. |
| 39-45 | Görseli çizme. Görsel kapalıysa veya dosya adı yoksa metottan çıkar. Yükleme başarılıysa `drawImage` çağırır. |
| 47-51 | Oyuncu dikdörtgeni binanın çevresindeki genişletilmiş etkileşim alanıyla kesişiyor mu kontrol eder. |
| 53-64 | Binanın çarpışma alanını kapı boşluğu bırakacak şekilde hesaplar. |
| 66-69 | Oyuncu kapı giriş alanında mı kontrol eder. Hedef haritası olmayan nesneler ve adı `Otobus` olan nesneler bina kapısı gibi iç mekâna sokulmaz. |
| 71-73 | Giriş alanının kopyasını döndürür. |
| 75-78 | Görsel adı, bina adı, hedef harita ve bina alanı için getter metotları. |
| 79-85 | Derinlik çizimi için taban Y koordinatını verir. Ev1/Ev3 için PNG şeffaflığına göre özel değer kullanır. |
| 86-87 | Aktiflik bilgisini okur/değiştirir. |

## İki kurucu neden var?

İlk kurucu daha az parametre ister ve varsayılan olarak binayı aktif/görünür yapar. İkinci kurucu, örneğin geminin görünür ama başlangıçta etkileşime kapalı olabilmesi gibi özel durumları tanımlar.

`this(...)` aynı sınıftaki başka bir kurucuyu çağırır. Bu çağrı kurucunun ilk işlemi olmalıdır.

## Kavramlar

- **Constructor overload:** Aynı sınıfta farklı parametre listeli kurucular.
- **this:** Mevcut nesnenin alan/metotlarına erişir; `this(...)` başka kurucuyu çağırır.
- **Math.min/max:** Giriş genişliğini belli aralıkta tutar.
- **Rectangle kopyası:** `new Rectangle(alan)` dışarıya iç dikdörtgenin doğrudan değiştirilmesini önleyen kopya üretir.
- **equals():** İçerik/değer eşitliği için kullanılır. String karşılaştırmalarında `==` yerine genellikle `.equals()` seçilir.
