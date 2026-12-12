package id.snr.pakar

import android.app.Application
import android.content.Context

/** Titik awal aplikasi PAKAR. Menyimpan [AppContainer] untuk seluruh layar. */
class PAKARApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

/** Mengambil [AppContainer] dari Context mana pun. */
val Context.appContainer: AppContainer
    get() = (applicationContext as PAKARApp).container
