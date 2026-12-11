package id.snr.pakar.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Bentuk dan jarak PAKAR, plan.md bagian 4.3.

/** Bentuk yang dipakai berulang. */
object PAKARShape {
    /** Sudut kartu 20 dp. */
    val Kartu = RoundedCornerShape(20.dp)

    /** Sudut tombol 16 dp. */
    val Tombol = RoundedCornerShape(16.dp)

    /** Sudut chip: penuh (pill). */
    val Chip = RoundedCornerShape(percent = 50)
}

/** Jarak dan ukuran yang dipakai berulang. */
object PAKARDimens {
    /** Jarak tepi layar. */
    val TepiLayar = 20.dp

    /** Jarak antarbagian. */
    val AntarBagian = 24.dp

    /** Jarak antarkartu. */
    val AntarKartu = 12.dp

    /** Jarak dalam kartu. */
    val DalamKartu = 16.dp

    /** Tinggi minimum elemen yang bisa disentuh. */
    val MinSentuh = 48.dp

    /** Tinggi minimum tombol utama. */
    val TinggiTombol = 52.dp

    /** Tebal garis tepi kartu. */
    val GarisKartu = 1.dp

    /** Lebar maksimum teks materi, sekitar 60–70 karakter per baris. */
    val LebarMaksTeks = 600.dp
}

val PAKARShapes = Shapes(
    medium = PAKARShape.Tombol,
    large = PAKARShape.Kartu,
)
