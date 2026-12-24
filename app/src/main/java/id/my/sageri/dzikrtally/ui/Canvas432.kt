package id.my.sageri.dzikrtally.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import id.my.sageri.dzikrtally.ui.theme.ArabicFont
import id.my.sageri.dzikrtally.ui.theme.BaseTextStyle

/**
 * Ukuran kanvas rancangan 432 px yang mengikuti lebar layar. Teks sengaja tidak mengikuti skala
 * huruf sistem karena tata letaknya tetap. Pilihan ukuran huruf menyusul di Pengaturan.
 */
internal class Canvas432(private val unit: Dp, private val density: Density) {
    fun dp(px: Int): Dp = unit * px

    fun px(px: Int): Int = with(density) { dp(px).roundToPx() }

    fun text(size: Int, lineHeight: Int, weight: FontWeight) = with(density) {
        TextStyle(
            fontSize = dp(size).toSp(),
            lineHeight = dp(lineHeight).toSp(),
            fontWeight = weight,
            textAlign = TextAlign.Center,
            lineBreak = LineBreak.Heading,
        )
    }
}

/** Untuk tombol dengan lebar tetap, supaya ikut melebar bersama ukuran huruf jam. */
@Composable
internal fun widthScale(): Float = LocalDensity.current.fontScale.coerceAtLeast(1f)

/** Baris setinggi [height] walaupun tinggi asli hurufnya lebih besar. */
internal fun Modifier.lineBox(height: Dp) =
    height(height).wrapContentHeight(Alignment.CenterVertically, unbounded = true)

@Composable
internal fun ProgressRing(
    fraction: Float,
    track: Color = MaterialTheme.colorScheme.surfaceContainer,
    progress: Color = MaterialTheme.colorScheme.primary,
) {
    Canvas(Modifier.fillMaxSize()) {
        val unit = size.width / 432
        val stroke = Stroke(10 * unit, cap = StrokeCap.Round)
        val topLeft = Offset(12 * unit, 12 * unit)
        val arc = Size(408 * unit, 408 * unit)
        drawArc(track, 0f, 360f, false, topLeft, arc, style = stroke)
        if (fraction > 0f) {
            val sweep = 360f * fraction.coerceAtMost(1f)
            drawArc(progress, -90f, sweep, false, topLeft, arc, style = stroke)
        }
    }
}

@Composable
internal fun CountText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) = Styled(text, style.copy(fontFeatureSettings = "tnum"), modifier, color)

@Composable
internal fun Styled(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) = Text(text, modifier, color, style = BaseTextStyle.merge(style))

@Composable
internal fun ArabicText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) = Text(
    text, modifier, color, style = arabicStyle(style),
)

internal fun arabicStyle(style: TextStyle) = BaseTextStyle.merge(style).copy(
    fontFamily = ArabicFont,
    textDirection = TextDirection.Rtl,
    textAlign = TextAlign.Center,
    lineBreak = LineBreak.Heading,
)
