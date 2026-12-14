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

    private val separators = Regex("[\\s,.!?।\\-]+")

    /** Words which are not numbers (e.g. "umm", or background speech) are ignored. */
    fun parse(transcript: String): List<Int> =
        transcript.split(separators).flatMap { token ->
            val word = words[token]
            when {
                word != null -> listOf(word)
                // Recognizers often write a counted sequence as digits, e.g. "123" or "१२३".
                // All current targets are below 10, so each digit is treated as one number.
                token.isNotEmpty() && token.all { it.isDigit() } -> token.map { it.digitToInt() }
                else -> emptyList()
            }
        }
}
