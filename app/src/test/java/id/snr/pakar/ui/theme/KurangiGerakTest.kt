package id.snr.pakar.ui.theme

import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** plan.md 4.9: "Hapus animasi" di pengaturan HP dihormati. */
@RunWith(RobolectricTestRunner::class)
class KurangiGerakTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun skalaNolBerartiKurangiGerak() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        assertTrue(kurangiGerakAktif(context))
    }

    @Test
    fun skalaNormalBerartiAnimasiJalan() {
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        assertFalse(kurangiGerakAktif(context))
    }
}
