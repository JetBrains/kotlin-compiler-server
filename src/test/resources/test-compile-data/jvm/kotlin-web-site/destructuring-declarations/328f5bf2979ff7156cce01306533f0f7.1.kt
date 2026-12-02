data class User(val username: String, val email: String)

fun main() {
    val user = User("alice", "alice@example.com")

    // Uses name-based destructuring with the explicit form
    (val mail = email, val name = username) = user

    println(name)
    // alice

    println(mail)
    // alice@example.com
}