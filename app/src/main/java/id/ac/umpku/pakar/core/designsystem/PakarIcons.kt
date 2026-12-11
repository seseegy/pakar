package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import id.ac.umpku.pakar.R

/**
 * Ikon PAKAR (Fase U1 plan-ui-ux.md): Lucide (ISC, lucide-icons/lucide),
 * hanya ikon yang dipakai, dikonversi dari SVG resmi ke vector drawable
 * lokal di res/drawable/ic_lucide_*. Tidak ada Material Icons dan tidak
 * ada dependensi ikon besar. Layar mengambil ikon dari sini saja.
 */
object PakarIcons {
    @DrawableRes val Home = R.drawable.ic_lucide_house
    @DrawableRes val Materials = R.drawable.ic_lucide_book_open
    @DrawableRes val Progress = R.drawable.ic_lucide_trending_up
    @DrawableRes val Profile = R.drawable.ic_lucide_user
    @DrawableRes val Back = R.drawable.ic_lucide_arrow_left
    @DrawableRes val Forward = R.drawable.ic_lucide_arrow_right
    @DrawableRes val ChevronRight = R.drawable.ic_lucide_chevron_right
    @DrawableRes val ChevronDown = R.drawable.ic_lucide_chevron_down
    @DrawableRes val Eye = R.drawable.ic_lucide_eye
    @DrawableRes val EyeOff = R.drawable.ic_lucide_eye_off
    @DrawableRes val Mail = R.drawable.ic_lucide_mail
    @DrawableRes val Lock = R.drawable.ic_lucide_lock
    @DrawableRes val Check = R.drawable.ic_lucide_check
    @DrawableRes val Close = R.drawable.ic_lucide_x
    @DrawableRes val Download = R.drawable.ic_lucide_download
    @DrawableRes val Share = R.drawable.ic_lucide_share_2
    @DrawableRes val Search = R.drawable.ic_lucide_search
    @DrawableRes val Logout = R.drawable.ic_lucide_log_out
    @DrawableRes val Info = R.drawable.ic_lucide_info
    @DrawableRes val Document = R.drawable.ic_lucide_file_text
    @DrawableRes val Heart = R.drawable.ic_lucide_heart
    @DrawableRes val ShieldCheck = R.drawable.ic_lucide_shield_check
    @DrawableRes val WifiOff = R.drawable.ic_lucide_wifi_off
    @DrawableRes val Refresh = R.drawable.ic_lucide_refresh_cw
    @DrawableRes val CircleCheck = R.drawable.ic_lucide_circle_check
    @DrawableRes val CircleX = R.drawable.ic_lucide_circle_x
    @DrawableRes val Clock = R.drawable.ic_lucide_clock
    @DrawableRes val Retry = R.drawable.ic_lucide_rotate_ccw
    @DrawableRes val ListChecks = R.drawable.ic_lucide_list_checks
    @DrawableRes val Ribbon = R.drawable.ic_lucide_ribbon
    @DrawableRes val Quiz = R.drawable.ic_lucide_clipboard_list
    @DrawableRes val Help = R.drawable.ic_lucide_life_buoy
}

/** Satu-satunya cara layar menampilkan ikon: ukuran dan warna dari token. */
@Composable
fun PakarIcon(
    @DrawableRes icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    size: Dp = PakarTokens.IconSize,
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size),
    )
}
