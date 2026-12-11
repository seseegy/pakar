package id.ac.umpku.pakar

import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.parseProgress
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {
    @Test
    fun modulesAndSectionsMatchPlan() {
        assertEquals(4, PakarContent.modules.size)
        assertEquals(listOf(1, 2, 3, 4), PakarContent.modules.map { it.id })
        assertEquals(listOf(3, 5, 5, 4), PakarContent.modules.map { it.sections.size })
        assertEquals(17, PakarContent.totalSections)
        val ids = PakarContent.modules.flatMap { it.sections }.map { it.optionId }
        assertEquals(ids.size, ids.toSet().size)
        PakarContent.modules.forEach { module ->
            module.sections.forEach { section ->
                assertTrue(section.optionId.startsWith("m${module.id}-"))
                assertTrue(section.title.isNotBlank())
                assertTrue(
                    section.paragraphs.isNotEmpty() || section.bullets.isNotEmpty() ||
                        section.steps.isNotEmpty() || section.accordion.isNotEmpty(),
                )
            }
        }
    }

    @Test
    fun referencesAndSourcesNoteFromRevision() {
        assertEquals(8, PakarContent.references.size)
        assertTrue(PakarContent.SOURCES_AND_NOTES.contains("bukan pengganti"))
        assertTrue(PakarContent.SOURCES_AND_NOTES.contains("14 pernyataan"))
        assertEquals(3, PakarContent.geneInfo.size)
    }

    @Test
    fun firstIncompleteFollowsOrder() {
        assertEquals(
            "m1-apa-itu",
            PakarContent.firstIncomplete(emptySet())!!.second.optionId,
        )
        assertEquals(
            "m1-kualitas-hidup",
            PakarContent.firstIncomplete(
                setOf("m1-apa-itu", "m1-gen-penyebab"),
            )!!.second.optionId,
        )
        val all = PakarContent.modules.flatMap { it.sections }
            .map { it.optionId }.toSet()
        assertNull(PakarContent.firstIncomplete(all))
        assertNotNull(PakarContent.section("m2-sadari"))
        assertNull(PakarContent.section("tidak-ada"))
    }

    @Test
    fun parseProgressRows() {
        val rows = parseProgress(
            JSONArray(
                """[{"module_id":1,"option_id":"m1-apa-itu","completed":true,""" +
                    """"completed_at":"2026-12-12T00:00:00Z"},""" +
                    """{"module_id":2,"option_id":"m2-sadari","completed":false,""" +
                    """"completed_at":null}]""",
            ),
        )
        assertEquals(2, rows.size)
        assertTrue(rows[0].completed)
        assertNotNull(rows[0].completedAt)
        assertEquals(false, rows[1].completed)
        assertNull(rows[1].completedAt)
    }
}
