# Main.java — Programın giriş noktası

**Kaynak:** `src/GameFiles/Main.java` · 28 satır

| Satırlar | Ne yapıyor? |
|---|---|
| 1 | `GameFiles` paketini belirtir. Aynı paketteki sınıflar bu paket adı altında toplanır. |
| 3-5 | Swing pencere sınıfını, arayüz iş parçacığına iş göndermeyi ve pencere kapanış davranışını içe aktarır. |
| 8 | Uygulamanın başlangıç sınıfını tanımlar. |
| 9-11 | `private Main()` kurucusu dışarıdan `new Main()` yapılmasını engeller. Bu sınıftan nesne üretmeye gerek yoktur; yalnızca statik `main` kullanılır. |
| 13 | `public static void main(String[] args)` Java uygulamasının standart başlangıç metodudur. `args`, komut satırından gelen parametre dizisidir; bu projede kullanılmıyor. |
| 14 | Uygulama kapanırken `MuzikYonetici.kapat()` çağrılması için JVM kapanış kancası ekler. `MuzikYonetici::kapat`, metoda referans biçimidir. |
| 15 | `SwingUtilities.invokeLater(...)`, pencere oluşturma işini Swing'in Event Dispatch Thread adlı arayüz iş parçacığına gönderir. |
| 16 | Başlığı `Cat Noir` olan pencere oluşturur. |
| 17 | Oyunun ana panelini oluşturur. Bu nesnenin kurucusu haritaları, iç mekânları ve oyun Timer'ını da hazırlar. |
| 19 | Pencerenin X düğmesiyle kapatılınca uygulamanın sonlanmasını ayarlar. |
| 20 | `GamePanel` nesnesini pencerenin içerik alanı yapar. |
| 21 | `pack()` pencere boyutunu panelin tercih edilen boyutuna göre ayarlar. |
| 22 | Pencereyi ekranın ortasına yerleştirir. |
| 23 | Pencerenin yeniden boyutlandırılmasını kapatır. |
| 24 | Pencereyi görünür yapar. |
| 25 | Klavye girdisinin oyun paneline gelebilmesi için panelden odak ister. |

## Kavramlar

- **Sınıf (class):** Nesne üretmek için kullanılan tanım/şablon. `Main` uygulama başlangıç sınıfıdır.
- **Kurucu (constructor):** Sınıfla aynı adlı, nesne oluşturulurken çalışan özel metot. `Main()` private olduğu için dışarıdan çağrılamaz.
- **static:** Metodun bir nesne örneğine değil sınıfın kendisine ait olduğunu belirtir. Java `main` metodunu nesne oluşturmadan çağırır.
- **JFrame:** Swing'in pencere bileşeni.
- **Lambda (`() -> { ... }`):** Bir fonksiyona/metoda kısa davranış bloğu vermeyi sağlar.
- **Kapanış kancası:** JVM kapanırken çalıştırılması istenen temizleme kodudur. Burada müzik sürecini kapatmak için kullanılır.

## Bu dosyanın yapmadıkları

Harita çizmez, karakter hareket ettirmez, hikâyeyi ilerletmez. Bunlar `GamePanel` ve ilgili sınıfların işidir.
