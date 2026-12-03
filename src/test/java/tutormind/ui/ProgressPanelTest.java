package tutormind.ui;

import java.awt.Component;
import java.awt.Container;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class ProgressPanelTest {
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

    @Test
    void refreshUsesSharedHistoryAndShowsHintReviewFlagsWithoutChangingTotals() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            ProgressPanel panel = new ProgressPanel(profile);
            JTable topics = (JTable) find(panel, "topicStats");
            JTable history = (JTable) find(panel, "attemptHistory");
            JTextArea summary = (JTextArea) find(panel, "progressSummary");
            assertEquals(5, topics.getRowCount());
            assertEquals("No attempts yet", topics.getValueAt(0, 3));
            assertEquals(0, history.getRowCount());
            profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "A", false,
                    Confidence.VERY_SURE, false, false));
            profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "B", true,
                    Confidence.NOT_SURE, true, true));
            panel.refresh();
            assertEquals(2, history.getRowCount());
            assertEquals("50.0%", topics.getValueAt(0, 3));
            assertEquals(1, topics.getValueAt(0, 4));
            assertEquals("Yes", history.getValueAt(1, 4));
            assertEquals("Yes", history.getValueAt(1, 5));
            assertTrue(summary.getText().contains("Hint-assisted attempts: 1"));
            assertTrue(summary.getText().contains("Review attempts: 1"));
            assertTrue(summary.getText().contains("Pending mistakes: ENC-01"));
            assertFalse(topics.isCellEditable(0, 1));
            assertFalse(history.isCellEditable(0, 1));
            profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "B", true,
                    Confidence.NOT_SURE, false, true));
            panel.refresh();
            panel.refresh();
            assertEquals(3, history.getRowCount());
            assertEquals("66.7%", topics.getValueAt(0, 3));
            assertTrue(summary.getText().contains("Pending mistakes: None"));
            assertEquals(3, profile.getAttemptHistory().size());
        });
    }
}
