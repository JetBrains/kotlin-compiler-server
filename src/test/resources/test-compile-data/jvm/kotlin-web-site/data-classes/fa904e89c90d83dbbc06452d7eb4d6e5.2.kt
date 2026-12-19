data class User(val name: String, val age: Int)

fun main() {
    val u1 = User("John", 42)
    val u2 = u1.copy(age = 43)

    // Prints the instance with the toString() function
    println(u1)
    // User(name=John, age=42)

    // Compares instances using equals() and destructures the copy with componentN() functions
    println(u1 == User("John", 42))
    // true
    [val name, val age] = u2
    println("$name is $age")
    // John is 43
}