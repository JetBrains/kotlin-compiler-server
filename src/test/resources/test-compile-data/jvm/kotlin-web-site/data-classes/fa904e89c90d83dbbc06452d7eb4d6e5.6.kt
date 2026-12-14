data class Name(private val raw: String) {
    val value: String
        get() = raw.trim()
}

fun main() {
    val name = Name("  Jane  ")

    println(name.value)
    // Jane

    // Prints the stored value with toString()
    println(name)
    // Name(raw=  Jane  )
}