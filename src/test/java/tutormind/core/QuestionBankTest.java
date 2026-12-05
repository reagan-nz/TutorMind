package tutormind.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tutormind.model.Question;
import tutormind.model.Topic;
import tutormind.model.TrueFalseQuestion;
import static org.junit.jupiter.api.Assertions.*;

class QuestionBankTest {
    private Question question(String id, Topic topic) {
        return new TrueFalseQuestion(id, topic, "Prompt", "Hint", "Explanation", true);
    }

    @Test
    void looksUpStableIdsAndPreservesInputOrder() {
        Question first = question("B", Topic.INHERITANCE);
        Question second = question("A", Topic.ENCAPSULATION);
        QuestionBank bank = new QuestionBank(List.of(first, second));
        assertEquals(List.of(first, second), bank.getAll());
        assertSame(first, bank.getById("B").orElseThrow());
        assertSame(second, bank.getById("A").orElseThrow());
        assertTrue(bank.getById("unknown").isEmpty());
    }

    @Test
    void filtersByTopicWithoutReordering() {
        Question first = question("1", Topic.INHERITANCE);
        Question second = question("2", Topic.ENCAPSULATION);
        Question third = question("3", Topic.INHERITANCE);
        QuestionBank bank = new QuestionBank(List.of(first, second, third));
        assertEquals(List.of(first, third), bank.getByTopic(Topic.INHERITANCE));
        assertTrue(bank.getByTopic(Topic.POLYMORPHISM).isEmpty());
    }

    @Test
    void acceptsEmptyBank() {
        QuestionBank bank = new QuestionBank(List.of());
        assertTrue(bank.getAll().isEmpty());
        assertTrue(bank.getById("missing").isEmpty());
        assertTrue(bank.getByTopic(Topic.ENCAPSULATION).isEmpty());
    }

    @Test
    void rejectsDuplicateIdsEvenAcrossTopics() {
        assertThrows(IllegalArgumentException.class, () -> new QuestionBank(List.of(
                question("same", Topic.INHERITANCE), question("same", Topic.ENCAPSULATION))));
    }

    @Test
    void rejectsNullInputs() {
        assertThrows(NullPointerException.class, () -> new QuestionBank(null));
        assertThrows(NullPointerException.class,
                () -> new QuestionBank(java.util.Arrays.asList((Question) null)));
        QuestionBank bank = new QuestionBank(List.of());
        assertThrows(NullPointerException.class, () -> bank.getById(null));
        assertThrows(NullPointerException.class, () -> bank.getByTopic(null));
    }

    @Test
    void protectsBankFromCallerMutation() {
        Question q = question("Q", Topic.INHERITANCE);
        List<Question> input = new ArrayList<>(List.of(q));
        QuestionBank bank = new QuestionBank(input);
        input.clear();
        assertEquals(List.of(q), bank.getAll());
        assertThrows(UnsupportedOperationException.class, () -> bank.getAll().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> bank.getByTopic(Topic.INHERITANCE).clear());
    }

    @Test
    void defaultBankCoversEveryTopicAndBothQuestionTypes() {
        QuestionBank bank = QuestionBank.createDefault();
        assertEquals(50, bank.getAll().size());
        for (Topic topic : Topic.values()) {
            List<Question> questions = bank.getByTopic(topic);
            assertEquals(10, questions.size(), topic.name());
            assertEquals(5, questions.stream().filter(q -> q instanceof TrueFalseQuestion).count());
            assertEquals(5, questions.stream().filter(q -> q instanceof tutormind.model.MultipleChoiceQuestion).count());
            assertInstanceOf(tutormind.model.MultipleChoiceQuestion.class, questions.get(0));
            assertInstanceOf(TrueFalseQuestion.class, questions.get(1));
        }
    }

    @Test
    void defaultQuestionAnswerKeyMatchesExpectedConcepts() {
        QuestionBank bank = QuestionBank.createDefault();
        Map<String, String> key = Map.of("ENC-01", "B", "ENC-02", "false",
                "INH-01", "B", "INH-02", "false", "POL-01", "C", "POL-02", "false",
                "STA-01", "A", "STA-02", "false", "REF-01", "B", "REF-02", "true");
        key.forEach((id, answer) -> {
            Question q = bank.getById(id).orElseThrow();
            assertEquals(answer, q.getCorrectAnswer(), id);
            assertTrue(q.checkAnswer(answer), id);
            if (q instanceof tutormind.model.MultipleChoiceQuestion mc) {
                for (int i = 0; i < mc.getOptions().size(); i++) {
                    String label = String.valueOf((char) ('A' + i));
                    assertEquals(label.equals(answer), q.checkAnswer(label), id + ":" + label);
                }
            } else {
                assertFalse(q.checkAnswer(answer.equals("true") ? "false" : "true"), id);
            }
        });
    }

    @Test
    void expandedAnswerKeyAndAllOptionsAreConsistent() {
        QuestionBank bank = QuestionBank.createDefault();
        java.util.Map<String,String> answers = java.util.Map.ofEntries(
                java.util.Map.entry("ENC-03", "B"),
                java.util.Map.entry("ENC-04", "false"),
                java.util.Map.entry("ENC-05", "B"),
                java.util.Map.entry("ENC-06", "true"),
                java.util.Map.entry("ENC-07", "C"),
                java.util.Map.entry("ENC-08", "false"),
                java.util.Map.entry("ENC-09", "B"),
                java.util.Map.entry("ENC-10", "false"),
                java.util.Map.entry("INH-03", "A"),
                java.util.Map.entry("INH-04", "false"),
                java.util.Map.entry("INH-05", "B"),
                java.util.Map.entry("INH-06", "true"),
                java.util.Map.entry("INH-07", "A"),
                java.util.Map.entry("INH-08", "false"),
                java.util.Map.entry("INH-09", "A"),
                java.util.Map.entry("INH-10", "true"),
                java.util.Map.entry("POL-03", "B"),
                java.util.Map.entry("POL-04", "false"),
                java.util.Map.entry("POL-05", "B"),
                java.util.Map.entry("POL-06", "false"),
                java.util.Map.entry("POL-07", "A"),
                java.util.Map.entry("POL-08", "false"),
                java.util.Map.entry("POL-09", "B"),
                java.util.Map.entry("POL-10", "true"),
                java.util.Map.entry("STA-03", "B"),
                java.util.Map.entry("STA-04", "true"),
                java.util.Map.entry("STA-05", "A"),
                java.util.Map.entry("STA-06", "true"),
                java.util.Map.entry("STA-07", "B"),
                java.util.Map.entry("STA-08", "false"),
                java.util.Map.entry("STA-09", "C"),
                java.util.Map.entry("STA-10", "true"),
                java.util.Map.entry("REF-03", "A"),
                java.util.Map.entry("REF-04", "false"),
                java.util.Map.entry("REF-05", "B"),
                java.util.Map.entry("REF-06", "true"),
                java.util.Map.entry("REF-07", "B"),
                java.util.Map.entry("REF-08", "true"),
                java.util.Map.entry("REF-09", "A"),
                java.util.Map.entry("REF-10", "false"));
        answers.forEach((id, expected) -> {
            Question q = bank.getById(id).orElseThrow();
            assertEquals(expected, q.getCorrectAnswer(), id);
            assertTrue(q.checkAnswer(expected), id);
            assertTrue(q.isValidAnswer(expected), id);
            if (q instanceof tutormind.model.MultipleChoiceQuestion mc) {
                assertEquals(mc.getOptions().size(), mc.getOptions().stream().distinct().count(), id);
                for (int i = 0; i < mc.getOptions().size(); i++) {
                    String label = String.valueOf((char) ('A' + i));
                    assertEquals(expected.equals(label), q.checkAnswer(label), id + label);
                }
            } else assertFalse(q.checkAnswer(expected.equals("true") ? "false" : "true"), id);
        });
        assertEquals(50, bank.getAll().stream().map(Question::getPrompt).distinct().count());
    }
}
