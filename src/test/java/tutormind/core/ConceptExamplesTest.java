package tutormind.core;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

/** Execute representative code examples and compile-check common misconceptions. */
class ConceptExamplesTest {
    @TempDir Path directory;
    static class Box { int value; }
    static class Counter { static int count; int score; Counter() { count++; } }
    static class Animal { String speak() { return "Animal"; } }
    static class Dog extends Animal { @Override String speak() { return "Dog"; } }
    private void reset(Box b) { b = new Box(); }
    private void mutate(Box b) { b.value = 9; }
    private String print(Object value) { return "Object"; }
    private String print(String value) { return "String"; }

    @Test
    void referenceAssignmentAndParameterReassignmentDoNotCopyObjects() {
        Box a = new Box(); Box b = a;
        mutate(b); assertEquals(9, a.value);
        reset(a); assertSame(a, b); assertEquals(9, a.value);
        a = new Box(); assertNotSame(a, b); assertEquals(9, b.value);
        int[] x = {1}; int[] y = x; y[0] = 7; assertEquals(7, x[0]);
    }
    @Test
    void staticCountAndInstanceFieldsHaveDifferentOwnership() {
        Counter.count = 0;
        Counter a = new Counter(); Counter b = new Counter(); a.score = 7;
        assertEquals(2, Counter.count); assertEquals(0, b.score);
    }
    @Test
    void dynamicDispatchAndOverloadSelectionFollowDifferentRules() {
        Animal a = new Dog(); assertEquals("Dog", a.speak());
        assertEquals("String", print("hi"));
        Object text = "hi"; assertEquals("Object", print(text));
    }
    @Test
    void copiedStringListAndStringEqualityBehaveAsDescribed() {
        var input = new java.util.ArrayList<>(List.of("One")); var copy = List.copyOf(input);
        input.add("Two"); assertEquals(List.of("One"), copy);
        assertThrows(UnsupportedOperationException.class, () -> copy.add("Three"));
        String a = new String("hi"), b = new String("hi");
        assertNotSame(a, b); assertEquals(a, b);
    }
    static Stream<String[]> compileCases() {
        return Stream.of(
            new String[]{"class Parent { private int age; } public class Scenario { int read(Parent p) { return p.age; } }",
                         "class Parent { public int age; } public class Scenario { int read(Parent p) { return p.age; } }"},
            new String[]{"class Parent { Parent(int n) {} } public class Scenario extends Parent {}",
                         "class Parent { Parent(int n) {} } public class Scenario extends Parent { Scenario() { super(1); } }"},
            new String[]{"class Animal {} class Dog extends Animal { void fetch() {} } public class Scenario { void test() { Animal a = new Dog(); a.fetch(); } }",
                         "class Animal {} class Dog extends Animal { void fetch() {} } public class Scenario { void test() { Dog a = new Dog(); a.fetch(); } }"},
            new String[]{"public class Scenario { static Object test() { return this; } }",
                         "public class Scenario { Object test() { return this; } }"},
            new String[]{"public class Scenario { int test() { int x; return x; } }",
                         "public class Scenario { int test() { int x = 0; return x; } }"},
            new String[]{"public class Scenario { int test() { return 1; } String test() { return \"hi\"; } }",
                         "public class Scenario { int test() { return 1; } String test(String x) { return x; } }"},
            new String[]{"class Parent { public void run() {} } public class Scenario extends Parent { private void run() {} }",
                         "class Parent { public void run() {} } public class Scenario extends Parent { public void run() {} }"},
            new String[]{"final class Parent {} public class Scenario extends Parent {}",
                         "class Parent {} public class Scenario extends Parent {}"}
        );
    }
    @ParameterizedTest
    @MethodSource("compileCases")
    void compilerConfirmsInvalidExampleAndItsValidCounterpart(String invalid, String valid) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler(); assertNotNull(compiler);
        Path source = directory.resolve("Scenario.java");
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        Files.writeString(source, invalid);
        assertNotEquals(0, compiler.run(null, null, errors, "--release", "17", "-d", directory.toString(), source.toString()));
        Files.writeString(source, valid); errors.reset();
        assertEquals(0, compiler.run(null, null, errors, "--release", "17", "-d", directory.toString(), source.toString()), errors.toString());
    }
}
