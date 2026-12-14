# Ic mekan yerlesim duzenlemesi

- Polis merkezine iki gorevli eklendi; pano, G tusuyla acilan ayri gorunum olarak baglandi.
- Kafeye temizlik gorevlisi ve tavsan karakteri eklendi.
- Markete kasiyer eklendi.
- Depodaki uc ust hucreye dort cocuk yerlestirildi; orta hucrede iki cocuk bulunur.
- Vroom ofisine kurt karakteri ve sifre notu eklendi. Kurt/kasa alaninda G tusu anahtari envantere ekler.
- Ic mekanlarda masa, raf, kasa ve benzeri buyuk esyalar icin temel carpisma engelleri tanimlandi.
- Gecici alt etkileşim/aciklama kutulari kaldirildi. Oda girisi ve cikisi otomatik esik hareketiyle, otobus G tusuyla calismaya devam eder.
- Ekran goruntulerindeki kirmizi kutular, oklar ve aciklama yazilari yalnizca konum tarifidir; oyuna eklenmez.

Derleme:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/GameFiles/*.java
java -cp out:. GameFiles.Main
```

## Etkilesim, envanter ve delil panosu yamasi

- G ile etkilesim ipucu, yalnizca otobus veya ilgili ic mekan nesnesinin yakininda gosterilir.
- `cocuguneviBtn.png`, `cocugunevHarita.png` ic mekanina baglandi.
- Vroom ofisinde oyuncu alt orta kisimda baslar; masa engeli kisaltildi.
- `kasasifre.png`, G ile alindiginda envantere eklenir. Envanterde secilince %50 buyutulmus gorunum acilir ve ESC ile kapatilir.
- Kurt tutuklandiginda `GamePanel.kurtTutuklandi()` cagrilmalidir. Bu metot kurt gorselini ve ona ait engeli kaldirir; boylece kasa tarafina ulasilabilir.
- Polis panosu, sol tarafta pano ve sag tarafta envanter olacak sekilde acilir. On adet gorunmez yuva esya kabul eder; esyalar tiklanarak envanter ile pano arasinda tasinir.

Derleme dogrulamasi: `javac -encoding UTF-8 -d out src/GameFiles/*.java`
