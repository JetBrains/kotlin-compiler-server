// Base class open for inheritance
open class Person(val name: String) {
    init {
        println("Person $name created")
    }
}

// Derived class with no primary constructor
class Student : Person {
    var school: String

    // Secondary constructor that initializes 
    // the base class with the super keyword
    constructor(name: String) : super(name) {
        school = "Unknown"
    }

    // Secondary constructor that delegates to the other
    // secondary constructor, which calls the super class
    constructor(name: String, school: String) : this(name) {
        this.school = school
    }
}

fun main() {
    val alice = Student("Alice")
    // Person Alice created
    println(alice.school)
    // Unknown

    val bob = Student("Bob", "Engineering University")
    // Person Bob created
    println(bob.school)
    // Engineering University
}