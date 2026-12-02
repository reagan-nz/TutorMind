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
}
