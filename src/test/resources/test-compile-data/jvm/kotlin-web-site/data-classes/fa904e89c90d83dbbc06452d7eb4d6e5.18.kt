open class OpenBase {
    override fun toString(): String = "OpenBase"
}

open class FinalBase {
    final override fun toString(): String = "FinalBase"
}

data class WithOpenBase(val x: Int) : OpenBase()
data class WithFinalBase(val x: Int) : FinalBase()

fun main() {
    // The generated toString() overrides the open implementation
    println(WithOpenBase(1))
    // WithOpenBase(x=1)

    // The final implementation of the superclass is used, so nothing is generated
    println(WithFinalBase(1))
    // FinalBase
}