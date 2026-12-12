package id.ac.umpku.pakar

import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.SectionProgress
import id.ac.umpku.pakar.feature.progress.moduleCompletedAt
import id.ac.umpku.pakar.feature.progress.percentOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileProgressTest {
    @Test
    fun percentIsHonest() {
        assertEquals(0, percentOf(0, 17))
        assertEquals(50, percentOf(1, 2))
        assertEquals(100, percentOf(17, 17))
        assertEquals(0, percentOf(3, 0))
    }

    @Test
    fun moduleCompletedAtNeedsAllSectionsAndTakesLast() {
        val module = PakarContent.modules.first()
        val partial = module.sections.dropLast(1).map {
            SectionProgress(module.id, it.optionId, true, "2026-12-12T01:00:00Z")
        }
        assertNull(moduleCompletedAt(module, partial))
        val full = module.sections.mapIndexed { index, section ->
            SectionProgress(
                module.id, section.optionId, true,
                "2026-12-12T0${index + 1}:00:00Z",
            )
        }
        assertEquals("2026-12-12T03:00:00Z", moduleCompletedAt(module, full))
        val oneUndone = full.dropLast(1) + full.last().copy(completed = false)
        assertNull(moduleCompletedAt(module, oneUndone))
    }

    @Test
    fun searchReferencesFiltersCaseInsensitively() {
        assertEquals(13, PakarContent.searchReferences("").size)
        assertEquals(13, PakarContent.searchReferences("  ").size)
        val sugiharto = PakarContent.searchReferences("sugiharto")
        assertEquals(1, sugiharto.size)
        assertTrue(sugiharto.single().startsWith("Sugiharto, S. (2014)"))
        assertTrue(PakarContent.searchReferences("tidak-ada").isEmpty())
    }

    @Test
    fun helpAndAboutCoverDisclaimerAndData() {
        assertTrue(PakarContent.helpItems.size >= 6)
        val all = PakarContent.helpItems.joinToString(" ") { it.first + it.second }
        assertTrue(all.contains("online only"))
        assertTrue(all.contains("pengerjaan pertama"))
        assertTrue(all.contains("bukan pengganti"))
        assertTrue(PakarContent.ABOUT_TEXT.contains("bukan pengganti"))
        assertTrue(PakarContent.ABOUT_TEXT.contains("14 pernyataan"))
    }
}
