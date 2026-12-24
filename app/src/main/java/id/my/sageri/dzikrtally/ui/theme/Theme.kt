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

// Nilai dari tabel Warna di docs/SPESIFIKASI.md.
private val DzikrColorScheme = ColorScheme(
    primary = Color(0xFF1FC98B),
    onPrimary = Color(0xFF00251A),
    secondary = Color(0xFF5FE0B0),
    onSecondary = Color(0xFF00251A),
    surfaceContainer = Color(0xFF0D3325),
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
fun DzikrTallyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DzikrColorScheme, content = content)
}
