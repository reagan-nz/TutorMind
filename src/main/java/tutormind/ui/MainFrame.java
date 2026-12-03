package tutormind.ui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import tutormind.core.QuestionBank;
import tutormind.model.StudentProfile;

public final class MainFrame extends JFrame {
    public MainFrame() {
        super("TutorMind");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        StudentProfile profile = new StudentProfile();
        JTabbedPane tabs = new JTabbedPane();
        tabs.setName("mainTabs");
        ProgressPanel progress = new ProgressPanel(profile);
        tabs.addTab("Practice", new PracticePanel(QuestionBank.createDefault(), profile));
        tabs.addTab("Progress", progress);
        tabs.addChangeListener(e -> progress.refresh());
        setContentPane(tabs);
        setSize(900, 720);
        setMinimumSize(new java.awt.Dimension(700, 600));
        setLocationRelativeTo(null);
    }
}
