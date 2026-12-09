package tutormind.core;

import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import tutormind.model.MultipleChoiceQuestion;
import tutormind.model.Question;
import tutormind.model.Topic;
import tutormind.model.TrueFalseQuestion;

/** Small in-memory question bank with stable IDs and insertion order. */
public final class QuestionBank {
    private final List<Question> questions;
    private final Map<String, Question> byId;

    public QuestionBank(List<Question> questions) {
        this.questions = List.copyOf(questions);
        Map<String, Question> index = new LinkedHashMap<>();
        for (Question question : this.questions) {
            if (index.putIfAbsent(question.getId(), question) != null) {
                throw new IllegalArgumentException("Duplicate question ID: " + question.getId());
            }
        }
        this.byId = Map.copyOf(index);
    }

    public List<Question> getAll() { return questions; }

    /** Unknown IDs are an ordinary lookup miss; null is a caller error. */
    public Optional<Question> getById(String id) {
        return Optional.ofNullable(byId.get(Objects.requireNonNull(id, "id")));
    }

    public List<Question> getByTopic(Topic topic) {
        Objects.requireNonNull(topic, "topic");
        return questions.stream().filter(q -> q.getTopic() == topic).toList();
    }

    /** The fixed initial assessment: the first two questions of each topic, in topic order. */
    public List<Question> getDiagnosticSet() {
        List<Question> result = new ArrayList<>();
        for (Topic topic : Topic.values()) result.addAll(getByTopic(topic).stream().limit(2).toList());
        return List.copyOf(result);
    }

    public static QuestionBank createDefault() {
        List<Question> questions = new ArrayList<>(List.of(
            new MultipleChoiceQuestion("ENC-01", Topic.ENCAPSULATION,
                "Which design best protects an object's internal state?",
                "Consider who can change the fields and enforce valid values.",
                "Private fields with methods that validate changes protect the object's invariants.",
                List.of("Public fields writable by any caller",
                        "Private fields with controlled public methods",
                        "Making every field static"), 1),
            new TrueFalseQuestion("ENC-02", Topic.ENCAPSULATION,
                "A private field can be accessed directly by an unrelated class in the same package.",
                "Private access is more restrictive than package access.",
                "An unrelated class cannot directly access a private field, even in the same package.", false),
            new MultipleChoiceQuestion("INH-01", Topic.INHERITANCE,
                "Which keyword makes a Java class inherit from another class?",
                "A class implements an interface but inherits from a superclass.",
                "The extends keyword declares a class's superclass.",
                List.of("implements", "extends", "import"), 1),
            new TrueFalseQuestion("INH-02", Topic.INHERITANCE,
                "A Java class can directly extend two different classes at once.",
                "Distinguish superclass inheritance from implementing interfaces.",
                "A Java class has at most one direct superclass, but may implement multiple interfaces.", false),
            new MultipleChoiceQuestion("POL-01", Topic.POLYMORPHISM,
                "Animal a = new Dog(); If Dog overrides the instance method speak(), which implementation does a.speak() call?",
                "Overridden instance methods use the runtime object type.",
                "Dynamic dispatch selects Dog.speak() for a Dog object, even through an Animal reference.",
                List.of("Animal.speak()", "Both implementations automatically", "Dog.speak()"), 2),
            new TrueFalseQuestion("POL-02", Topic.POLYMORPHISM,
                "Overloading a method and overriding a method mean the same thing in Java.",
                "Compare different parameter lists with inherited method implementations.",
                "Overloading uses different parameter lists; overriding supplies a subclass implementation of an inherited method.", false),
            new MultipleChoiceQuestion("STA-01", Topic.STATIC_INSTANCE,
                "A Counter class declares static int count. Two Counter objects exist. How many count fields belong to the loaded Counter class?",
                "A static field belongs to the class rather than each instance.",
                "There is one class-level count field shared by instances of that loaded class.",
                List.of("One shared field", "One per object", "No field until a third object exists"), 0),
            new TrueFalseQuestion("STA-02", Topic.STATIC_INSTANCE,
                "A static method can use this to refer to the current instance.",
                "A static method does not require an object receiver.",
                "The this reference is available in instance contexts, not static methods.", false),
            new MultipleChoiceQuestion("REF-01", Topic.OBJECT_REFERENCES,
                "Box a = new Box(); Box b = a; What does this assignment do?",
                "Assignment copies a reference, not the referenced object.",
                "Both variables refer to the same Box object; no second Box is created by b = a.",
                List.of("Creates a deep copy", "Makes b refer to the same object as a", "Deletes the object referenced by a"), 1),
            new TrueFalseQuestion("REF-02", Topic.OBJECT_REFERENCES,
                "Java passes object references by value when calling a method.",
                "The parameter receives a copy of the reference value.",
                "Java is pass-by-value. A copied reference can reach the same object, but reassigning the parameter does not reassign the caller's variable.", true)
        ));
        questions.addAll(ExtraQuestions.create());
        return new QuestionBank(questions);
    }
}
