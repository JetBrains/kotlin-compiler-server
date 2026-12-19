data class Secret(val id: Int, private val token: String)

fun main() {
    val secret = Secret(1, "abc")

    // The private property is part of the generated toString()
    println(secret)
    // Secret(id=1, token=abc)

    // ... and of the generated equals() and hashCode()
    println(secret == Secret(1, "abc"))
    // true

    // copy() is public and takes the private property by name
    println(secret.copy(token = "xyz"))
    // Secret(id=1, token=xyz)
}