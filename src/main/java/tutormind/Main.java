package tutormind;

import javax.swing.SwingUtilities;
import tutormind.ui.MainFrame;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
