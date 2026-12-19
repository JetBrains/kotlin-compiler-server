data class Config(
    val name: String,
    val features: Set<String> = emptySet(),
    val options: Map<String, String> = emptyMap()
)

fun main() {
    val config = Config("server", setOf("logging", "logging"), mapOf("port" to "8080"))

    // The set keeps only unique elements
    println(config.features)
    // [logging]
    println(config.options["port"])
    // 8080

    // The default values make both collections optional
    println(Config("client"))
    // Config(name=client, features=[], options={})
}