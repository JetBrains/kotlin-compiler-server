data class Request(val url: String) {
    // Only Request works with this type
    private data class CacheKey(val url: String, val etag: String)

    fun cacheKeyFor(etag: String): String = CacheKey(url, etag).toString()
}

fun main() {
    println(Request("https://kotlinlang.org").cacheKeyFor("v1"))
    // CacheKey(url=https://kotlinlang.org, etag=v1)
}