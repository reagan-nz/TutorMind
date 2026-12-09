package tutormind.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import tutormind.core.QuestionBank;
import tutormind.core.TutorEngine;
import tutormind.core.LearningPlan;
import tutormind.model.*;

public final class PracticePanel extends JPanel {
    private final TutorEngine engine;
    private final LearningPlan plan;
    private final JButton recommended = new JButton("Start recommended practice");
    private final JButton restart = new JButton("Restart round");
    private final JTextArea guidance = textArea(2);
    private final StudentProfile profile;
    private final Runnable onAttempt;
    private final JComboBox<Object> topic = new JComboBox<>();
    private final JComboBox<String> mode = new JComboBox<>(
            new String[]{"Standard practice", "Weak topics first", "Mistake review", "Recommended practice"});
    private final JButton hint = new JButton("Show hint");
    private final JTextArea hintText = textArea(2);
    private final JComboBox<Confidence> confidence = new JComboBox<>(Confidence.values());
    private final JTextArea prompt = textArea(4);
    private final JTextArea feedback = textArea(4);
    private final JTextArea progress = textArea(7);
    private final JLabel position = new JLabel();
    private final JPanel answers = new JPanel(new GridLayout(0, 1, 0, 6));
    private final ButtonGroup group = new ButtonGroup();
    private final List<JRadioButton> choices = new ArrayList<>();
    private final JButton submit = new JButton("Submit answer");
    private final JButton next = new JButton("Next question");

    public PracticePanel(QuestionBank bank, StudentProfile profile) {
        this(bank, profile, () -> { });
    }

    public PracticePanel(QuestionBank bank, StudentProfile profile, Runnable onAttempt) {
        super(new BorderLayout(12, 12));
        this.onAttempt = java.util.Objects.requireNonNull(onAttempt, "onAttempt");
        this.profile = profile;
        this.engine = new TutorEngine(bank, profile);
        this.plan = new LearningPlan(bank, profile);
        mode.setSelectedIndex(3);
        if (!plan.diagnosticComplete()) engine.startDiagnostic();
        else engine.startRecommended();
        recommended.setName("recommended");
        guidance.setName("guidance");
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        topic.addItem("All topics");
        for (Topic value : Topic.values()) topic.addItem(value);
        topic.setName("topic");
        mode.setName("mode");
        mode.setToolTipText("Weak mode uses all topics: unseen first, then lower accuracy. Restart to refresh order.");
        hint.setName("hint");
        hintText.setName("hintText");
        confidence.setName("confidence");
        confidence.setRenderer(new DefaultListCellRenderer() {
            @Override public java.awt.Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? "Rate your confidence" : value,
                        index, selected, focus);
            }
        });
        submit.setName("submit");
        next.setName("next");
        feedback.setName("feedback");
        progress.setName("progress");
        JPanel header = new JPanel(new BorderLayout(8, 8));
        JLabel title = new JLabel("TutorMind: OOP Practice");
        title.setFont(title.getFont().deriveFont(20f));
        header.add(title, BorderLayout.NORTH);
        JPanel filters = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        filters.add(new JLabel("Topic:"));
        filters.add(topic);

        restart.setName("restart");
        filters.add(restart);
        JPanel controls = new JPanel(new GridLayout(0, 1));
        JPanel modes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        modes.add(new JLabel("Mode:"));
        modes.add(mode);
        modes.add(recommended);
        controls.add(modes);
        controls.add(filters);
        header.add(controls, BorderLayout.CENTER);
        header.add(position, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(guidance);
        content.add(prompt);
        content.add(answers);
        JPanel hintActions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        hintActions.add(hint);
        content.add(hintActions);
        content.add(hintText);
        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        actions.add(new JLabel("Confidence:"));
        actions.add(confidence);
        actions.add(submit);
        actions.add(next);
        content.add(actions);
        content.add(feedback);
        JPanel topAligned = new JPanel(new BorderLayout());
        topAligned.add(content, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(topAligned,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
        JPanel summary = new JPanel(new BorderLayout());
        summary.setBorder(BorderFactory.createTitledBorder("Progress (all attempts)"));
        summary.add(progress);
        add(summary, BorderLayout.SOUTH);

        recommended.addActionListener(e -> startRecommendedPractice());
        mode.addActionListener(e -> startRound());
        hint.addActionListener(e -> {
            hintText.setText(engine.showHint());
            hint.setEnabled(false);
        });
        topic.addActionListener(e -> startRound());
        restart.addActionListener(e -> startRound());
        submit.addActionListener(e -> submit());
        next.addActionListener(e -> { engine.nextQuestion(); showQuestion(); });
        showQuestion();
    }

    private static JTextArea textArea(int rows) {
        JTextArea area = new JTextArea(rows, 30);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(UIManager.getFont("Label.font"));
        return area;
    }

    private void startRound() {
        Topic selected = selectedTopic();
        if (!plan.diagnosticComplete()) {
            engine.startDiagnostic();
            showQuestion();
            return;
        }
        boolean weak = mode.getSelectedIndex() == 1 || mode.getSelectedIndex() == 3;
        topic.setEnabled(!weak);
        if (mode.getSelectedIndex() == 3) engine.startRecommended();
        else if (weak) engine.startWeakTopics();
        else if (mode.getSelectedIndex() == 2) {
            if (selected != null) engine.startReview(selected);
            else engine.startReview();
        } else if (selected != null) engine.startTopic(selected);
        else engine.startAll();
        showQuestion();
    }

    /** The chosen topic, or null for "All topics" (the first entry). */
    private Topic selectedTopic() {
        int index = topic.getSelectedIndex();
        return index <= 0 ? null : Topic.values()[index - 1];
    }

    /** A loaded profile invalidates the previous round's submission and hint state. */
    public void resetAfterLoad() { startRound(); }

    /** Main-menu entry: recommended practice (or the diagnostic until it is complete). */
    public void startRecommendedPractice() {
        if (mode.getSelectedIndex() != 3) mode.setSelectedIndex(3);
        else startRound();
    }

    /** Main-menu entry: review pending mistakes (or the diagnostic until it is complete). */
    public void startMistakeReview() {
        if (mode.getSelectedIndex() != 2) mode.setSelectedIndex(2);
        else startRound();
    }

    private void showQuestion() {
        for (JRadioButton choice : choices) group.remove(choice);
        choices.clear();
        answers.removeAll();
        confidence.setSelectedIndex(-1);
        confidence.setEnabled(true);
        prompt.setRows(4);
        feedback.setText("");
        hintText.setText("");
        next.setEnabled(false);
        boolean diagnostic = engine.isDiagnosticMode();
        boolean unlocked = plan.diagnosticComplete();
        mode.setEnabled(unlocked);
        topic.setEnabled(unlocked && mode.getSelectedIndex() != 1 && mode.getSelectedIndex() != 3);
        restart.setEnabled(unlocked);
        recommended.setEnabled(unlocked);
        guidance.setText(diagnostic ? "First-time diagnostic: 2 questions per topic. No hints; each answer shows an explanation."
                : engine.getRecommendationReason());
        var current = engine.getCurrentQuestion();
        submit.setEnabled(current.isPresent());
        hint.setEnabled(current.isPresent() && !diagnostic);
        if (current.isEmpty()) {
            position.setText("Round complete · " + engine.getRoundSize() + " questions");
            if (diagnostic) {
                position.setText("Diagnostic complete. Choose Start recommended practice.");
                prompt.setRows(7);
                prompt.setText(plan.diagnosticSummary());
                guidance.setText("Your results suggest priorities, not a mastery diagnosis. Open Progress for recommendation reasons.");
            } else prompt.setText(engine.isReviewMode()
                    ? "No more pending mistakes in this round. Restart review to refresh the list, or choose another mode."
                    : "No more questions in this round. Choose a topic or restart to practice again.");
            confidence.setEnabled(false);
        } else {
            Question q = current.orElseThrow();
            position.setText("Question " + engine.getPosition() + " / " + engine.getRoundSize()
                    + " · " + q.getTopic() + " · " + q.getId());
            if (diagnostic) position.setText("Diagnostic · "
                    + (plan.diagnosticQuestions().size() - plan.remainingDiagnostic().size())
                    + " / " + plan.diagnosticQuestions().size() + " answered · " + q.getTopic());
            prompt.setText(q.getPrompt());
            for (String answer : q.getAnswerKeys()) {
                JRadioButton button = new JRadioButton(q.getChoiceLabel(answer));
                button.setActionCommand(answer);
                button.setName("answer-" + answer);
                group.add(button);
                choices.add(button);
                answers.add(button);
            }
        }
        updateProgress();
        revalidate();
        repaint();
    }

    private void submit() {
        if (group.getSelection() == null) {
            feedback.setText("Select an answer before submitting. No attempt has been recorded.");
            return;
        }
        if (confidence.getSelectedItem() == null) {
            feedback.setText("Rate your confidence before submitting. No attempt has been recorded.");
            return;
        }
        Question q = engine.getCurrentQuestion().orElseThrow();
        Attempt attempt = engine.submitAnswer(group.getSelection().getActionCommand(),
                (Confidence) confidence.getSelectedItem());
        if (engine.isDiagnosticMode()) position.setText("Diagnostic · "
                + (plan.diagnosticQuestions().size() - plan.remainingDiagnostic().size())
                + " / " + plan.diagnosticQuestions().size() + " answered · " + q.getTopic());
        String result = attempt.correct() ? "Correct!" : "Incorrect. Correct answer: " + q.getCorrectAnswer();
        feedback.setText((engine.isDiagnosticMode() ? "Answer recorded. " : "") + result + "\n" + q.getExplanation());
        submit.setEnabled(false);
        hint.setEnabled(false);
        next.setEnabled(true);
        confidence.setEnabled(false);
        choices.forEach(choice -> choice.setEnabled(false));
        updateProgress();
        onAttempt.run();
        if (engine.isDiagnosticMode() && plan.diagnosticComplete()) {
            engine.nextQuestion();
            showQuestion();
        }
    }

    private void updateProgress() {
        TopicProgress overall = profile.getOverallProgress();
        StringBuilder text = new StringBuilder("Overall: " + format(overall) + "\n");
        for (Topic value : Topic.values()) {
            text.append(value).append(": ").append(format(profile.getTopicProgress(value))).append('\n');
        }
        progress.setText(text.toString());
    }

    private String format(TopicProgress stats) {
        if (stats.attempts() == 0) return "No attempts yet";
        return String.format(Locale.ROOT, "%d / %d correct (%.1f%%) · Confident mistakes: %d",
                stats.correct(), stats.attempts(), stats.accuracy() * 100, stats.confidentMistakes());
    }
}
