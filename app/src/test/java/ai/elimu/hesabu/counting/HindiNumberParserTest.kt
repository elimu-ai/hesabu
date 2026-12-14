package ai.elimu.hesabu.counting

import org.junit.Assert.assertEquals
import org.junit.Test

class HindiNumberParserTest {

    @Test
    fun parsesHindiWords() {
        assertEquals(listOf(1, 2, 3, 4), HindiNumberParser.parse("एक, दो तीन चार।"))
    }

    @Test
    fun parsesAsciiAndDevanagariDigits() {
        assertEquals(listOf(1, 2, 3), HindiNumberParser.parse("123"))
        assertEquals(listOf(1, 2), HindiNumberParser.parse("१ २"))
    }

    @Test
    fun ignoresOtherWords() {
        assertEquals(listOf(1, 2), HindiNumberParser.parse("अच्छा एक um दो"))
    }
}
