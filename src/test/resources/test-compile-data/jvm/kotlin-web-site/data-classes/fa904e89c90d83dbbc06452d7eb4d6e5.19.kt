sealed class Result

data class Success(val data: String) : Result()
data class Failure(val code: Int, val message: String) : Result()
object Loading : Result()

// The when expression covers all the subclasses, so no else branch is needed
fun describe(result: Result): String = when (result) {
    // Smart casts give access to the properties of each subclass
    is Success -> "Data: ${result.data}"
    is Failure -> "Error ${result.code}: ${result.message}"
    Loading -> "Loading..."
}

fun main() {
    println(describe(Success("Hello")))
    // Data: Hello
    println(describe(Failure(404, "Not found")))
    // Error 404: Not found
    println(describe(Loading))
    // Loading...

    // Uses the generated toString() and equals() functions
    println(Failure(404, "Not found"))
    // Failure(code=404, message=Not found)
    println(Success("Hello") == Success("Hello"))
    // true
}