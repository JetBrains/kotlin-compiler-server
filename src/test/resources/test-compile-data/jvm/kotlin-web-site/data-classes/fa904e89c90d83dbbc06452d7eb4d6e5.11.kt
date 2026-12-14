data class ArrayTags(val items: Array<String>) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as ArrayTags
        return items.contentEquals(other.items)
    }

    override fun hashCode(): Int = items.contentHashCode()

    override fun toString(): String = "ArrayTags(items=${items.contentToString()})"
}

fun main() {
    val tags = ArrayTags(arrayOf("kotlin", "classes"))

    println(tags)
    // ArrayTags(items=[kotlin, classes])
    println(tags == ArrayTags(arrayOf("kotlin", "classes")))
    // true
}