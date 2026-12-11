package id.ac.umpku.pakar.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarColors
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.util.Validation
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.quiz.formatAttemptDate

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun DetailHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) {
            PakarIcon(
                PakarIcons.Back,
                contentDescription = null,
                size = PakarTokens.IconSizeSmall,
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.back))
        }
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun MenuRow(icon: Int, label: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PakarIcon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(14.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            PakarIcon(
                PakarIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
    Spacer(Modifier.height(10.dp))
}

/**
 * Profil (Fase 5): identitas, ganti nama (tersimpan ke server), jalan ke
 * riwayat, tata cara, bantuan, tentang, sumber, keluar dengan konfirmasi
 * di MainShell. Bagikan APK tidak di rilis pertama (flaky butir 5).
 */
@Composable
fun ProfileScreen(
    profile: UserProfile,
    email: String,
    savingName: Boolean,
    nameError: String?,
    nameSaved: Boolean,
    onSaveName: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSources: () -> Unit,
    onLogout: () -> Unit,
) {
    var name by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var touched by remember { mutableStateOf(false) }
    val fieldError = if (touched) Validation.nameError(name) else null
    ScreenColumn {
        Text(
            stringResource(R.string.profile_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(20.dp))
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PakarIcon(
                    PakarIcons.Profile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(10.dp))
                Text(profile.fullName, style = MaterialTheme.typography.titleLarge)
            }
            if (email.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.profile_email, email),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val consent = formatAttemptDate(profile.consentAt)
            if (consent.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.profile_consent_at, consent),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        InfoCard {
            Text(
                stringResource(R.string.profile_data_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; touched = true },
                label = { Text(stringResource(R.string.auth_full_name)) },
                singleLine = true,
                leadingIcon = {
                    PakarIcon(PakarIcons.Profile, contentDescription = null)
                },
                isError = fieldError != null,
                supportingText = {
                    if (fieldError != null) Text(fieldError)
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (nameError != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    nameError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (nameSaved && name.trim() == profile.fullName) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.profile_name_saved),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarColors.Success,
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    touched = true
                    if (Validation.nameError(name) == null) onSaveName(name)
                },
                enabled = !savingName && name.trim() != profile.fullName,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                if (savingName) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(stringResource(R.string.profile_save_name))
            }
        }
        Spacer(Modifier.height(16.dp))
        MenuRow(PakarIcons.Clock, stringResource(R.string.history_title), onOpenHistory)
        MenuRow(PakarIcons.Materials, stringResource(R.string.guide_title), onOpenGuide)
        MenuRow(PakarIcons.Help, stringResource(R.string.help_title), onOpenHelp)
        MenuRow(PakarIcons.Info, stringResource(R.string.about_title), onOpenAbout)
        MenuRow(PakarIcons.Document, stringResource(R.string.sources_title), onOpenSources)
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            PakarIcon(PakarIcons.Logout, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.auth_logout))
        }
    }
}

/** Bantuan: tanya-jawab singkat dari PakarContent. */
@Composable
fun HelpScreen(onBack: () -> Unit) {
    ScreenColumn {
        DetailHeader(stringResource(R.string.help_title), onBack)
        PakarContent.helpItems.forEach { (question, answer) ->
            InfoCard {
                Text(question, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** Tentang: teks tentang + disclaimer + versi + institusi. */
@Composable
fun AboutScreen(versionName: String, onBack: () -> Unit) {
    ScreenColumn {
        DetailHeader(stringResource(R.string.about_title), onBack)
        InfoCard {
            Text(
                stringResource(R.string.app_full_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                PakarContent.ABOUT_TEXT,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.about_version, versionName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.institution),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Sumber: 8 referensi revisi dengan pencarian + Sumber & catatan. */
@Composable
fun SourcesScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val results = PakarContent.searchReferences(query)
    ScreenColumn {
        DetailHeader(stringResource(R.string.sources_title), onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.sources_search_hint)) },
            singleLine = true,
            leadingIcon = { PakarIcon(PakarIcons.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        if (results.isEmpty()) {
            InfoCard {
                Text(
                    stringResource(R.string.sources_empty, query.trim()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            results.forEachIndexed { index, reference ->
                InfoCard {
                    Text(
                        "${PakarContent.references.indexOf(reference) + 1}. $reference",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        InfoCard {
            Text(
                stringResource(R.string.home_sources_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                PakarContent.SOURCES_AND_NOTES,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
