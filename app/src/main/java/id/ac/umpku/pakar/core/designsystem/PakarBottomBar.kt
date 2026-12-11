package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Satu tujuan navigasi utama PAKAR. */
data class PakarNavItem(
    @DrawableRes val icon: Int,
    val label: String,
)

/**
 * Navigasi PAKAR (Fase U3 plan-ui-ux.md): pill indikator pastel meluncur
 * dengan spring mengikuti tab aktif, ikon aktif naik dan membesar, label
 * aktif menebal. Mengganti NavigationBar/NavigationRail standar.
 * [indicatorDimmed] dipakai saat layar detail terbuka: pill tetap menunjuk
 * tab asal, tetapi meredup supaya tidak terasa terpilih penuh.
 */
@Composable
fun PakarBottomBar(
    items: List<PakarNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    indicatorDimmed: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PakarTokens.Surface,
        shadowElevation = PakarTokens.ElevationRaised,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(PakarTokens.OutlineSoft),
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = PakarTokens.Space2,
                        vertical = PakarTokens.Space2,
                    )
                    .height(PakarTokens.BottomBarHeight - PakarTokens.Space4),
            ) {
                val itemWidth = maxWidth / items.size
                val reduced = rememberReducedMotion()
                val pillOffset by animateDpAsState(
                    targetValue = itemWidth * selectedIndex.coerceIn(0, items.lastIndex),
                    animationSpec = if (reduced) {
                        androidx.compose.animation.core.tween(PakarTokens.DurationFast)
                    } else {
                        PakarMotion.springIndicator()
                    },
                    label = "pakarBottomPill",
                )
                val pillAlpha by animateFloatAsState(
                    targetValue = if (indicatorDimmed) 0.45f else 1f,
                    animationSpec = PakarMotion.springGentle(),
                    label = "pakarBottomPillAlpha",
                )
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .padding(horizontal = PakarTokens.Space1)
                        .clip(PakarTokens.ShapePill)
                        .background(
                            PakarTokens.PrimaryPastel.copy(alpha = pillAlpha),
                        ),
                )
                Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                    items.forEachIndexed { index, item ->
                        PakarNavTab(
                            item = item,
                            selected = index == selectedIndex && !indicatorDimmed,
                            onClick = { onSelect(index) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

/** Rail layar lebar: pill yang sama, meluncur vertikal. */
@Composable
fun PakarNavRail(
    items: List<PakarNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    indicatorDimmed: Boolean = false,
) {
    Surface(
        modifier = modifier.width(96.dp).fillMaxHeight(),
        color = PakarTokens.Surface,
        shadowElevation = PakarTokens.ElevationRaised,
    ) {
        Row {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        horizontal = PakarTokens.Space2,
                        vertical = PakarTokens.Space6,
                    ),
            ) {
                val itemHeight = 76.dp
                val reduced = rememberReducedMotion()
                val pillOffset by animateDpAsState(
                    targetValue = itemHeight * selectedIndex.coerceIn(0, items.lastIndex),
                    animationSpec = if (reduced) {
                        androidx.compose.animation.core.tween(PakarTokens.DurationFast)
                    } else {
                        PakarMotion.springIndicator()
                    },
                    label = "pakarRailPill",
                )
                val pillAlpha by animateFloatAsState(
                    targetValue = if (indicatorDimmed) 0.45f else 1f,
                    animationSpec = PakarMotion.springGentle(),
                    label = "pakarRailPillAlpha",
                )
                Box(
                    modifier = Modifier
                        .offset(y = pillOffset)
                        .fillMaxWidth()
                        .height(itemHeight)
                        .padding(vertical = PakarTokens.Space1)
                        .clip(PakarTokens.ShapeLarge)
                        .background(
                            PakarTokens.PrimaryPastel.copy(alpha = pillAlpha),
                        ),
                )
                Column {
                    items.forEachIndexed { index, item ->
                        PakarNavTab(
                            item = item,
                            selected = index == selectedIndex && !indicatorDimmed,
                            onClick = { onSelect(index) },
                            modifier = Modifier.fillMaxWidth().height(itemHeight),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(PakarTokens.OutlineSoft),
            )
        }
    }
}

@Composable
private fun PakarNavTab(
    item: PakarNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    val iconScale by animateFloatAsState(
        targetValue = if (selected && !reduced) 1.15f else 1f,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarNavIconScale",
    )
    val iconLift by animateDpAsState(
        targetValue = if (selected && !reduced) (-2).dp else 0.dp,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarNavIconLift",
    )
    val tint by animateColorAsState(
        targetValue = if (selected) PakarTokens.PrimaryDark else PakarTokens.TextMuted,
        animationSpec = PakarMotion.springGentle(),
        label = "pakarNavTint",
    )
    Column(
        modifier = modifier
            .clip(PakarTokens.ShapePill)
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .pakarPressable(pressedScale = 0.94f, onClick = onClick)
            .padding(vertical = PakarTokens.Space2),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarIcon(
            item.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .offset(y = iconLift)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
        Spacer(Modifier.height(PakarTokens.Space1))
        Text(
            item.label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
