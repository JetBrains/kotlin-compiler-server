fun main() {
    val map = mapOf(1 to "one", 2 to "two")

    // Uses a regular lambda parameter
    val firstResult = map.map { entry ->
        "${entry.key}: ${entry.value}"
    }

    // Destructures the lambda parameter
    val secondResult = map.map { [key, value] ->
        "$key: $value"
    }

    println(firstResult)
    // [1: one, 2: two]

    println(secondResult)
    // [1: one, 2: two]
}