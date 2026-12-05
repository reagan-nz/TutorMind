package tutormind;

import javax.swing.SwingUtilities;
import tutormind.ui.MainFrame;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { new MainFrame().setVisible(true); }
            catch (java.io.IOException exception) {
                javax.swing.JOptionPane.showMessageDialog(null, exception.getMessage(),
                        "TutorMind could not start", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
