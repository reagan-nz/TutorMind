package tutormind.ui;

import java.awt.Component;
import java.awt.Container;
import java.util.List;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import tutormind.core.QuestionBank;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class PracticePanelTest {
    private Component find(Container root, String name) {
        for (Component c : root.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container child) {
                Component found = find(child, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void click(Container panel, String name) {
        ((AbstractButton) find(panel, name)).doClick();
    }

    @Test
    void exercisesSubmissionValidationFeedbackAndRoundCompletionOnEdt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            PracticePanel panel = new PracticePanel(QuestionBank.createDefault(), profile);
            assertFalse(find(panel, "next").isEnabled());
            click(panel, "submit");
            assertTrue(profile.getAttemptHistory().isEmpty());
            assertTrue(((JTextArea) find(panel, "feedback")).getText().contains("Select an answer"));
            ((JComboBox<?>) find(panel, "confidence")).setSelectedItem(Confidence.VERY_SURE);
            click(panel, "answer-A");
            click(panel, "submit");
            assertEquals(new TopicProgress(1, 0, 1), profile.getOverallProgress());
            assertTrue(((JTextArea) find(panel, "feedback")).getText().contains("Correct answer: B"));
            assertFalse(find(panel, "answer-B").isEnabled());
            assertFalse(find(panel, "submit").isEnabled());
            click(panel, "submit");
            assertEquals(1, profile.getAttemptHistory().size());
            click(panel, "next");
            assertFalse(find(panel, "next").isEnabled());
            assertFalse(((JRadioButton) find(panel, "answer-true")).isSelected());
            assertFalse(((JRadioButton) find(panel, "answer-false")).isSelected());
            click(panel, "answer-false");
            click(panel, "submit");
            assertTrue(((JTextArea) find(panel, "feedback")).getText().startsWith("Correct!"));
            assertEquals(new TopicProgress(2, 1, 1), profile.getOverallProgress());
            assertTrue(((JTextArea) find(panel, "progress")).getText().contains("50.0%"));
            ((JComboBox<?>) find(panel, "topic")).setSelectedItem(Topic.INHERITANCE);
            click(panel, "answer-B"); click(panel, "submit"); click(panel, "next");
            click(panel, "answer-false"); click(panel, "submit"); click(panel, "next");
            assertFalse(find(panel, "submit").isEnabled());
            assertFalse(find(panel, "next").isEnabled());
            click(panel, "restart");
            assertNotNull(find(panel, "answer-A"));
            assertTrue(find(panel, "submit").isEnabled());
            assertEquals(4, profile.getAttemptHistory().size());
        });
    }

    @Test
    void emptyBankDisablesSubmission() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PracticePanel panel = new PracticePanel(new QuestionBank(List.of()), new StudentProfile());
            assertFalse(find(panel, "submit").isEnabled());
            assertFalse(find(panel, "next").isEnabled());
        });
    }

    @Test
    void hintAndReviewFlowTracksFlagsAndClearsOnlyIndependentSuccess() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            PracticePanel panel = new PracticePanel(QuestionBank.createDefault(), profile);
            click(panel, "hint");
            assertFalse(find(panel, "hint").isEnabled());
            assertFalse(((JTextArea) find(panel, "hintText")).getText().isBlank());
            assertTrue(profile.getAttemptHistory().isEmpty());
            click(panel, "answer-A"); click(panel, "submit");
            assertTrue(profile.getAttemptHistory().get(0).usedHint());
            assertFalse(find(panel, "hint").isEnabled());
            ((JComboBox<?>) find(panel, "mode")).setSelectedItem("Mistake review");
            assertTrue(((JTextArea) find(panel, "hintText")).getText().isEmpty());
            click(panel, "hint"); click(panel, "answer-B"); click(panel, "submit");
            assertTrue(profile.getAttemptHistory().get(1).reviewMode());
            assertEquals(List.of("ENC-01"), profile.getReviewQuestionIds());
            click(panel, "next");
            assertFalse(find(panel, "submit").isEnabled());
            assertFalse(find(panel, "hint").isEnabled());
            click(panel, "restart");
            click(panel, "answer-B"); click(panel, "submit");
            assertTrue(profile.getReviewQuestionIds().isEmpty());
            click(panel, "restart");
            assertFalse(find(panel, "submit").isEnabled());
            assertEquals(3, profile.getAttemptHistory().size());
        });
    }

    @Test
    void weakModeDisablesTopicAndRestoresItWhenLeaving() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            PracticePanel panel = new PracticePanel(QuestionBank.createDefault(), profile);
            ((JComboBox<?>) find(panel, "topic")).setSelectedItem(Topic.INHERITANCE);
            ((JComboBox<?>) find(panel, "mode")).setSelectedItem("Weak topics first");
            assertFalse(find(panel, "topic").isEnabled());
            click(panel, "hint");
            ((JComboBox<?>) find(panel, "mode")).setSelectedItem("Standard practice");
            assertTrue(find(panel, "topic").isEnabled());
            assertTrue(((JTextArea) find(panel, "hintText")).getText().isEmpty());
            assertTrue(profile.getAttemptHistory().isEmpty());
            ((JComboBox<?>) find(panel, "mode")).setSelectedItem("Mistake review");
            assertFalse(find(panel, "submit").isEnabled());
        });
    }

    @Test
    void loadedHistoryRefreshesCurrentModeAndResetsSubmissionAndHintState() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            int[] notifications = {0};
            PracticePanel panel = new PracticePanel(QuestionBank.createDefault(), profile, () -> notifications[0]++);
            click(panel, "hint"); click(panel, "answer-A"); click(panel, "submit");
            assertEquals(1, notifications[0]);
            profile.replaceAttempts(List.of(new Attempt("INH-01", Topic.INHERITANCE,
                    "A", false, Confidence.VERY_SURE)));
            ((JComboBox<?>) find(panel, "mode")).setSelectedItem("Mistake review");
            click(panel, "hint");
            panel.resetAfterLoad();
            assertTrue(((JTextArea) find(panel, "hintText")).getText().isEmpty());
            assertTrue(find(panel, "submit").isEnabled());
            assertFalse(find(panel, "next").isEnabled());
            assertEquals(1, notifications[0]);
            click(panel, "answer-B"); click(panel, "submit");
            assertEquals(2, notifications[0]);
            assertFalse(profile.getAttemptHistory().get(1).usedHint());
            assertTrue(profile.getReviewQuestionIds().isEmpty());
        });
    }
}
