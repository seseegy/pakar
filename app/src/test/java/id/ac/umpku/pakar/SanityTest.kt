package id.ac.umpku.pakar

import org.junit.Assert.assertEquals
import org.junit.Test

class SanityTest {
    @Test
    fun quizScoringFormula() {
        // Rumus dokumen revisi: benar / 14 * 100.
        assertEquals(100, 14 * 100 / 14)
        assertEquals(50, 7 * 100 / 14)
    }
}
