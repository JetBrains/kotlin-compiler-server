// Class with a primary constructor declaring properties
class Person(val name: String, var age: Int) {
    // Member function accessing class properties
    fun introduce(): String {
        return "Hi, I'm $name and I'm $age years old."
    }

    // Member function updating a class property
    fun celebrateBirthday() {
        age++
    }
}

fun main() {
    val person = Person("Alice", 29)
    println(person.introduce())
    // Hi, I'm Alice and I'm 29 years old.

    // Updates the age property of the instance
    person.celebrateBirthday()
    println(person.introduce())
    // Hi, I'm Alice and I'm 30 years old.
}