data class ListTags(val items: List<String>)
data class ArrayTags(val items: Array<String>)

fun main() {
    // The lists have equal content, so the instances are equal
    println(ListTags(listOf("kotlin", "classes")) == ListTags(listOf("kotlin", "classes")))
    // true

    // The arrays are different objects, so the instances are not equal
    println(ArrayTags(arrayOf("kotlin", "classes")) == ArrayTags(arrayOf("kotlin", "classes")))
    // false
}