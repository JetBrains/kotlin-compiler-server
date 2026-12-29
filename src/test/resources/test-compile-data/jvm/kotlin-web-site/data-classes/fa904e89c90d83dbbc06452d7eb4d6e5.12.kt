data class User(val name: String, var age: Int)

fun main() {
    val user1 = User("Jane", 35)
    val user2 = User("Jane", 35)

    // Compares property values using equals()
    println(user1 == user2)
    // true

    // The instances are different objects
    println(user1 === user2)
    // false

    // Both variables refer to the same object,
    // so the change is visible through both of them
    val sameUser = user1
    sameUser.age = 36
    println(user1.age)
    // 36
}