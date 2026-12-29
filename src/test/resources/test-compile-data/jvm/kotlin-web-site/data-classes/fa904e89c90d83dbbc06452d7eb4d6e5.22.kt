fun main() {
    val pair = Pair("Jane", 35)
    // The .to() infix function also creates a Pair
    val samePair = "Jane" to 35
    val triple = Triple("Jane", 35, "Berlin")

    println(pair)
    // (Jane, 35)
    println(pair == samePair)
    // true
    println(triple.third)
    // Berlin
}