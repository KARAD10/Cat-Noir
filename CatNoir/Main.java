package GameFiles;

import java.awt.Dimension;
import java.awt.Toolkit;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame pencere = new JFrame("Cat Noir");
            GamePanel panel = new GamePanel();
            int boyut = Math.min(Toolkit.getDefaultToolkit().getScreenSize().height - 100, 1000);
            panel.setPreferredSize(new Dimension(boyut, boyut));
            pencere.add(panel);
            pencere.pack();
            pencere.setLocationRelativeTo(null);
            pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            pencere.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
