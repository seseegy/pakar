package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.IllustrationType
import com.example.ui.theme.PinkOutline
import com.example.ui.theme.PinkPastel
import com.example.ui.theme.PinkPastelLight
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkPrimaryDark
import com.example.ui.theme.PinkSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PakarBrandBadge(
    modifier: Modifier = Modifier,
    logoSize: Dp = 44.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(logoSize),
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 4.dp,
            color = PinkPrimary
        ) {
            Image(
                painter = painterResource(id = R.drawable.pakar_app_icon),
                contentDescription = "Logo PAKAR",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column {
            Text(
                text = "PAKAR",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PinkPrimaryDark
            )
            Text(
                text = "Platform Aplikasi Kanker",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

/**
 * Official Universitas Muhammadiyah PKU Surakarta (UMPKU) logo lockup.
 * Preserves the exact original shape, colors, lettering, and proportions (1280:388).
 */
@Composable
fun UmpkuLogoSlot(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, PinkOutline),
        shadowElevation = 1.dp
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = if (compact) 12.dp else 16.dp,
                vertical = if (compact) 8.dp else 10.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_umpku_official),
                contentDescription = "Logo resmi Universitas Muhammadiyah PKU Surakarta (UMPKU)",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(if (compact) 196.dp else 264.dp)
                    .aspectRatio(1280f / 388f)
            )
        }
    }
}

@Composable
fun InstitutionFooter(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        UmpkuLogoSlot(compact = true)
        Text(
            text = "PAKAR • Universitas Muhammadiyah PKU Surakarta",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Profile3dAvatar(
    fullName: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    val initial = fullName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(PinkPastel, PinkSoft, PinkPrimary),
                    center = Offset(0.3f, 0.25f)
                )
            )
            .border(3.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.24f),
                radius = this.size.minDimension * 0.24f,
                center = Offset(this.size.width * 0.3f, this.size.height * 0.26f)
            )
        }
        Text(
            text = initial,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun MaterialIllustrationCard(
    illustrationType: IllustrationType,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, PinkOutline),
        shadowElevation = 2.dp
    ) {
        when (illustrationType) {
            IllustrationType.MEDICAL_ANATOMY -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_medical_anatomy,
                    contentDescription = "Ilustrasi medis 3D anatomi payudara, saluran susu, kelenjar susu, sel normal dan sel abnormal",
                    aspectRatio = 4f / 3f,
                    badgeText = "Ilustrasi Medis 3D",
                    caption = "Anatomi payudara (duktus & lobulus), sel normal, dan pertumbuhan sel abnormal",
                    backgroundColor = Color.White
                )
            }
            IllustrationType.CARE_CONSULTATION -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_care_consultation,
                    contentDescription = "Ilustrasi clay 3D dokter menjelaskan pengobatan kepada pasien di ruang konsultasi",
                    aspectRatio = 16f / 9f,
                    badgeText = "Perawatan & Dukungan",
                    caption = "Konsultasi terbuka bersama tenaga kesehatan untuk penanganan tepat",
                    backgroundColor = PinkPastelLight
                )
            }
            IllustrationType.KENALI_KONDISIMU -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_clay_kenali_kondisi,
                    contentDescription = "Ilustrasi clay 3D perempuan Indonesia mempelajari faktor risiko dan kondisi kesehatan payudara",
                    aspectRatio = 16f / 9f,
                    badgeText = "Kenali Kondisimu",
                    caption = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin",
                    backgroundColor = PinkPastelLight
                )
            }
            IllustrationType.SADARI_STEPS -> {
                SadariModestIllustration()
            }
            IllustrationType.LIFESTYLE_NUTRITION -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_clay_lifestyle_nutrition,
                    contentDescription = "Ilustrasi clay 3D pola makan sehat kaya sayur, buah, dan protein",
                    aspectRatio = 16f / 9f,
                    badgeText = "Pola Makan Sehat",
                    caption = "Perbanyak sayur, buah, dan protein serta kurangi makanan cepat saji",
                    backgroundColor = PinkPastelLight
                )
            }
            IllustrationType.LIFESTYLE_ACTIVITY -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_clay_lifestyle_activity,
                    contentDescription = "Ilustrasi clay 3D perempuan Indonesia berjalan santai sebagai aktivitas fisik rutin",
                    aspectRatio = 16f / 9f,
                    badgeText = "Aktivitas Fisik",
                    caption = "Lakukan gerak ringan secara rutin sesuai kemampuan tubuh",
                    backgroundColor = PinkPastelLight
                )
            }
            IllustrationType.LIFESTYLE_STRESS -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_clay_lifestyle_stress,
                    contentDescription = "Ilustrasi clay 3D perempuan Indonesia berkerudung melakukan relaksasi napas dalam",
                    aspectRatio = 16f / 9f,
                    badgeText = "Kelola Stres",
                    caption = "Tarik napas dalam, beribadah, dan berbagi cerita dengan orang terdekat",
                    backgroundColor = PinkPastelLight
                )
            }
            IllustrationType.LIFESTYLE_REST -> {
                Clay3dIllustrationFrame(
                    drawableRes = R.drawable.img_clay_lifestyle_rest,
                    contentDescription = "Ilustrasi clay 3D suasana kamar tidur nyaman untuk istirahat dan pemulihan tubuh",
                    aspectRatio = 16f / 9f,
                    badgeText = "Istirahat Cukup",
                    caption = "Tidur cukup dan teratur membantu pemulihan serta kebugaran tubuh",
                    backgroundColor = PinkPastelLight
                )
            }
        }
    }
}

@Composable
private fun Clay3dIllustrationFrame(
    drawableRes: Int,
    contentDescription: String,
    aspectRatio: Float,
    badgeText: String,
    caption: String,
    backgroundColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspectRatio)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(PinkPastelLight, Color.White)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = PinkPastel,
                border = BorderStroke(1.dp, PinkOutline)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PinkPrimaryDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SadariModestIllustration() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PinkPastelLight, Color.White)
                )
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_clay_sadari),
            contentDescription = "Ilustrasi clay 3D panduan SADARI yang sopan dan edukatif di depan cermin",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(PinkPastelLight)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = PinkPrimary,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MedicalServices,
                            contentDescription = "Panduan SADARI",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Panduan Visual SADARI (Sopan & Edukatif)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PinkPrimaryDark
                    )
                    Text(
                        text = "Lakukan rutin setiap bulan untuk mengenali kondisi normal",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SadariMiniCard(
                    step = "1-2",
                    label = "Amati di Cermin & Angkat Tangan",
                    modifier = Modifier.weight(1f)
                )
                SadariMiniCard(
                    step = "3-4",
                    label = "Raba Memutar & Cek Cairan",
                    modifier = Modifier.weight(1f)
                )
                SadariMiniCard(
                    step = "5",
                    label = "Ulangi Sambil Berbaring",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SadariMiniCard(
    step: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PinkPastel,
        border = BorderStroke(1.dp, PinkOutline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PinkPrimary
            ) {
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}
