package id.ac.umpku.pakar.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Header PAKAR (Fase U2 plan-ui-ux.md): merek gradasi dengan ikon pita,
 * judul dan subjudul masuk berurutan, tombol kembali satu bentuk.
 */
@Composable
fun PakarBrandRow(modifier: Modifier = Modifier, appName: String) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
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
        Text(
            appName,
            style = MaterialTheme.typography.headlineMedium,
            color = PakarTokens.Primary,
        )
    }
}

@Composable
fun PakarScreenHeader(
    appName: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StaggeredEnter(index = 0) {
            PakarBrandRow(appName = appName)
        }
        Spacer(Modifier.height(PakarTokens.Space5))
        StaggeredEnter(index = 1) {
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(PakarTokens.Space1))
        StaggeredEnter(index = 2) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = PakarTokens.TextSecondary,
            )
        }
    }
}

/** Header layar detail: kembali, judul, subjudul opsional. */
@Composable
fun PakarTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (onBack != null && backLabel != null) {
            PakarBackButton(label = backLabel, onClick = onBack)
            Spacer(Modifier.height(PakarTokens.Space2))
        }
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            color = PakarTokens.Primary,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(PakarTokens.Space1))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = PakarTokens.TextSecondary,
            )
        }
    }
}

/** Indikator langkah panduan: titik memanjang spring pada langkah aktif. */
@Composable
fun PakarStepIndicator(
    stepCount: Int,
    activeStep: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = PakarTokens.Space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(stepCount) { index ->
            val active = index == activeStep
            val done = index < activeStep
            val width = androidx.compose.animation.core.animateDpAsState(
                targetValue = if (active) 28.dp else 10.dp,
                animationSpec = PakarMotion.springIndicator(),
                label = "pakarStepWidth",
            )
            Box(
                modifier = Modifier
                    .size(width = width.value, height = 10.dp)
                    .clip(PakarTokens.ShapePill)
                    .background(
                        when {
                            active -> PakarTokens.Primary
                            done -> PakarTokens.PrimarySoft
                            else -> PakarTokens.OutlineSoft
                        },
                    ),
            )
            if (index < stepCount - 1) {
                Spacer(Modifier.width(PakarTokens.Space2))
            }
        }
    }
}
