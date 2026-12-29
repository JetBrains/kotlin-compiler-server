// Abstract class with a primary constructor that declares name and age
abstract class Person(
    val name: String,
    val age: Int
) {
    // Abstract member 
    // Doesn't provide implementation,
    // and it must be implemented by subclasses
    abstract fun introduce()

    // Non-abstract member (has an implementation)
    fun greet() {
        println("Hello, my name is $name.")
    }
}

// Subclass that provides an implementation for the abstract member
class Student(
    name: String,
    age: Int,
    val school: String
) : Person(name, age) {
    // Mutable property that holds the subclass's own state
    var credits: Int = 0

    // Member function that updates the state
    fun enroll(course: String, courseCredits: Int) {
        credits += courseCredits
        println("$name enrolled in $course.")
    }

    override fun introduce() {
        println("I am $name, $age years old, and I study at $school with $credits credits.")
    }
}

fun main() {
    // Creates an instance of the Student class
    val student = Student("Alice", 20, "Engineering University")
    
    // Calls the non-abstract member
    student.greet()
    // Hello, my name is Alice.
    
    // Calls the overridden abstract member
    student.introduce()
    // I am Alice, 20 years old, and I study at Engineering University with 0 credits.

    // Updates the state of the instance
    student.enroll("Thermodynamics", 5)
    // Alice enrolled in Thermodynamics.
    student.enroll("Linear Algebra", 3)
    // Alice enrolled in Linear Algebra.

    // Reports the updated state
    student.introduce()
    // I am Alice, 20 years old, and I study at Engineering University with 8 credits.
}