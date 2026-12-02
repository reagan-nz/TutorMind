package tutormind.ui;

import javax.swing.JFrame;
import tutormind.core.QuestionBank;
import tutormind.model.StudentProfile;

public final class MainFrame extends JFrame {
    public MainFrame() {
        super("TutorMind");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new PracticePanel(QuestionBank.createDefault(), new StudentProfile()));
        setSize(900, 720);
        setMinimumSize(new java.awt.Dimension(700, 600));
        setLocationRelativeTo(null);
    }
}
