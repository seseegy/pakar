package id.snr.pakar.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.snr.pakar.AppContainer
import id.snr.pakar.appContainer

/** Membuat ViewModel layar dengan objek dari [AppContainer]. */
@Composable
inline fun <reified VM : ViewModel> pakarViewModel(crossinline buat: (AppContainer) -> VM): VM {
    val container = LocalContext.current.appContainer
    return viewModel(factory = viewModelFactory { initializer { buat(container) } })
}
