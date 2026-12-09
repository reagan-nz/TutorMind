package tutormind.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Locale;
import java.util.Objects;
import javax.swing.*;
import tutormind.model.StudentProfile;
import tutormind.model.TopicProgress;

/** Main menu view. It only reads the profile and reports which option the learner chose. */
public final class HomePanel extends JPanel {
    private final StudentProfile profile;
    private final JLabel status = new JLabel();
    private final JButton practice = new JButton("Start practice");
    private final JButton review = new JButton("Review mistakes");
    private final JButton progress = new JButton("View progress summary");

    public HomePanel(StudentProfile profile, Runnable onPractice, Runnable onReview, Runnable onProgress) {
        super(new BorderLayout(12, 12));
        this.profile = Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(onPractice, "onPractice");
        Objects.requireNonNull(onReview, "onReview");
        Objects.requireNonNull(onProgress, "onProgress");
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        JLabel title = new JLabel("TutorMind — Rule-based Java/OOP Tutor");
        title.setFont(title.getFont().deriveFont(22f));
        JLabel subtitle = new JLabel("<html>Practice encapsulation, inheritance, polymorphism, static vs. instance members "
                + "and object references. Hints, explanations, confidence ratings and mistake review help you "
                + "see which topics to study next.</html>");
        JPanel top = new JPanel(new BorderLayout(6, 10));
        top.add(title, BorderLayout.NORTH);
        top.add(subtitle, BorderLayout.CENTER);
        top.add(status, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        practice.setName("menuPractice");
        review.setName("menuReview");
        progress.setName("menuProgress");
        status.setName("menuStatus");
        practice.addActionListener(e -> onPractice.run());
        review.addActionListener(e -> onReview.run());
        progress.addActionListener(e -> onProgress.run());
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 12));
        buttons.add(practice);
        buttons.add(review);
        buttons.add(progress);
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(buttons, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
        refresh();
    }

    /** Updates the short summary and the pending-mistake count shown on the menu. */
    public void refresh() {
        TopicProgress overall = profile.getOverallProgress();
        int pending = profile.getReviewQuestionIds().size();
        status.setText(overall.attempts() == 0 ? "No attempts yet — start with the 10-question diagnostic."
                : String.format(Locale.ROOT, "Overall: %d / %d correct (%.1f%%) · Pending mistakes: %d",
                        overall.correct(), overall.attempts(), overall.accuracy() * 100, pending));
        review.setText(pending == 0 ? "Review mistakes" : "Review mistakes (" + pending + " pending)");
    }
}
