package GameFiles;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Cat Noir oyununun baslangic sinifi. */
public class Main {
    private Main() {
        // Ana siniftan nesne uretilmesine gerek yok.
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(MuzikYonetici::kapat));
        SwingUtilities.invokeLater(() -> {
            JFrame pencere = new JFrame("Cat Noir");
            GamePanel oyunPaneli = new GamePanel();

            pencere.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            pencere.setContentPane(oyunPaneli);
            pencere.pack();
            pencere.setLocationRelativeTo(null);
            pencere.setResizable(false);
            pencere.setVisible(true);
            oyunPaneli.requestFocusInWindow();
        });
    }
}
