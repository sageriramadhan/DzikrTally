package id.my.sageri.dzikrtally.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Accent

// Hijau zamrud dan warna utama lainnya dari tabel Warna di docs/SPESIFIKASI.md. Turunan warna lain
// mengikuti perbandingan yang sama: lebih muda untuk teks Arab, lebih gelap untuk permukaan.
private val schemes = mapOf(
    Accent.EMERALD to scheme(0xFF1FC98B, 0xFF5FE0B0, 0xFF0D3325, 0xFF00251A),
    Accent.BLUE to scheme(0xFF6CB4FF, 0xFF95C9FF, 0xFF1B2D40, 0xFF101B26),
    Accent.PURPLE to scheme(0xFFB79CFF, 0xFFCBB8FF, 0xFF2E2740, 0xFF1B1726),
    Accent.GOLD to scheme(0xFFF2C14E, 0xFFF6D280, 0xFF3C3014, 0xFF241D0C),
    Accent.WHITE to scheme(0xFFF1F7F4, 0xFFF1F7F4, 0xFF2E3331, 0xFF1A1F1D),
)

fun schemeOf(accent: Accent): ColorScheme = schemes.getValue(accent)

private fun scheme(primary: Long, light: Long, surface: Long, onPrimary: Long) = ColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    secondary = Color(light),
    onSecondary = Color(onPrimary),
    surfaceContainer = Color(surface),
    onSurface = Color(0xFFF1F7F4),
    onSurfaceVariant = Color(0xFFA9BDB4),
    background = Color.Black,
    onBackground = Color(0xFFF1F7F4),
)

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) =
    Font(resId, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))

private val Figtree = FontFamily(
    listOf(FontWeight.Light, FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold)
        .map { variableFont(R.font.figtree, it) },
)

/**
 * Dasar semua teks. Gaya bawaan Material memakai font sistem, dan tinggi barisnya tidak mengecil
 * di bawah tinggi asli huruf, sehingga angka besar mendorong teks di bawahnya.
 */
val BaseTextStyle = TextStyle(
    fontFamily = Figtree,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

val ArabicFont = FontFamily(variableFont(R.font.noto_naskh_arabic, FontWeight.Medium))

@Composable
fun DzikrTallyTheme(accent: Accent, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = schemeOf(accent), content = content)
}
