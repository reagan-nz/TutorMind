package tutormind.ui;

import java.awt.BorderLayout;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import tutormind.model.*;
import tutormind.core.QuestionBank;
import tutormind.core.LearningPlan;

/** Read-only view of the same profile used by practice; no separate statistics store. */
public final class ProgressPanel extends JPanel {
    private final StudentProfile profile;
    private final LearningPlan plan;
    private final JTextArea recommendations = new JTextArea(8, 30);
    private final JTextArea summary = new JTextArea(6, 30);
    private final DefaultTableModel topics = readOnlyModel(
            new String[]{"Topic", "Attempts", "Correct", "Accuracy", "Confident mistakes"});
    private final DefaultTableModel history = readOnlyModel(
            new String[]{"Question", "Answer", "Result", "Confidence", "Hint used", "Review", "Diagnostic"});

    public ProgressPanel(StudentProfile profile) {
        this(profile, QuestionBank.createDefault());
    }

    public ProgressPanel(StudentProfile profile, QuestionBank bank) {
        super(new BorderLayout(10, 10));
        this.plan = new LearningPlan(bank, profile);
        this.profile = java.util.Objects.requireNonNull(profile, "profile");
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setOpaque(false);
        summary.setName("progressSummary");
        summary.setFont(UIManager.getFont("Label.font"));
        JPanel overview = new JPanel(new BorderLayout(6, 6));
        overview.add(summary, BorderLayout.NORTH);
        recommendations.setEditable(false);
        recommendations.setLineWrap(true);
        recommendations.setWrapStyleWord(true);
        recommendations.setFont(UIManager.getFont("Label.font"));
        recommendations.setName("recommendations");
        JScrollPane recommendationScroll = new JScrollPane(recommendations);
        recommendationScroll.setBorder(BorderFactory.createTitledBorder("Learning priorities"));
        overview.add(recommendationScroll, BorderLayout.CENTER);
        add(overview, BorderLayout.NORTH);
        JTable topicTable = new JTable(topics);
        topicTable.setName("topicStats");
        int[] topicWidths = {190, 75, 70, 130, 145};
        for (int i = 0; i < topicWidths.length; i++) {
            topicTable.getColumnModel().getColumn(i).setPreferredWidth(topicWidths[i]);
        }
        JTable historyTable = new JTable(history);
        historyTable.setName("attemptHistory");
        int[] widths = {90, 60, 85, 130, 70, 65, 85};
        for (int i = 0; i < widths.length; i++) historyTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        historyTable.setAutoCreateRowSorter(true);
        JPanel tables = new JPanel(new java.awt.GridLayout(2, 1, 10, 10));
        JScrollPane topicScroll = new JScrollPane(topicTable);
        topicScroll.setBorder(BorderFactory.createTitledBorder("By topic"));
        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Attempt history (oldest first)"));
        tables.add(topicScroll);
        tables.add(historyScroll);
        add(tables, BorderLayout.CENTER);
        add(new JLabel("Accuracy includes diagnostic, hint and review attempts. Changes save automatically."),
                BorderLayout.SOUTH);
        refresh();
    }

    private static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    public void refresh() {
        TopicProgress all = profile.getOverallProgress();
        var attempts = profile.getAttemptHistory();
        String accuracy = all.attempts() == 0 ? "No attempts yet"
                : String.format(Locale.ROOT, "%.1f%%", all.accuracy() * 100);
        summary.setText(String.format(Locale.ROOT,
                "Overall: %d / %d correct · %s · Confident mistakes: %d%nHint-assisted attempts: %d · Review attempts: %d%nPending mistakes: %s",
                all.correct(), all.attempts(), accuracy, all.confidentMistakes(),
                attempts.stream().filter(Attempt::usedHint).count(),
                attempts.stream().filter(Attempt::reviewMode).count(),
                profile.getReviewQuestionIds().isEmpty() ? "None" : String.join(", ", profile.getReviewQuestionIds())));
        StringBuilder suggestions = new StringBuilder(plan.diagnosticSummary());
        if (!plan.diagnosticComplete()) suggestions.append("Complete the diagnostic to unlock practice.\n");
        else for (var recommendation : plan.recommendations()) {
            suggestions.append(recommendation.question().getId()).append(" — ")
                    .append(recommendation.reason()).append('\n');
        }
        recommendations.setText(suggestions.toString());
        recommendations.setCaretPosition(0);
        topics.setRowCount(0);
        for (Topic topic : Topic.values()) {
            TopicProgress stats = profile.getTopicProgress(topic);
            topics.addRow(new Object[]{topic, stats.attempts(), stats.correct(),
                    stats.attempts() == 0 ? "No attempts yet"
                            : String.format(Locale.ROOT, "%.1f%%", stats.accuracy() * 100),
                    stats.confidentMistakes()});
        }
        history.setRowCount(0);
        for (Attempt attempt : attempts) {
            history.addRow(new Object[]{attempt.questionId(), attempt.answer(),
                    attempt.correct() ? "Correct" : "Incorrect", attempt.confidence(),
                    attempt.usedHint() ? "Yes" : "No", attempt.reviewMode() ? "Yes" : "No", attempt.diagnostic() ? "Yes" : "No"});
        }
    }
}
