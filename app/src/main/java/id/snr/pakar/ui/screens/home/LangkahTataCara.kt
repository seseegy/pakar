package id.snr.pakar.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.TataCara
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua

/** Langkah tata cara penggunaan (dokumen revisi), dipakai di Panduan dan Beranda. */
@Composable
fun LangkahTataCara(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TataCara.langkah.forEachIndexed { i, (judul, isi) ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LencanaNomor(i + 1)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(judul, style = MaterialTheme.typography.titleMedium, color = Anggur)
                    Text(isi, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
                }
            }
        }
    }
}
