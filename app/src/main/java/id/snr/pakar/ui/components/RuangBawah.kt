package id.snr.pakar.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Ruang yang harus disisakan isi layar di bawah (tinggi navigasi bawah bila tampil). */
val LocalRuangBawah = staticCompositionLocalOf<Dp> { 0.dp }
