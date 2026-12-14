package ai.elimu.hesabu.counting

/** Converts a speech recognition transcript into the numbers that were said. */
object HindiNumberParser {

    private val words = mapOf(
        "एक" to 1,
        "दो" to 2,
        "तीन" to 3,
        "चार" to 4,
        "पाँच" to 5,
        "पांच" to 5,
        "छह" to 6,
        "छः" to 6,
        "सात" to 7,
        "आठ" to 8,
        "नौ" to 9,
        "दस" to 10,
    )

    /** All the words which can be recognized. */
    val vocabulary = words.keys.toList()

    private val separators = Regex("\\s+")

    /** Words which are not numbers (e.g. the recognizer's "[unk]") are ignored. */
    fun parse(transcript: String): List<Int> =
        transcript.split(separators).mapNotNull { words[it] }
}
