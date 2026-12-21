data class User(val name: String, val age: Int)

fun main() {
    val pair: Pair<String, Int> = Pair("Jane", 35)
    val user = User("Jane", 35)

    // What do first and second stand for?
    println("${pair.first} is ${pair.second} years old")
    // Jane is 35 years old

    // The property names describe the data
    println("${user.name} is ${user.age} years old")
    // Jane is 35 years old
}