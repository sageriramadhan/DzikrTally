package id.my.sageri.dzikrtally.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme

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

@Composable
fun DzikrTallyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DzikrColorScheme, content = content)
}
