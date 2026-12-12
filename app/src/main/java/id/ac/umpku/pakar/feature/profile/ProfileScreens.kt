package id.ac.umpku.pakar.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarBanner
import id.ac.umpku.pakar.core.designsystem.PakarBannerKind
import id.ac.umpku.pakar.core.designsystem.PakarCard
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIconBadge
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarSearchField
import id.ac.umpku.pakar.core.designsystem.PakarSecondaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTextField
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.PakarTopBar
import id.ac.umpku.pakar.core.designsystem.pakarStaggerEnter
import id.ac.umpku.pakar.core.util.Validation
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.quiz.formatAttemptDate

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(PakarTokens.Background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = PakarTokens.ScreenPadding,
                vertical = PakarTokens.Space6,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = PakarTokens.ScreenContentMaxWidth).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun MenuRow(
    icon: Int,
    label: String,
    index: Int,
    onClick: () -> Unit,
) {
    PakarCard(
        modifier = Modifier.pakarStaggerEnter(index),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PakarIconBadge(icon)
            Spacer(Modifier.width(PakarTokens.Space3))
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            PakarIcon(
                PakarIcons.ChevronRight,
                contentDescription = null,
                tint = PakarTokens.Primary,
            )
        }
    }
    Spacer(Modifier.height(PakarTokens.Space3))
}

@Composable
private fun IdentityRow(icon: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PakarIcon(
            icon,
            contentDescription = null,
            tint = PakarTokens.Primary,
            size = PakarTokens.IconSizeSmall,
        )
        Spacer(Modifier.width(PakarTokens.Space2))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = PakarTokens.TextSecondary,
        )
    }
}

/**
 * Profil hidup (Fase U6 plan-ui-ux.md): identitas beravatar gradasi,
 * ganti nama (tersimpan ke server) dengan banner umpan balik, menu
 * masuk berurutan, keluar dengan konfirmasi di MainShell. Semua dari
 * komponen designsystem; isi, validasi, dan alur sama seperti Fase 5.
 * Bagikan APK tidak di rilis pertama (flaky butir 5).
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
    // K3: ketikan nama tahan rotasi; kunci nama server agar nilai baru
    // dari server menggantikan simpanan lama setelah tersimpan.
    var name by rememberSaveable(profile.fullName) {
        mutableStateOf(profile.fullName)
    }
    var touched by rememberSaveable { mutableStateOf(false) }
    val fieldError = if (touched) Validation.nameError(name) else null
    ScreenColumn {
        PakarTopBar(
            title = stringResource(R.string.profile_title),
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space5))
        PakarCard(
            modifier = Modifier.pakarStaggerEnter(1),
            containerColor = PakarTokens.PrimaryPastelSoft,
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(PakarTokens.HeroGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            profile.fullName.trim().firstOrNull()
                                ?.uppercase() ?: "?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Text(
                        profile.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = PakarTokens.TextPrimary,
                    )
                }
                if (email.isNotEmpty()) {
                    Spacer(Modifier.height(PakarTokens.Space3))
                    IdentityRow(
                        PakarIcons.Mail,
                        stringResource(R.string.profile_email, email),
                    )
                }
                val consent = formatAttemptDate(profile.consentAt)
                if (consent.isNotEmpty()) {
                    Spacer(Modifier.height(PakarTokens.Space2))
                    IdentityRow(
                        PakarIcons.ShieldCheck,
                        stringResource(R.string.profile_consent_at, consent),
                    )
                }
            }
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarCard(modifier = Modifier.pakarStaggerEnter(2)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarIconBadge(PakarIcons.Profile)
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Text(
                        stringResource(R.string.profile_data_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(PakarTokens.Space4))
                PakarTextField(
                    value = name,
                    onValueChange = { name = it; touched = true },
                    label = stringResource(R.string.auth_full_name),
                    error = fieldError,
                    leadingIcon = PakarIcons.Profile,
                )
                PakarBanner(message = nameError)
                if (nameError != null) {
                    Spacer(Modifier.height(PakarTokens.Space3))
                }
                PakarBanner(
                    message = if (nameSaved && name.trim() == profile.fullName) {
                        stringResource(R.string.profile_name_saved)
                    } else {
                        null
                    },
                    kind = PakarBannerKind.Success,
                )
                if (nameSaved && name.trim() == profile.fullName) {
                    Spacer(Modifier.height(PakarTokens.Space3))
                }
                PakarPrimaryButton(
                    text = stringResource(R.string.profile_save_name),
                    onClick = {
                        touched = true
                        if (Validation.nameError(name) == null) onSaveName(name)
                    },
                    loading = savingName,
                    enabled = !savingName && name.trim() != profile.fullName,
                )
            }
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        MenuRow(
            PakarIcons.Clock, stringResource(R.string.history_title), 3,
            onOpenHistory,
        )
        MenuRow(
            PakarIcons.Materials, stringResource(R.string.guide_title), 4,
            onOpenGuide,
        )
        MenuRow(
            PakarIcons.Help, stringResource(R.string.help_title), 5,
            onOpenHelp,
        )
        MenuRow(
            PakarIcons.Info, stringResource(R.string.about_title), 6,
            onOpenAbout,
        )
        MenuRow(
            PakarIcons.Document, stringResource(R.string.sources_title), 7,
            onOpenSources,
        )
        Spacer(Modifier.height(PakarTokens.Space2))
        PakarSecondaryButton(
            text = stringResource(R.string.auth_logout),
            onClick = onLogout,
            icon = PakarIcons.Logout,
            modifier = Modifier.pakarStaggerEnter(8),
        )
    }
}

/** Bantuan hidup (Fase U6): kartu tanya-jawab masuk berurutan. */
@Composable
fun HelpScreen(onBack: () -> Unit) {
    ScreenColumn {
        PakarTopBar(
            title = stringResource(R.string.help_title),
            backLabel = stringResource(R.string.back),
            onBack = onBack,
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        // P4: jalur hapus data dan kontak petugas tampil paling atas.
        PakarCard(
            modifier = Modifier.pakarStaggerEnter(1),
            containerColor = PakarTokens.PrimaryPastelSoft,
        ) {
            Row(verticalAlignment = Alignment.Top) {
                PakarIconBadge(PakarIcons.ShieldCheck)
                Spacer(Modifier.width(PakarTokens.Space3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.help_delete_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(PakarTokens.Space2))
                    Text(
                        stringResource(R.string.help_delete_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(PakarTokens.Space3))
        PakarContent.helpItems.forEachIndexed { index, (question, answer) ->
            PakarCard(modifier = Modifier.pakarStaggerEnter(1 + index)) {
                Row(verticalAlignment = Alignment.Top) {
                    PakarIconBadge(PakarIcons.Help)
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            question,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(PakarTokens.Space2))
                        Text(
                            answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space3))
        }
    }
}

/** Tentang hidup (Fase U6): merek, disclaimer, versi, institusi. */
@Composable
fun AboutScreen(versionName: String, onBack: () -> Unit) {
    ScreenColumn {
        PakarTopBar(
            title = stringResource(R.string.about_title),
            backLabel = stringResource(R.string.back),
            onBack = onBack,
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarCard(
            modifier = Modifier.pakarStaggerEnter(1),
            containerColor = PakarTokens.PrimaryPastelSoft,
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(PakarTokens.HeroGradient),
                        contentAlignment = Alignment.Center,
                    ) {
                        PakarIcon(
                            PakarIcons.Ribbon,
                            contentDescription = null,
                            tint = Color.White,
                        )
                    }
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.app_full_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = PakarTokens.PrimaryDark,
                        )
                        Text(
                            stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space4))
                Text(
                    PakarContent.ABOUT_TEXT,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextPrimary,
                )
                Spacer(Modifier.height(PakarTokens.Space4))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(PakarTokens.ShapePill)
                            .background(PakarTokens.PrimaryPastel)
                            .padding(
                                horizontal = PakarTokens.Space3,
                                vertical = PakarTokens.Space1,
                            ),
                    ) {
                        Text(
                            stringResource(R.string.about_version, versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = PakarTokens.PrimaryDark,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Text(
                        stringResource(R.string.institution),
                        style = MaterialTheme.typography.bodySmall,
                        color = PakarTokens.TextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/**
 * Sumber hidup (Fase U6): pencarian pill designsystem, kartu referensi
 * bernomor masuk berurutan, keadaan kosong, Sumber & catatan.
 */
@Composable
fun SourcesScreen(onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val results = PakarContent.searchReferences(query)
    ScreenColumn {
        PakarTopBar(
            title = stringResource(R.string.sources_title),
            backLabel = stringResource(R.string.back),
            onBack = onBack,
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarSearchField(
            value = query,
            onValueChange = { query = it },
            label = stringResource(R.string.sources_search_hint),
            modifier = Modifier.pakarStaggerEnter(1),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        if (results.isEmpty()) {
            PakarCard(modifier = Modifier.pakarStaggerEnter(2)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarIconBadge(PakarIcons.Search)
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Text(
                        stringResource(R.string.sources_empty, query.trim()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = PakarTokens.TextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            results.forEachIndexed { index, reference ->
                PakarCard(modifier = Modifier.pakarStaggerEnter(2 + index)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(PakarTokens.BadgeCompact)
                                .clip(CircleShape)
                                .background(PakarTokens.PrimaryPastel),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${PakarContent.references.indexOf(reference) + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PakarTokens.PrimaryDark,
                            )
                        }
                        Spacer(Modifier.width(PakarTokens.Space3))
                        Text(
                            reference,
                            style = MaterialTheme.typography.bodyLarge,
                            color = PakarTokens.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space3))
            }
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        PakarCard(
            modifier = Modifier.pakarStaggerEnter(2 + results.size),
            containerColor = PakarTokens.PrimaryPastelSoft,
        ) {
            Row(verticalAlignment = Alignment.Top) {
                PakarIconBadge(PakarIcons.Document)
                Spacer(Modifier.width(PakarTokens.Space3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.home_sources_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(PakarTokens.Space2))
                    Text(
                        PakarContent.SOURCES_AND_NOTES,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
            }
        }
    }
}
