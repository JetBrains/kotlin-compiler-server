data class Point(val x: Int = 0, val y: Int = 0) {
    // Creates a point from a pair of values
    constructor(pair: Pair<Int, Int>) : this(pair.first, pair.second)
}

fun main() {
    println(Point())
    // Point(x=0, y=0)
    println(Point(y = 5))
    // Point(x=0, y=5)
}