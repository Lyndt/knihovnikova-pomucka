package cz.knihovna;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            KnihovnaFrame frame = new KnihovnaFrame(new KnihovnaService(new KnihovnaRepository()));
            frame.setVisible(true);
        });
    }
}
