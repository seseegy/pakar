package com.example

import com.example.data.content.PakarContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.round

class PakarUnitTest {

    @Test
    fun `content contains exact 4 modules and 17 options`() {
        assertEquals(4, PakarContent.modules.size)
        assertEquals("Kenali Kanker Payudara", PakarContent.modules[0].title)
        assertEquals("Kenali Kondisimu", PakarContent.modules[1].title)
        assertEquals("Perawatan dan Dukungan", PakarContent.modules[2].title)
        assertEquals("Gaya Hidup dan Kesejahteraan", PakarContent.modules[3].title)

        assertEquals(4, PakarContent.modules[0].options.size)
        assertEquals(6, PakarContent.modules[1].options.size)
        assertEquals(3, PakarContent.modules[2].options.size)
        assertEquals(4, PakarContent.modules[3].options.size)
        assertEquals(17, PakarContent.allOptionIds.size)
        assertEquals(4, PakarContent.guideSteps.size)
        assertEquals(7, PakarContent.symptomsList.size)
    }

    @Test
    fun `quiz contains exact 14 statements and answer keys`() {
        assertEquals(14, PakarContent.quizQuestions.size)
        val expectedKeys = listOf(
            true,  // 1
            false, // 2
            true,  // 3
            true,  // 4
            true,  // 5
            true,  // 6
            true,  // 7
            true,  // 8
            false, // 9
            true,  // 10
            true,  // 11
            false, // 12
            true,  // 13
            true   // 14
        )
        assertEquals(expectedKeys, PakarContent.quizQuestions.map { it.correctAnswer })
        assertEquals((1..14).toList(), PakarContent.quizQuestions.map { it.number })
        assertFalse(PakarContent.quizQuestions.any { it.statement.isBlank() })
    }

    @Test
    fun `score calculation and categories follow proposal rules`() {
        fun computePercent(correct: Int): Int =
            round((correct * 100.0) / 14.0).toInt().coerceIn(0, 100)

        assertEquals(100, computePercent(14))
        assertEquals("Baik", PakarContent.scoreCategory(computePercent(14)))
        assertEquals(79, computePercent(11))
        assertEquals("Baik", PakarContent.scoreCategory(computePercent(11)))
        assertEquals(71, computePercent(10))
        assertEquals("Cukup", PakarContent.scoreCategory(computePercent(10)))
        assertEquals(57, computePercent(8))
        assertEquals("Cukup", PakarContent.scoreCategory(computePercent(8)))
        assertEquals(50, computePercent(7))
        assertEquals("Kurang", PakarContent.scoreCategory(computePercent(7)))
        assertEquals(0, computePercent(0))
        assertEquals("Kurang", PakarContent.scoreCategory(computePercent(0)))
    }

    @Test
    fun `references contain exact 13 alphabetical citations`() {
        assertEquals(13, PakarContent.references.size)
        assertEquals("Futriani & Irsadi (2025).", PakarContent.references.first().citationText)
        assertEquals("Xiong et al. (2025).", PakarContent.references.last().citationText)
        val sorted = PakarContent.references.map { it.citationText }.sorted()
        assertEquals(sorted, PakarContent.references.map { it.citationText })
        assertTrue(PakarContent.QUIZ_SOURCE.contains("Sugiharto (2014)"))
    }
}
