package tutormind.ui;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import tutormind.core.ProgressSession;
import tutormind.core.QuestionBank;
import tutormind.model.StudentProfile;
import tutormind.storage.ProgressManager;

public final class MainFrame extends JFrame {
    private final JLabel fileStatus = new JLabel();
    private final ProgressSession session;
    private final PracticePanel practice;
    private final ProgressPanel progress;

    public MainFrame() {
        super("TutorMind");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        StudentProfile profile = new StudentProfile();
        QuestionBank bank = QuestionBank.createDefault();
        session = new ProgressSession(profile, new ProgressManager(bank));
        JTabbedPane tabs = new JTabbedPane();
        tabs.setName("mainTabs");
        progress = new ProgressPanel(profile);
        practice = new PracticePanel(bank, profile, this::refreshStatus);
        tabs.addTab("Practice", practice);
        tabs.addTab("Progress", progress);
        tabs.addChangeListener(e -> { progress.refresh(); refreshStatus(); });
        JPanel root = new JPanel(new BorderLayout(6, 6));
        JPanel files = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        JButton save = new JButton("Save progress");
        save.setName("saveProgress");
        JButton load = new JButton("Load progress");
        load.setName("loadProgress");
        fileStatus.setName("fileStatus");
        files.add(save);
        files.add(load);
        root.add(files, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(fileStatus, BorderLayout.SOUTH);
        save.addActionListener(e -> saveProgress());
        load.addActionListener(e -> loadProgress());
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                if (session.isDirty()) {
                    int choice = JOptionPane.showConfirmDialog(MainFrame.this,
                            "Save unsaved attempts before closing?", "Unsaved progress",
                            JOptionPane.YES_NO_CANCEL_OPTION);
                    if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) return;
                    if (choice == JOptionPane.YES_OPTION && !saveProgress()) return;
                }
                dispose();
            }
        });
        setContentPane(root);
        setSize(900, 780);
        setMinimumSize(new java.awt.Dimension(700, 650));
        setLocationRelativeTo(null);
        refreshStatus();
    }

    private JFileChooser chooser() {
        JFileChooser chooser = new JFileChooser(Path.of(System.getProperty("user.dir")).toFile());
        chooser.setFileFilter(new FileNameExtensionFilter("TutorMind progress (*.tutormind)", "tutormind"));
        chooser.setSelectedFile(session.getCurrentFile().orElse(
                Path.of("progress.tutormind").toAbsolutePath()).toFile());
        return chooser;
    }

    private boolean saveProgress() {
        JFileChooser chooser = chooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
        Path target = chooser.getSelectedFile().toPath();
        if (!target.getFileName().toString().endsWith(".tutormind")) {
            target = target.resolveSibling(target.getFileName() + ".tutormind");
        }
        if (Files.exists(target) && JOptionPane.showConfirmDialog(this,
                "Replace the existing file?", "Confirm save", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) return false;
        try {
            session.save(target);
            refreshStatus();
            return true;
        } catch (IOException exception) {
            showFailure("Save failed. No saved baseline was updated.", exception);
            return false;
        }
    }

    private void loadProgress() {
        JFileChooser chooser = chooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        if (session.isDirty() && JOptionPane.showConfirmDialog(this,
                "Loading replaces unsaved attempt history. Continue?", "Load progress",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            session.load(chooser.getSelectedFile().toPath());
            practice.resetAfterLoad();
            progress.refresh();
            refreshStatus();
        } catch (IOException exception) {
            showFailure("Load failed. Current attempts and round were kept.", exception);
        }
    }

    private void showFailure(String message, IOException exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "Progress file error", JOptionPane.ERROR_MESSAGE);
    }

    private void refreshStatus() {
        String file = session.getCurrentFile().map(path -> path.getFileName().toString()).orElse("No file selected");
        fileStatus.setText("  " + file + (session.isDirty() ? " · Unsaved attempts" : " · No unsaved attempts")
                + " · Manual save/load");
        fileStatus.setToolTipText(session.getCurrentFile().map(Path::toString).orElse("Choose Save progress to keep your attempts"));
    }
}
