package tutormind.model;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class QuestionTest {
    private MultipleChoiceQuestion mc(List<String> options, int index) {
        return new MultipleChoiceQuestion("Q1", Topic.ENCAPSULATION, "Choose one", "Hint",
                "Explanation", options, index);
    }

    private TrueFalseQuestion tf(boolean correct) {
        return new TrueFalseQuestion("Q2", Topic.INHERITANCE, "Statement", "Hint",
                "Explanation", correct);
    }

    @Test
    void exposesQuestionMetadata() {
        Question q = mc(List.of("One", "Two"), 1);
        assertAll(() -> assertEquals("Q1", q.getId()),
                () -> assertEquals(Topic.ENCAPSULATION, q.getTopic()),
                () -> assertEquals("Choose one", q.getPrompt()),
                () -> assertEquals("Hint", q.getHint()),
                () -> assertEquals("Explanation", q.getExplanation()));
    }

    @Test
    void dispatchesThroughAbstractQuestion() {
        List<Question> questions = List.of(mc(List.of("One", "Two"), 1), tf(true));
        assertEquals("B", questions.get(0).getCorrectAnswer());
        assertTrue(questions.get(0).checkAnswer(" b "));
        assertFalse(questions.get(0).checkAnswer("A"));
        assertTrue(questions.get(1).checkAnswer(" TRUE "));
        assertFalse(questions.get(1).checkAnswer("false"));
    }

    @Test
    void falseQuestionRejectsArbitraryText() {
        Question q = tf(false);
        assertEquals("false", q.getCorrectAnswer());
        assertTrue(q.checkAnswer(" False "));
        assertFalse(q.checkAnswer("true"));
        assertFalse(q.checkAnswer("nonsense"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "AB", "Z", "1", "One"})
    void rejectsInvalidMultipleChoiceResponses(String answer) {
        assertFalse(mc(List.of("One", "Two"), 0).checkAnswer(answer));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "yes", "no", "0", "1"})
    void rejectsInvalidTrueFalseResponses(String answer) {
        assertFalse(tf(false).checkAnswer(answer));
        assertFalse(tf(true).checkAnswer(answer));
    }

    @Test
    void copiesOptionsAndPreventsMutation() {
        List<String> options = new ArrayList<>(List.of("One", "Two"));
        MultipleChoiceQuestion q = mc(options, 0);
        options.set(0, "Changed");
        assertEquals(List.of("One", "Two"), q.getOptions());
        assertThrows(UnsupportedOperationException.class, () -> q.getOptions().add("Three"));
    }

    @Test
    void validatesOptionCountContentAndIndex() {
        assertThrows(IllegalArgumentException.class, () -> mc(List.of("One"), 0));
        assertThrows(IllegalArgumentException.class, () -> mc(java.util.Collections.nCopies(27, "X"), 0));
        assertThrows(IllegalArgumentException.class, () -> mc(List.of("One", " "), 0));
        assertThrows(NullPointerException.class, () -> mc(null, 0));
        assertThrows(NullPointerException.class, () -> mc(java.util.Arrays.asList("One", null), 0));
        assertThrows(IllegalArgumentException.class, () -> mc(List.of("One", "Two"), -1));
        assertThrows(IllegalArgumentException.class, () -> mc(List.of("One", "Two"), 2));
    }

    @Test
    void validatesSharedFields() {
        assertThrows(IllegalArgumentException.class, () -> new TrueFalseQuestion(" ",
                Topic.INHERITANCE, "P", "H", "E", true));
        assertThrows(NullPointerException.class, () -> new TrueFalseQuestion("Q",
                null, "P", "H", "E", true));
        assertThrows(IllegalArgumentException.class, () -> new TrueFalseQuestion("Q",
                Topic.INHERITANCE, "", "H", "E", true));
        assertThrows(NullPointerException.class, () -> new TrueFalseQuestion("Q",
                Topic.INHERITANCE, "P", null, "E", true));
        assertThrows(IllegalArgumentException.class, () -> new TrueFalseQuestion("Q",
                Topic.INHERITANCE, "P", "H", " ", true));
    }

    @Test
    void eachQuestionTypeNormalizesAndListsItsOwnChoices() {
        MultipleChoiceQuestion mc = new MultipleChoiceQuestion("M1", Topic.ENCAPSULATION, "p", "h", "e",
                List.of("One", "Two", "Three"), 2);
        TrueFalseQuestion tf = new TrueFalseQuestion("T1", Topic.INHERITANCE, "p", "h", "e", true);
        Question[] questions = {mc, tf};
        assertEquals("C", questions[0].normalizeAnswer(" c "));
        assertEquals("true", questions[1].normalizeAnswer(" TRUE "));
        assertEquals(List.of("A", "B", "C"), mc.getAnswerKeys());
        assertEquals(List.of("true", "false"), tf.getAnswerKeys());
        assertEquals("B. Two", mc.getChoiceLabel("B"));
        assertEquals("False", tf.getChoiceLabel("false"));
    }
}
