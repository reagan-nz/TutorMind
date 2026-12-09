package tutormind.ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import tutormind.core.*;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class PracticePanelTest {
    private Component find(Container root, String name) {
        for (Component c : root.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container child) { Component found = find(child, name); if (found != null) return found; }
        }
        return null;
    }
    /** Choosing an answer in these tests also rates confidence, which the panel requires. */
    private void click(Container p, String name) {
        ((AbstractButton) find(p, name)).doClick();
        if (name.startsWith("answer-")) ((JComboBox<?>) find(p, "confidence")).setSelectedItem(Confidence.SOMEWHAT_SURE);
    }
    private void completed(StudentProfile profile) {
        for (Question q : new LearningPlan(QuestionBank.createDefault(), profile).diagnosticQuestions()) {
            profile.recordAttempt(new Attempt(q.getId(), q.getTopic(), q.getCorrectAnswer(), true,
                    Confidence.VERY_SURE, false, false, true));
        }
    }

    @Test
    void freshDiagnosticLocksModesAndHintsRejectsBlankAndPreventsDuplicateSubmit() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile(); int[] saved = {0};
            PracticePanel p = new PracticePanel(QuestionBank.createDefault(), profile, () -> saved[0]++);
            for (String name : List.of("mode", "topic", "restart", "hint", "recommended", "next")) assertFalse(find(p, name).isEnabled(), name);
            click(p, "submit");
            assertTrue(profile.getAttemptHistory().isEmpty());
            assertEquals(0, saved[0]);
            click(p, "answer-A"); click(p, "submit"); click(p, "submit");
            assertEquals(1, saved[0]);
            assertEquals(1, profile.getAttemptHistory().size());
            assertTrue(profile.getAttemptHistory().get(0).diagnostic());
            assertFalse(profile.getAttemptHistory().get(0).usedHint());
            assertTrue(((JTextArea) find(p, "feedback")).getText().contains("Answer recorded"));
            click(p, "next");
            assertNotNull(find(p, "answer-false"));
        });
    }

    @Test
    void diagnosticCompletesUnlocksResultsAndRecommendedPractice() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile(); QuestionBank bank = QuestionBank.createDefault();
            PracticePanel p = new PracticePanel(bank, profile);
            var exam = new LearningPlan(bank, profile).diagnosticQuestions();
            for (int i = 0; i < exam.size(); i++) {
                click(p, "answer-" + exam.get(i).getCorrectAnswer()); click(p, "submit");
                if (i < exam.size() - 1) click(p, "next");
            }
            assertEquals(10, profile.getAttemptHistory().size());
            assertTrue(new LearningPlan(bank, profile).diagnosticComplete());
            assertTrue(find(p, "mode").isEnabled());
            assertTrue(find(p, "recommended").isEnabled());
            assertFalse(find(p, "submit").isEnabled());
            click(p, "recommended");
            assertTrue(find(p, "submit").isEnabled());
            assertTrue(find(p, "hint").isEnabled());
            assertFalse(((JTextArea) find(p, "guidance")).getText().isBlank());
        });
    }

    @Test
    void reopeningResumesNextDiagnosticWithoutDuplicatingHistory() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "B", true, Confidence.NOT_SURE, false, false, true));
            PracticePanel p = new PracticePanel(QuestionBank.createDefault(), profile);
            assertNotNull(find(p, "answer-false"));
            click(p, "answer-false"); click(p, "submit");
            assertEquals("ENC-02", profile.getAttemptHistory().get(1).questionId());
            assertEquals(2, profile.getAttemptHistory().size());
        });
    }

    @Test
    void unlockedHintReviewAndIndependentResolutionPreserveStats() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile(); completed(profile);
            PracticePanel p = new PracticePanel(QuestionBank.createDefault(), profile);
            ((JComboBox<?>) find(p, "mode")).setSelectedItem("Standard practice");
            click(p, "hint"); click(p, "answer-A"); click(p, "submit");
            assertTrue(profile.getAttemptHistory().get(10).usedHint());
            ((JComboBox<?>) find(p, "mode")).setSelectedItem("Mistake review");
            click(p, "hint"); click(p, "answer-B"); click(p, "submit");
            assertEquals(List.of("ENC-01"), profile.getReviewQuestionIds());
            click(p, "restart"); click(p, "answer-B"); click(p, "submit");
            assertTrue(profile.getReviewQuestionIds().isEmpty());
            assertEquals(13, profile.getAttemptHistory().size());
        });
    }

    @Test
    void clearedHistoryReturnsToLockedDiagnosticAndResetsHintSelection() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile(); completed(profile);
            PracticePanel p = new PracticePanel(QuestionBank.createDefault(), profile);
            click(p, "hint");
            profile.replaceAttempts(List.of()); p.resetAfterLoad();
            assertTrue(((JTextArea) find(p, "hintText")).getText().isEmpty());
            assertFalse(find(p, "mode").isEnabled());
            assertFalse(find(p, "hint").isEnabled());
            assertTrue(find(p, "submit").isEnabled());
            assertFalse(((JRadioButton) find(p, "answer-A")).isSelected());
        });
    }

    @Test
    void submissionRequiresAnExplicitConfidenceRating() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            PracticePanel p = new PracticePanel(QuestionBank.createDefault(), profile);
            assertNull(((JComboBox<?>) find(p, "confidence")).getSelectedItem());
            ((AbstractButton) find(p, "answer-A")).doClick();
            click(p, "submit");
            assertTrue(profile.getAttemptHistory().isEmpty());
            assertTrue(((JTextArea) find(p, "feedback")).getText().contains("confidence"));
            ((JComboBox<?>) find(p, "confidence")).setSelectedItem(Confidence.VERY_SURE);
            click(p, "submit");
            assertEquals(Confidence.VERY_SURE, profile.getAttemptHistory().get(0).confidence());
        });
    }

    @Test
    void diagnosticAnswersShowTheConceptExplanationImmediately() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            QuestionBank bank = QuestionBank.createDefault();
            PracticePanel p = new PracticePanel(bank, new StudentProfile());
            click(p, "answer-A"); click(p, "submit");
            String text = ((JTextArea) find(p, "feedback")).getText();
            assertTrue(text.contains("Answer recorded"));
            assertTrue(text.contains(bank.getById("ENC-01").orElseThrow().getExplanation()));
        });
    }

    @Test
    void menuEntryPointsOpenReviewAndRecommendedRounds() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile(); completed(profile);
            profile.recordAttempt(new Attempt("POL-01", Topic.POLYMORPHISM, "A", false, Confidence.VERY_SURE));
            PracticePanel p = new PracticePanel(QuestionBank.createDefault(), profile);
            p.startMistakeReview();
            assertEquals("Mistake review", ((JComboBox<?>) find(p, "mode")).getSelectedItem());
            assertTrue(find(p, "submit").isEnabled());
            p.startRecommendedPractice();
            assertEquals("Recommended practice", ((JComboBox<?>) find(p, "mode")).getSelectedItem());
        });
    }

    @Test
    void emptyBankHasNoActionableQuestion() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PracticePanel p = new PracticePanel(new QuestionBank(List.of()), new StudentProfile());
            assertFalse(find(p, "submit").isEnabled()); assertFalse(find(p, "next").isEnabled());
        });
    }
}
