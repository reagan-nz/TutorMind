package tutormind.ui;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.*;
import tutormind.core.QuestionBank;
import tutormind.model.StudentProfile;
import tutormind.storage.*;

public final class MainFrame extends JFrame {
    private final JLabel fileStatus = new JLabel();
    private final JButton retry = new JButton("Retry save");
    private final AutoSaveStore store;
    private final HomePanel home;
    private final PracticePanel practice;
    private final ProgressPanel progress;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame() throws IOException { this(AutoSaveStore.defaultPath()); }

    /** An explicit file is useful for isolated desktop tests. */
    public MainFrame(Path file) throws IOException {
        super("TutorMind");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        StudentProfile profile = new StudentProfile();
        QuestionBank bank = QuestionBank.createDefault();
        store = new AutoSaveStore(file, profile, new ProgressManager(bank));
        try {
            try { store.open(); }
            catch (IOException exception) {
                if (!store.canReset() || JOptionPane.showConfirmDialog(this,
                        "Saved progress could not be loaded. The original file is unchanged.\n"
                        + "Clear this file and start a new diagnostic?\n" + exception.getMessage(),
                        "Cannot load progress", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) throw exception;
                store.clear();
            }
        } catch (IOException exception) { dispose(); throw exception; }
        tabs.setName("mainTabs");
        progress = new ProgressPanel(profile, bank);
        practice = new PracticePanel(bank, profile, this::saveNow);
        home = new HomePanel(profile, this::openPractice, this::openReview, this::openProgress);
        tabs.addTab("Main Menu", home);
        tabs.addTab("Practice", practice);
        tabs.addTab("Progress", progress);
        tabs.addChangeListener(e -> { progress.refresh(); home.refresh(); refreshStatus(); });
        JPanel root = new JPanel(new BorderLayout(6, 6));
        JPanel tools = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        JLabel automatic = new JLabel("Automatic progress saving");
        JButton clear = new JButton("Clear all learning records");
        clear.setName("clearRecords");
        retry.setName("retrySave");
        fileStatus.setName("fileStatus");
        tools.add(automatic);
        tools.add(retry);
        tools.add(clear);
        root.add(tools, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(fileStatus, BorderLayout.SOUTH);
        retry.addActionListener(e -> saveNow());
        clear.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,
                    "Delete all saved and current learning records and restart the diagnostic?\nThis cannot be undone.",
                    "Clear learning records", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                store.clear();
                practice.resetAfterLoad();
                progress.refresh();
                home.refresh();
                tabs.setSelectedComponent(practice);
                refreshStatus();
            } catch (IOException exception) { showFailure(exception); }
        });
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                if (store.isDirty() && !saveNow() && JOptionPane.showConfirmDialog(MainFrame.this,
                        "Saving failed. Close anyway and lose unsaved attempts?", "Unsaved progress",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                dispose();
            }
        });
        setContentPane(root);
        setSize(950, 850);
        setMinimumSize(new java.awt.Dimension(760, 700));
        setLocationRelativeTo(null);
        refreshStatus();
    }

    private void openPractice() {
        practice.startRecommendedPractice();
        tabs.setSelectedComponent(practice);
    }

    private void openReview() {
        practice.startMistakeReview();
        tabs.setSelectedComponent(practice);
    }

    private void openProgress() {
        tabs.setSelectedComponent(progress);
    }

    private boolean saveNow() {
        try { store.save(); refreshStatus(); return true; }
        catch (IOException exception) { showFailure(exception); return false; }
    }

    private void showFailure(IOException exception) {
        refreshStatus();
        fileStatus.setText("  NOT SAVED — keep this window open and retry");
        JOptionPane.showMessageDialog(this,
                "Automatic saving failed. Current attempts remain in memory.\n" + exception.getMessage(),
                "Progress storage error", JOptionPane.ERROR_MESSAGE);
    }

    private void refreshStatus() {
        fileStatus.setText(store.isDirty() ? "  Unsaved attempts — retry saving before closing"
                : "  Progress saved automatically · resumes next time");
        fileStatus.setToolTipText(store.getFile().toString());
        retry.setEnabled(store.isDirty());
    }

    @Override public void dispose() {
        if (store != null) {
            try { store.close(); }
            catch (IOException exception) { System.err.println("Could not release progress file: " + exception.getMessage()); }
        }
        super.dispose();
    }
}
