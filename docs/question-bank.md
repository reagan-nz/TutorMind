# Question inventory

50 Java OOP exercises; 10 per Topic. Each Topic has five multiple-choice and five true/false questions.

The diagnostic uses IDs ending in -01 and -02. The other exercises are available in practice.

## ENCAPSULATION

### ENC-01 · Multiple choice

Which design best protects an object's internal state?

- A. Public fields writable by any caller
- B. Private fields with controlled public methods
- C. Making every field static

Answer: **B**. Private fields with methods that validate changes protect the object's invariants.

### ENC-02 · True/false

A private field can be accessed directly by an unrelated class in the same package.

- true
- false

Answer: **false**. An unrelated class cannot directly access a private field, even in the same package.

### ENC-03 · Multiple choice

A setter receives a negative age. Which implementation best preserves a nonnegative-age rule?

- A. Assign it without checking
- B. Reject it before changing the field
- C. Make age public

Answer: **B**. Rejecting an invalid value before assignment preserves the invariant and the previous age.

### ENC-04 · True/false

A class with private fields is always well encapsulated, even if its getter exposes a mutable internal list.

- true
- false

Answer: **false**. Returning the mutable internal list lets callers change internal state without controlled methods.

### ENC-05 · Multiple choice

Which getter safely exposes the contents of a private List<String> names without exposing a mutable list?

- A. return names;
- B. return List.copyOf(names);
- C. return null;

Answer: **B**. List.copyOf returns an unmodifiable snapshot. Strings are immutable, so this also protects these elements.

### ENC-06 · True/false

A method inside a class can access a private field of another object of the same class.

- true
- false

Answer: **true**. Code within a class can access that class's private members on another instance of the same class.

### ENC-07 · Multiple choice

What is the access level of a top-level Java class declared without an access modifier?

- A. Public
- B. Private
- C. Package-private

Answer: **C**. A top-level class without an access modifier is accessible within its package.

### ENC-08 · True/false

Declaring a reference field final makes the referenced mutable object immutable.

- true
- false

Answer: **false**. final prevents reassignment of the field; it does not prevent mutations of the referenced object.

### ENC-09 · Multiple choice

Which constructor best protects a BankAccount rule that balance cannot be negative?

- A. Accept every initial balance
- B. Validate the initial balance before storing it
- C. Let callers assign balance directly after construction

Answer: **B**. Checking the initial balance in the constructor prevents creation of an invalid account.

### ENC-10 · True/false

Encapsulation requires providing a public setter for every private field.

- true
- false

Answer: **false**. Encapsulation does not require setters. Methods such as deposit can control changes more precisely.

## INHERITANCE

### INH-01 · Multiple choice

Which keyword makes a Java class inherit from another class?

- A. implements
- B. extends
- C. import

Answer: **B**. The extends keyword declares a class's superclass.

### INH-02 · True/false

A Java class can directly extend two different classes at once.

- true
- false

Answer: **false**. A Java class has at most one direct superclass, but may implement multiple interfaces.

### INH-03 · Multiple choice

A superclass has only Parent(int n). What must a direct subclass constructor do?

- A. Call super with an int argument
- B. Call super() without arguments
- C. Declare no constructor and rely on an implicit one

Answer: **A**. The subclass must explicitly call an accessible Parent(int) constructor because Parent() does not exist.

### INH-04 · True/false

Constructors are inherited by subclasses in Java.

- true
- false

Answer: **false**. Constructors are not inherited; subclass constructors invoke superclass constructors.

### INH-05 · Multiple choice

Which relationship is the clearest use of class inheritance?

- A. Car extends Engine
- B. Dog extends Animal
- C. Library extends Book

Answer: **B**. A Dog is an Animal. A car has an engine and a library has books, which are composition relationships.

### INH-06 · True/false

A final Java class cannot be extended.

- true
- false

Answer: **true**. A class declared final cannot have subclasses.

### INH-07 · Multiple choice

A subclass overrides a concrete superclass instance method run(). How can it invoke that superclass implementation?

- A. super.run();
- B. this.super.run();
- C. extends.run();

Answer: **A**. Within the subclass, super.run() invokes the accessible superclass implementation.

### INH-08 · True/false

A subclass may access inherited private superclass fields directly by name.

- true
- false

Answer: **false**. The superclass controls private fields. A subclass must use accessible superclass methods to work with them.

### INH-09 · Multiple choice

Which declaration is valid when Runnable and AutoCloseable are interfaces and Base is a non-final class?

- A. class Child extends Base implements Runnable, AutoCloseable
- B. class Child extends Base, Runnable
- C. class Child implements Base

Answer: **A**. A class can extend one superclass and implement multiple interfaces, provided it implements required methods or is abstract.

### INH-10 · True/false

If a class declares no superclass with extends, it implicitly extends Object, except for Object itself.

- true
- false

Answer: **true**. Every Java class other than Object has Object as a direct or indirect superclass.

## POLYMORPHISM

### POL-01 · Multiple choice

Animal a = new Dog(); If Dog overrides the instance method speak(), which implementation does a.speak() call?

- A. Animal.speak()
- B. Both implementations automatically
- C. Dog.speak()

Answer: **C**. Dynamic dispatch selects Dog.speak() for a Dog object, even through an Animal reference.

### POL-02 · True/false

Overloading a method and overriding a method mean the same thing in Java.

- true
- false

Answer: **false**. Overloading uses different parameter lists; overriding supplies a subclass implementation of an inherited method.

### POL-03 · Multiple choice

A class has print(Object x) and print(String x). For print("hi"), which overload is selected?

- A. print(Object)
- B. print(String)
- C. Both overloads

Answer: **B**. The String overload is more specific for a String argument and is selected at compile time.

### POL-04 · True/false

A subclass overriding a public instance method may make that method private.

- true
- false

Answer: **false**. An overriding method cannot have more restrictive access than the inherited method.

### POL-05 · Multiple choice

Animal a = new Dog(); Only Dog declares fetch(). What happens with a.fetch() without a cast?

- A. It always calls Dog.fetch()
- B. It fails to compile
- C. It returns null

Answer: **B**. Animal does not declare fetch(), so the call does not compile through an Animal reference.

### POL-06 · True/false

Static methods use the same runtime overriding mechanism as overridden instance methods.

- true
- false

Answer: **false**. Static methods are hidden rather than overridden and are resolved using compile-time type information.

### POL-07 · Multiple choice

An abstract Question reference points to a MultipleChoiceQuestion. What does q.checkAnswer("B") demonstrate?

- A. Dynamic dispatch to the concrete implementation
- B. Creating an abstract object
- C. Changing the runtime class

Answer: **A**. The overridden instance method of MultipleChoiceQuestion is selected at runtime.

### POL-08 · True/false

Changing only a method's return type is sufficient to overload it.

- true
- false

Answer: **false**. Methods cannot be overloaded solely by return type; their parameter lists must differ.

### POL-09 · Multiple choice

What is the main benefit of iterating over List<Question> containing both question subclasses?

- A. Every subclass must have identical fields
- B. Each object can supply its own checkAnswer behavior
- C. No abstract methods are needed

Answer: **B**. A loop can use the Question contract while each concrete question supplies its own implementation.

### POL-10 · True/false

@Override helps the compiler detect a method that was intended to override but does not.

- true
- false

Answer: **true**. The compiler reports an error when an annotated method does not override or implement an applicable method.

## STATIC_INSTANCE

### STA-01 · Multiple choice

A Counter class declares static int count. Two Counter objects exist. How many count fields belong to the loaded Counter class?

- A. One shared field
- B. One per object
- C. No field until a third object exists

Answer: **A**. There is one class-level count field shared by instances of that loaded class.

### STA-02 · True/false

A static method can use this to refer to the current instance.

- true
- false

Answer: **false**. The this reference is available in instance contexts, not static methods.

### STA-03 · Multiple choice

A class has int score; two objects are created and only the first object's score is set to 7. What is the second object's default score?

- A. 7
- B. 0
- C. There is no default value for an int field

Answer: **B**. Each object has its own score field; the second remains at its default value 0.

### STA-04 · True/false

A static method can access an instance field through an explicitly supplied object reference.

- true
- false

Answer: **true**. Given an appropriate object reference, a static method can access accessible instance members through that reference.

### STA-05 · Multiple choice

Which syntax most clearly accesses public static int count declared by Counter?

- A. Counter.count
- B. new Counter.count
- C. this.Counter.count

Answer: **A**. Counter.count clearly identifies count as a class-level field.

### STA-06 · True/false

Every call to an instance method requires an object receiver, even if the method never reads a field.

- true
- false

Answer: **true**. An instance method is invoked on an object, explicitly or through an implicit this receiver.

### STA-07 · Multiple choice

Which declaration best represents a class-level integer constant?

- A. public int LIMIT = 10;
- B. public static final int LIMIT = 10;
- C. public static void LIMIT = 10;

Answer: **B**. static final declares a class-level value that cannot be reassigned.

### STA-08 · True/false

A local int variable inside a method automatically receives the default value 0 before use.

- true
- false

Answer: **false**. A local variable must be definitely assigned before it is read; it does not receive a usable default value automatically.

### STA-09 · Multiple choice

Counter.count starts at 0. Its constructor executes count++. After new Counter(); new Counter(); what is count?

- A. 0
- B. 1
- C. 2

Answer: **C**. Each construction increments the shared count, so after two constructions the value is 2.

### STA-10 · True/false

A static field is shared by instances of the same loaded class, rather than copied into each instance.

- true
- false

Answer: **true**. For a given loaded class, the static field is class-level state shared by its instances.

## OBJECT_REFERENCES

### REF-01 · Multiple choice

Box a = new Box(); Box b = a; What does this assignment do?

- A. Creates a deep copy
- B. Makes b refer to the same object as a
- C. Deletes the object referenced by a

Answer: **B**. Both variables refer to the same Box object; no second Box is created by b = a.

### REF-02 · True/false

Java passes object references by value when calling a method.

- true
- false

Answer: **true**. Java is pass-by-value. A copied reference can reach the same object, but reassigning the parameter does not reassign the caller's variable.

### REF-03 · Multiple choice

Box a = new Box(); Box b = a; b.value = 9; What does a.value read, assuming value is an accessible int field?

- A. 9
- B. 0
- C. The reference address

Answer: **A**. The assignment changes the shared Box, so a.value also reads 9.

### REF-04 · True/false

Assigning null to one reference destroys the object immediately even if another reference still reaches it.

- true
- false

Answer: **false**. Another reachable reference can still use the object; assigning null does not explicitly destroy it.

### REF-05 · Multiple choice

void reset(Box b) { b = new Box(); } After reset(a), what happens to the caller's variable a?

- A. It refers to the new Box
- B. It is unchanged by the parameter reassignment
- C. It becomes null

Answer: **B**. Reassigning the local parameter b does not reassign the caller's variable a.

### REF-06 · True/false

A method can mutate an object supplied through a reference parameter even though Java is pass-by-value.

- true
- false

Answer: **true**. The copied reference reaches the same mutable object, so permitted mutations can be visible to the caller.

### REF-07 · Multiple choice

For two distinct new String("hi") objects x and y, which expression tests their character content?

- A. x == y
- B. x.equals(y)
- C. x = y

Answer: **B**. String.equals compares character content; == compares whether the references identify the same object.

### REF-08 · True/false

Calling an instance method through a null reference throws NullPointerException.

- true
- false

Answer: **true**. An instance method call needs an object receiver; null causes NullPointerException.

### REF-09 · Multiple choice

Box a = new Box(); Box b = a; a = new Box(); What does b refer to now?

- A. The original Box
- B. The new Box assigned to a
- C. null

Answer: **A**. b still contains its reference to the original Box; only a was reassigned.

### REF-10 · True/false

Copying an array reference with int[] b = a creates an independent copy of the array elements.

- true
- false

Answer: **false**. Both variables refer to the same array. Use an explicit copy operation to create an independent array.
