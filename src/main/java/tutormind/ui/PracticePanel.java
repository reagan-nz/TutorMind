package tutormind.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import tutormind.core.QuestionBank;
import tutormind.core.TutorEngine;
import tutormind.model.*;

public final class PracticePanel extends JPanel {
    private final TutorEngine engine;
    private final StudentProfile profile;
    private final JComboBox<Object> topic = new JComboBox<>();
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
        super(new BorderLayout(12, 12));
        this.profile = profile;
        this.engine = new TutorEngine(bank, profile);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        topic.addItem("All topics");
        for (Topic value : Topic.values()) topic.addItem(value);
        topic.setName("topic");
        confidence.setName("confidence");
        submit.setName("submit");
        next.setName("next");
        feedback.setName("feedback");
        progress.setName("progress");
        JPanel header = new JPanel(new BorderLayout(8, 8));
        JLabel title = new JLabel("TutorMind — OOP Practice");
        title.setFont(title.getFont().deriveFont(20f));
        header.add(title, BorderLayout.NORTH);
        JPanel filters = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        filters.add(new JLabel("Topic:"));
        filters.add(topic);
        JButton restart = new JButton("Restart round");
        restart.setName("restart");
        filters.add(restart);
        header.add(filters, BorderLayout.CENTER);
        header.add(position, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(prompt);
        content.add(answers);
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
        summary.setBorder(BorderFactory.createTitledBorder("Progress — current app session (not saved)"));
        summary.add(progress);
        add(summary, BorderLayout.SOUTH);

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
        Object selected = topic.getSelectedItem();
        if (selected instanceof Topic value) engine.startTopic(value);
        else engine.startAll();
        showQuestion();
    }

    private void showQuestion() {
        for (JRadioButton choice : choices) group.remove(choice);
        choices.clear();
        answers.removeAll();
        confidence.setSelectedItem(Confidence.NOT_SURE);
        confidence.setEnabled(true);
        feedback.setText("");
        next.setEnabled(false);
        var current = engine.getCurrentQuestion();
        submit.setEnabled(current.isPresent());
        if (current.isEmpty()) {
            position.setText("Round complete · " + engine.getRoundSize() + " questions");
            prompt.setText("No more questions in this round. Choose a topic or restart to practice again.");
            confidence.setEnabled(false);
        } else {
            Question q = current.orElseThrow();
            position.setText("Question " + engine.getPosition() + " / " + engine.getRoundSize()
                    + " · " + q.getTopic() + " · " + q.getId());
            prompt.setText(q.getPrompt());
            List<String> labels = q instanceof MultipleChoiceQuestion mc ? mc.getOptions() : List.of("True", "False");
            for (int i = 0; i < labels.size(); i++) {
                String answer = q instanceof MultipleChoiceQuestion ? String.valueOf((char) ('A' + i))
                        : labels.get(i).toLowerCase(Locale.ROOT);
                String label = q instanceof MultipleChoiceQuestion ? answer + ". " + labels.get(i) : labels.get(i);
                JRadioButton button = new JRadioButton(label);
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
        Question q = engine.getCurrentQuestion().orElseThrow();
        Attempt attempt = engine.submitAnswer(group.getSelection().getActionCommand(),
                (Confidence) confidence.getSelectedItem());
        feedback.setText((attempt.correct() ? "Correct!" : "Incorrect. Correct answer: " + q.getCorrectAnswer())
                + "\n" + q.getExplanation());
        submit.setEnabled(false);
        next.setEnabled(true);
        confidence.setEnabled(false);
        choices.forEach(choice -> choice.setEnabled(false));
        updateProgress();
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
