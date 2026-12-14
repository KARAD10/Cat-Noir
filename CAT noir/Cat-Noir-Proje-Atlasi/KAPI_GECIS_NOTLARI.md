# Kapi ve ic mekan duzenlemesi

- Ic mekanlarin cevresindeki bos alan artik siyah arka planla gosterilir.
- Kacakcilik Deposu ic mekan basligi `DEPO` olarak kisaltildi.
- Depo ic mekan cikisi sol alt koseye tasindi.
- Vroom Ofisi ic mekan cikisi alt orta bolgeye tasindi.
- Ic mekandan cikis, G tusu yerine cikis esigine yuruyerek yapilir.
- Dis binalara giris, binanin alt cephesindeki kapi esigine yuruyerek yapilir.
- G tusu otobus gibi harita nesneleriyle etkilesim icin korunur.
- Binadan ciktiktan sonra kapi tetikleyicisi, oyuncu esikten uzaklasana kadar kilitlenir; boylece aninda yeniden iceri girmez.
- Oyun ust bilgi paneli genisletildi.

Derleme:
    javac -encoding UTF-8 -d out src/GameFiles/*.java
    java -cp out:. GameFiles.Main
