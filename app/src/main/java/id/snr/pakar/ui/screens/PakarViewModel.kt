package id.snr.pakar.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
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

/**
 * Seperti [pakarViewModel], ditambah [SavedStateHandle] agar isian layar bertahan saat
 * Android menutup aplikasi di latar belakang lalu membukanya lagi.
 */
@Composable
inline fun <reified VM : ViewModel> pakarViewModelTersimpan(
    crossinline buat: (AppContainer, SavedStateHandle) -> VM,
): VM {
    val container = LocalContext.current.appContainer
    return viewModel(factory = viewModelFactory { initializer { buat(container, createSavedStateHandle()) } })
}
