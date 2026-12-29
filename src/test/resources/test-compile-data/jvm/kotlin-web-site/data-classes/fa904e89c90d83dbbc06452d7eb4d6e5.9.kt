data class Track(val title: String, val seconds: Int)
data class Album(val name: String, val tracks: List<Track>)

fun main() {
    val album = Album(
        "Kotlin Hits",
        listOf(Track("Data classes", 210), Track("Sealed classes", 185))
    )

    // Reads a property of a nested instance
    println(album.tracks.first().title)
    // Data classes

    // Uses the list with the standard collection functions
    println(album.tracks.map { it.seconds }.sum())
    // 395

    // toString() prints the nested instances as well
    println(album)
    // Album(name=Kotlin Hits, tracks=[Track(title=Data classes, seconds=210), Track(title=Sealed classes, seconds=185)])
}