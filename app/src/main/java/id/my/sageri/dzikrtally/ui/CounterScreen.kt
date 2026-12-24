package id.my.sageri.dzikrtally.ui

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
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Dzikir
import id.my.sageri.dzikrtally.ui.theme.BaseTextStyle
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private const val RESET_HOLD_MS = 700L
private const val MEANING_INTERVAL_MS = 5_000L
private val NameColor = Color(0xFFC5D5CD)

@Composable
fun CounterScreen(
    name: String,
    dzikir: Dzikir?,
    count: Int,
    target: Int?,
    alternating: Boolean,
    onToggleMeaning: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onOpenList: () -> Unit,
) {
    val addLabel = stringResource(R.string.add_count)
    val countText = count.toString()
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        if (target != null) ProgressRing(count.toFloat() / target)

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
            dzikir.isLong -> LongContent(c, dzikir, countText, target, alternating, onToggleMeaning)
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
                Styled(
                    stringResource(R.string.minus_one),
                    c.text(32, 40, FontWeight.SemiBold).copy(textDirection = TextDirection.Ltr),
                )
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
    val scale = LocalReadingScale.current
    val reading = LocalShowsReading.current
    // Tanpa latin dan arti, teks Arab dan angka mendapat tempatnya.
    val arabicSize = if (reading) 38 else 50
    val arabicLine = scaled(if (reading) 52 else 68, scale.arabic)
    val latinLine = if (reading) scaled(32, scale.latin) else 0
    val meaningLine = if (reading) scaled(30, scale.meaning) else 0
    // Tinggi bacaan dan angka selalu sama supaya tidak menyentuh tombol. Bacaan besar mengecilkan angka.
    val spare = 212 - arabicLine - latinLine - meaningLine
    val countLine = (spare - 10).coerceAtMost(if (reading) 88 else 112)
    Column(Modifier.fillMaxWidth().offset(y = c.dp(64)), horizontalAlignment = Alignment.CenterHorizontally) {
        ArabicText(
            dzikir.arabic, c.text(scaled(arabicSize, scale.arabic), arabicLine, FontWeight.Medium), colors.secondary,
            Modifier.lineBox(c.dp(arabicLine)),
        )
        if (reading) {
            Styled(stringResource(text.latin), c.text(scaled(28, scale.latin), latinLine, FontWeight.SemiBold))
            Styled(
                stringResource(text.meaning), c.text(scaled(24, scale.meaning), meaningLine, FontWeight.Medium),
                color = colors.onSurfaceVariant,
            )
        }
        CountText(
            countText, c.text(countLine * 96 / 88, countLine, FontWeight.SemiBold),
            Modifier.padding(top = c.dp(spare - countLine)).lineBox(c.dp(countLine)),
        )
        Styled(stringResource(R.string.of_target, target), c.text(24, 28, FontWeight.Medium), color = colors.onSurfaceVariant)
    }
}

/** Ukuran Besar dikecilkan bertahap jika bacaan panjang tidak muat, paling kecil sampai Sedang. */
private val growthSteps = listOf(1f, 0.75f, 0.5f, 0.25f, 0f)

private class LongStyles(val arabic: TextStyle, val latin: TextStyle, val meaning: TextStyle)

private fun longStyles(c: Canvas432, scale: ReadingScale, reading: Boolean) = LongStyles(
    arabic = c.text(
        scaled(if (reading) 29 else 38, scale.arabic), scaled(if (reading) 43 else 56, scale.arabic), FontWeight.Medium,
    ),
    latin = c.text(scaled(23, scale.latin), scaled(27, scale.latin), FontWeight.SemiBold),
    meaning = c.text(scaled(25, scale.meaning), scaled(32, scale.meaning), FontWeight.Medium),
)

@Composable
private fun Modifier.toggleMeaning(onClick: () -> Unit) = clickable(
    interactionSource = null, indication = null, role = Role.Button,
    onClickLabel = stringResource(R.string.toggle_meaning), onClick = onClick,
)

private fun scaled(size: Int, scale: Float) = (size * scale).roundToInt()

@Composable
private fun LongContent(
    c: Canvas432,
    dzikir: Dzikir,
    countText: String,
    target: Int,
    alternating: Boolean,
    onToggleMeaning: () -> Unit,
) {
    val text = textOf(dzikir.id)
    val colors = MaterialTheme.colorScheme
    val meaning = stringResource(text.meaning)
    val latin = stringResource(text.latin)
    val wanted = LocalReadingScale.current
    val reading = LocalShowsReading.current
    val arabicWidth = if (reading) 280 else 310
    // Ukuran Besar mendapat tempat tambahan dari angka.
    val extra = if (reading && maxOf(wanted.arabic, wanted.latin, wanted.meaning) > 1f) 24 else 0
    val area = 142 + extra
    val measurer = rememberTextMeasurer()
    val styles = remember(dzikir.id, latin, meaning, wanted, reading, c.dp(1)) {
        fun height(content: String, style: TextStyle, width: Int) =
            measurer.measure(content, style, constraints = Constraints(maxWidth = c.px(width))).size.height
        growthSteps.map { longStyles(c, wanted.limitGrowth(it), reading) }.let { sizes ->
            sizes.firstOrNull {
                val arabic = height(dzikir.arabic, arabicStyle(it.arabic), arabicWidth)
                if (!reading) arabic <= c.px(area)
                else arabic + height(latin, BaseTextStyle.merge(it.latin), 330) <= c.px(area) &&
                    height(meaning, BaseTextStyle.merge(it.meaning), 310) <= c.px(area)
            } ?: sizes.last()
        }
    }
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
            Modifier.align(Alignment.TopCenter).offset(y = c.dp(68)).size(c.dp(330), c.dp(area))
                .then(if (reading) Modifier.toggleMeaning(onToggleMeaning) else Modifier),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showMeaning) {
                Styled(meaning, styles.meaning, modifier = Modifier.width(c.dp(310)))
            } else {
                ArabicText(dzikir.arabic, styles.arabic, colors.secondary, Modifier.width(c.dp(arabicWidth)))
                if (reading) Styled(latin, styles.latin)
            }
        }
        Column(Modifier.fillMaxWidth().offset(y = c.dp(214 + extra)), horizontalAlignment = Alignment.CenterHorizontally) {
            CountText(countText, c.text(76 - extra, 68 - extra, FontWeight.SemiBold), Modifier.lineBox(c.dp(68 - extra)))
            Styled(stringResource(R.string.of_target, target), c.text(24, 28, FontWeight.Medium), color = colors.onSurfaceVariant)
        }
    }
}
