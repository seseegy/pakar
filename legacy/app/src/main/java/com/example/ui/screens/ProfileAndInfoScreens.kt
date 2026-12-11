package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.PakarContent
import com.example.data.repository.UserProfile
import com.example.ui.components.InstitutionFooter
import com.example.ui.components.PakarBrandBadge
import com.example.ui.components.Profile3dAvatar
import com.example.ui.components.UmpkuLogoSlot
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.PinkBackground
import com.example.ui.theme.PinkOutline
import com.example.ui.theme.PinkPastel
import com.example.ui.theme.PinkPastelLight
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkPrimaryDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.AppFileSharer
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    user: UserProfile,
    onUpdateFullName: (String, () -> Unit) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenReferences: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDataDiriDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Profil",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, PinkOutline),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Profile3dAvatar(fullName = user.fullName)
                        Text(
                            text = user.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = PinkPastel
                        ) {
                            Text(
                                text = "@${user.username}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PinkPrimaryDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            item {
                ProfileMenuRow(
                    title = "Data Diri",
                    subtitle = "Lihat dan perbarui nama lengkap",
                    icon = Icons.Rounded.Badge,
                    testTag = "profile_menu_data_diri",
                    onClick = { showDataDiriDialog = true }
                )
            }
            item {
                ProfileMenuRow(
                    title = "Riwayat Pembelajaran",
                    subtitle = "Catatan materi dan unduh ulang PDF kuis",
                    icon = Icons.Rounded.History,
                    testTag = "profile_menu_history",
                    onClick = onOpenHistory
                )
            }
            item {
                ProfileMenuRow(
                    title = "Tata Cara Penggunaan",
                    subtitle = "4 langkah mudah belajar bersama PAKAR",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    testTag = "profile_menu_guide",
                    onClick = onOpenGuide
                )
            }
            item {
                ProfileMenuRow(
                    title = "Bantuan",
                    subtitle = "Panduan singkat penggunaan aplikasi",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    testTag = "profile_menu_help",
                    onClick = { showHelpDialog = true }
                )
            }
            item {
                ProfileMenuRow(
                    title = "Tentang Aplikasi",
                    subtitle = "Informasi aplikasi dan UMPKU Surakarta",
                    icon = Icons.Rounded.Info,
                    testTag = "profile_menu_about",
                    onClick = onOpenAbout
                )
            }
            item {
                ProfileMenuRow(
                    title = "Sumber Referensi",
                    subtitle = "Daftar 13 rujukan ilmiah dan catatan",
                    icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                    testTag = "profile_menu_references",
                    onClick = onOpenReferences
                )
            }
            item {
                ProfileMenuRow(
                    title = "Bagikan Aplikasi",
                    subtitle = "Kirim file aplikasi (.apk) atau info PAKAR",
                    icon = Icons.Rounded.Share,
                    testTag = "profile_menu_share",
                    onClick = { showShareDialog = true }
                )
            }

            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("profile_logout_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, ErrorRed.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar", fontWeight = FontWeight.SemiBold)
                }
            }

            item {
                InstitutionFooter()
            }
        }
    }

    if (showDataDiriDialog) {
        var editedName by remember(user.fullName) { mutableStateOf(user.fullName) }
        AlertDialog(
            onDismissRequest = { showDataDiriDialog = false },
            title = { Text("Data Diri", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Username: @${user.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PinkPrimaryDark,
                        fontWeight = FontWeight.Medium
                    )
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        colors = pakarTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateFullName(editedName) {
                            showDataDiriDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDataDiriDialog = false }) {
                    Text("Tutup", color = PinkPrimaryDark)
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Bantuan PAKAR", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Baca semua pilihan pada 4 materi edukasi sampai ikon centang hijau muncul.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Kerjakan kuis 14 soal Benar/Salah setelah membaca materi.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "3. Unduh hasil kuis dalam format PDF A4 langsung dari halaman Hasil atau Riwayat Pembelajaran.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "4. Jika menemukan benjolan atau keluhan pada payudara, segera periksakan ke puskesmas, klinik, atau rumah sakit terdekat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PinkPrimaryDark,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text("Mengerti")
                }
            }
        )
    }

    if (showShareDialog) {
        var isPreparingApk by remember { mutableStateOf(false) }
        var shareStatusMessage by remember { mutableStateOf<String?>(null) }
        var shareIsError by remember { mutableStateOf(false) }

        val saveApkSafLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
        ) { targetUri ->
            if (targetUri != null) {
                scope.launch {
                    isPreparingApk = true
                    shareStatusMessage = null
                    shareIsError = false
                    val res = AppFileSharer.writeApkToUri(context, targetUri)
                    isPreparingApk = false
                    res.fold(
                        onSuccess = { msg ->
                            shareStatusMessage = msg
                        },
                        onFailure = { err ->
                            shareIsError = true
                            shareStatusMessage = err.message ?: "Gagal menyimpan file APK ke lokasi pilihan."
                        }
                    )
                }
            }
        }

        AlertDialog(
            onDismissRequest = { if (!isPreparingApk) showShareDialog = false },
            title = { Text("Bagikan Aplikasi PAKAR", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Anda dapat membagikan langsung file instalasi aplikasi (.apk) agar orang lain bisa mengunduh dan memasangnya di HP Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    if (isPreparingApk) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PinkPrimary,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Menyiapkan file PAKAR_UMPKU_Surakarta.apk...",
                                style = MaterialTheme.typography.bodySmall,
                                color = PinkPrimaryDark
                            )
                        }
                    }

                    if (shareStatusMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (shareIsError) ErrorRed.copy(alpha = 0.08f) else PinkPastelLight,
                            border = BorderStroke(1.dp, if (shareIsError) ErrorRed.copy(alpha = 0.4f) else PinkOutline)
                        ) {
                            Text(
                                text = shareStatusMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (shareIsError) ErrorRed else PinkPrimaryDark,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                isPreparingApk = true
                                shareStatusMessage = null
                                shareIsError = false
                                val res = AppFileSharer.prepareApkForSharing(context)
                                isPreparingApk = false
                                res.fold(
                                    onSuccess = { prepared ->
                                        try {
                                            val chooser = AppFileSharer.buildShareApkChooser(context, prepared)
                                            context.startActivity(chooser)
                                            shareStatusMessage = "File ${prepared.fileName} (${prepared.sizeMbLabel}) siap dikirim."
                                        } catch (_: Exception) {
                                            shareIsError = true
                                            shareStatusMessage = "Tidak ada aplikasi penerima (seperti WhatsApp/Drive) di perangkat ini. Gunakan \"Simpan ke Drive / Pilih Folder\"."
                                        }
                                    },
                                    onFailure = { err ->
                                        shareIsError = true
                                        shareStatusMessage = err.message ?: "Gagal menyiapkan file aplikasi."
                                    }
                                )
                            }
                        },
                        enabled = !isPreparingApk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_apk_file_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Bagikan File (.apk)", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            shareStatusMessage = null
                            shareIsError = false
                            try {
                                saveApkSafLauncher.launch("PAKAR_UMPKU_Surakarta.apk")
                            } catch (_: Exception) {
                                shareIsError = true
                                shareStatusMessage = "Pemilih folder/Drive tidak tersedia di perangkat ini. Coba \"Simpan File (.apk) ke Unduhan\"."
                            }
                        },
                        enabled = !isPreparingApk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_apk_saf_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PinkOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkPrimaryDark)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan ke Drive / Pilih Folder")
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isPreparingApk = true
                                shareStatusMessage = null
                                shareIsError = false
                                val res = AppFileSharer.saveApkToDownloads(context)
                                isPreparingApk = false
                                res.fold(
                                    onSuccess = { msg ->
                                        shareStatusMessage = msg
                                    },
                                    onFailure = { err ->
                                        shareIsError = true
                                        shareStatusMessage = err.message ?: "Gagal menyimpan file APK."
                                    }
                                )
                            }
                        },
                        enabled = !isPreparingApk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_apk_downloads_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PinkOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkPrimaryDark)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan File (.apk) ke Unduhan")
                    }

                    TextButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Kenali, cegah, dan pahami kanker payudara bersama PAKAR (Platform Aplikasi Kanker) dari Universitas Muhammadiyah PKU Surakarta."
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Info PAKAR"))
                        },
                        enabled = !isPreparingApk,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("share_text_button")
                    ) {
                        Text("Bagikan Pesan Info Aplikasi", color = PinkPrimaryDark)
                    }

                    Text(
                        text = "Catatan: Saat penerima membuka file .apk di Android, sistem akan meminta konfirmasi \"Izinkan dari sumber ini\" satu kali sebelum pemasangan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { if (!isPreparingApk) showShareDialog = false }
                ) {
                    Text("Tutup", color = TextPrimary)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari Akun?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Progres belajarmu sudah tersimpan dan tetap tersedia saat masuk kembali.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    modifier = Modifier.testTag("confirm_logout_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, PinkOutline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PinkPastel,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = PinkPrimary)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = PinkPrimary
            )
        }
    }
}

@Composable
fun AboutScreen(
    onOpenReferences: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "Tentang Aplikasi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                PakarBrandBadge(logoSize = 56.dp)

                UmpkuLogoSlot(compact = false)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, PinkOutline),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.about_app_text),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                }

                Button(
                    onClick = onOpenReferences,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("about_to_references_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.LibraryBooks, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lihat Sumber Referensi", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ReferencesScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredRefs = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) PakarContent.references
        else PakarContent.references.filter { it.citationText.contains(q, ignoreCase = true) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("references_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = "SUMBER REFERENSI",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PinkPrimaryDark
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari penulis atau tahun referensi...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = pakarTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("references_search_input")
                    )
                }

                items(filteredRefs, key = { it.id }) { ref ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (ref.id % 2 == 1) PinkPastelLight else Color.White,
                        border = BorderStroke(1.dp, PinkOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PinkPastel,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${ref.id}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PinkPrimaryDark
                                    )
                                }
                            }
                            Text(
                                text = ref.citationText,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PinkPastel,
                        border = BorderStroke(1.dp, PinkOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Sumber dan Catatan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PinkPrimaryDark
                            )
                            Text(
                                text = stringResource(id = R.string.sources_and_notes_text),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                item {
                    InstitutionFooter()
                }
            }
        }
    }
}
