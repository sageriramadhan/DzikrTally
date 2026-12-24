package id.my.sageri.dzikrtally.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Dzikir
import id.my.sageri.dzikrtally.ui.theme.ArabicFont
import id.my.sageri.dzikrtally.ui.theme.BaseTextStyle
import kotlinx.coroutines.delay

private const val RESET_HOLD_MS = 700L
private const val MEANING_INTERVAL_MS = 5_000L
private val NameColor = Color(0xFFC5D5CD)

/**
 * Ukuran kanvas rancangan 432 px yang mengikuti lebar layar. Teks sengaja tidak mengikuti skala
 * huruf sistem karena tata letaknya tetap. Pilihan ukuran huruf menyusul di Pengaturan.
 */
private class Canvas432(private val unit: Dp, private val density: Density) {
    fun dp(px: Int): Dp = unit * px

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

/** Baris setinggi [height] walaupun tinggi asli hurufnya lebih besar. */
private fun Modifier.lineBox(height: Dp) =
    height(height).wrapContentHeight(Alignment.CenterVertically, unbounded = true)

@Composable
fun CounterScreen(
    name: String,
    dzikir: Dzikir?,
    count: Int,
    target: Int?,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onOpenList: () -> Unit,
) {
    val addLabel = stringResource(R.string.add_count)
    val countText = "%d".format(count)
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        if (target != null) ProgressRing(count, target)

        // Lapisan ketuk memenuhi layar. Tombol di atasnya didahulukan.
        Box(
            Modifier.fillMaxSize()
                .clickable(interactionSource = null, indication = null, onClickLabel = addLabel, onClick = onIncrement)
                .semantics {
                    contentDescription = name
                    stateDescription = countText
                },
        )

        when {
            dzikir == null || target == null -> FreeContent(c, count, countText)
            dzikir.isLong -> LongContent(c, dzikir, countText, target)
            else -> ShortContent(c, dzikir, countText, target)
        }
        NameButton(c, name, dzikir?.isLong == true, onOpenList)
        Row(
            Modifier.align(Alignment.TopCenter).offset(y = c.dp(312)),
            horizontalArrangement = Arrangement.spacedBy(c.dp(24)),
        ) {
            val shape = Modifier.size(c.dp(80)).clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
            val subtractLabel = stringResource(R.string.subtract_count)
            Box(
                shape.clickable(role = Role.Button, onClick = onDecrement)
                    .semantics { contentDescription = subtractLabel },
                contentAlignment = Alignment.Center,
            ) {
                Styled(stringResource(R.string.minus_one), c.text(32, 40, FontWeight.SemiBold))
            }
            Box(shape.holdToReset(onReset), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_reset), null, Modifier.size(c.dp(38)), MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun Modifier.holdToReset(onReset: () -> Unit): Modifier {
    val label = stringResource(R.string.hold_to_reset)
    val reset by rememberUpdatedState(onReset)
    return pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown().consume()
            try {
                withTimeout(RESET_HOLD_MS) { waitForUpOrCancellation()?.consume() }
            } catch (_: PointerEventTimeoutCancellationException) {
                reset()
                waitForUpOrCancellation()?.consume()
            }
        }
    }.semantics {
        role = Role.Button
        contentDescription = label
        onClick { reset(); true }
    }
}

@Composable
private fun ProgressRing(count: Int, target: Int) {
    val track = MaterialTheme.colorScheme.surfaceContainer
    val progress = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize()) {
        val unit = size.width / 432
        val stroke = Stroke(10 * unit, cap = StrokeCap.Round)
        val topLeft = Offset(12 * unit, 12 * unit)
        val arc = Size(408 * unit, 408 * unit)
        drawArc(track, 0f, 360f, false, topLeft, arc, style = stroke)
        if (count > 0) {
            val sweep = 360f * (count.toFloat() / target).coerceAtMost(1f)
            drawArc(progress, -90f, sweep, false, topLeft, arc, style = stroke)
        }
    }
}

@Composable
private fun NameButton(c: Canvas432, name: String, isLong: Boolean, onClick: () -> Unit) {
    // Area ketuk diperluas sampai tepi atas layar, posisi teks tetap seperti rancangan.
    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier.align(Alignment.TopCenter).width(c.dp(300)).height(c.dp(if (isLong) 68 else 66))
                .clickable(
                    interactionSource = null, indication = null, role = Role.Button,
                    onClickLabel = stringResource(R.string.choose_reading), onClick = onClick,
                )
                .padding(bottom = c.dp(4)),
            horizontalArrangement = Arrangement.spacedBy(c.dp(4), Alignment.CenterHorizontally),
            verticalAlignment = Alignment.Bottom,
        ) {
            Styled(name, c.text(if (isLong) 21 else 24, 28, FontWeight.Medium), color = NameColor)
            Icon(
                painterResource(R.drawable.ic_chevron_down), null,
                Modifier.padding(bottom = c.dp(3)).size(c.dp(20)), MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun FreeContent(c: Canvas432, count: Int, countText: String) {
    val size = when {
        count > 9_999 -> 100
        count > 999 -> 124
        else -> 168
    }
    Box(Modifier.fillMaxWidth().offset(y = c.dp(84)).height(c.dp(210)), contentAlignment = Alignment.Center) {
        CountText(countText, c.text(size, size, FontWeight.SemiBold))
    }
}

@Composable
private fun ShortContent(c: Canvas432, dzikir: Dzikir, countText: String, target: Int) {
    val text = textOf(dzikir.id)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().offset(y = c.dp(64)), horizontalAlignment = Alignment.CenterHorizontally) {
        ArabicText(dzikir.arabic, c.text(38, 52, FontWeight.Medium), colors.secondary, Modifier.lineBox(c.dp(52)))
        Styled(stringResource(text.latin), c.text(28, 32, FontWeight.SemiBold))
        Styled(stringResource(text.meaning), c.text(24, 30, FontWeight.Medium), color = colors.onSurfaceVariant)
        CountText(countText, c.text(96, 88, FontWeight.SemiBold), Modifier.padding(top = c.dp(10)).lineBox(c.dp(88)))
        Styled(stringResource(R.string.of_target, target), c.text(24, 28, FontWeight.Medium), color = colors.onSurfaceVariant)
    }
}

@Composable
private fun LongContent(c: Canvas432, dzikir: Dzikir, countText: String, target: Int) {
    val text = textOf(dzikir.id)
    val colors = MaterialTheme.colorScheme
    var alternating by remember(dzikir.id) { mutableStateOf(false) }
    var showMeaning by remember(dzikir.id) { mutableStateOf(false) }
    LaunchedEffect(dzikir.id, alternating) {
        showMeaning = alternating
        while (alternating) {
            delay(MEANING_INTERVAL_MS)
            showMeaning = !showMeaning
        }
    }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = c.dp(68)).size(c.dp(330), c.dp(142))
                .clickable(
                    interactionSource = null, indication = null, role = Role.Button,
                    onClickLabel = stringResource(R.string.toggle_meaning),
                ) { alternating = !alternating },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showMeaning) {
                Styled(stringResource(text.meaning), c.text(25, 32, FontWeight.Medium), modifier = Modifier.width(c.dp(310)))
            } else {
                ArabicText(dzikir.arabic, c.text(29, 43, FontWeight.Medium), colors.secondary, Modifier.width(c.dp(280)))
                Styled(stringResource(text.latin), c.text(23, 27, FontWeight.SemiBold))
            }
        }
        Column(Modifier.fillMaxWidth().offset(y = c.dp(214)), horizontalAlignment = Alignment.CenterHorizontally) {
            CountText(countText, c.text(76, 68, FontWeight.SemiBold), Modifier.lineBox(c.dp(68)))
            Styled(stringResource(R.string.of_target, target), c.text(24, 28, FontWeight.Medium), color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun CountText(text: String, style: TextStyle, modifier: Modifier = Modifier) =
    Styled(text, style.copy(fontFeatureSettings = "tnum"), modifier = modifier)

@Composable
private fun Styled(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) = Text(text, modifier, color, style = BaseTextStyle.merge(style))

@Composable
fun ArabicText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) = Text(
    text, modifier, color,
    style = BaseTextStyle.merge(style).copy(
        fontFamily = ArabicFont,
        textDirection = TextDirection.Rtl,
        textAlign = TextAlign.Center,
        lineBreak = LineBreak.Heading,
    ),
)
