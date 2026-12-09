package tutormind.ui;

import java.awt.*;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class HomePanelTest {
    private Component find(Container root, String name) {
        for (Component c : root.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container child) { Component found = find(child, name); if (found != null) return found; }
        }
        return null;
    }

    @Test
    void menuButtonsReportTheChosenViewAndSummaryUpdates() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentProfile profile = new StudentProfile();
            int[] calls = new int[3];
            HomePanel home = new HomePanel(profile, () -> calls[0]++, () -> calls[1]++, () -> calls[2]++);
            assertTrue(((JLabel) find(home, "menuStatus")).getText().contains("No attempts yet"));
            ((AbstractButton) find(home, "menuPractice")).doClick();
            ((AbstractButton) find(home, "menuReview")).doClick();
            ((AbstractButton) find(home, "menuProgress")).doClick();
            assertArrayEquals(new Object[]{1, 1, 1}, new Object[]{calls[0], calls[1], calls[2]});
            profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "A", false, Confidence.VERY_SURE));
            home.refresh();
            assertTrue(((JLabel) find(home, "menuStatus")).getText().contains("0 / 1 correct"));
            assertEquals("Review mistakes (1 pending)", ((AbstractButton) find(home, "menuReview")).getText());
        });
    }
}
