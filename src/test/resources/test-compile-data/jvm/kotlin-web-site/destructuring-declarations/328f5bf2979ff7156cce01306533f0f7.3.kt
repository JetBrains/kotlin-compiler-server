enum class Status {
    SUCCESS
}

data class Result(val result: Int, val status: Status)

fun calculateResult(): Result = Result(42, Status.SUCCESS)

fun main() {
    val calculation = calculateResult()

    // Uses the descriptive result property
    println(calculation.result)
    // 42

    // Uses the descriptive status property
    println(calculation.status)
    // SUCCESS

    (val result, val status) = calculation
    println("$result: $status")
    // 42: SUCCESS
}