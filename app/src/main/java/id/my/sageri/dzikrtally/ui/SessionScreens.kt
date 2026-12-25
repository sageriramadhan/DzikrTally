package id.my.sageri.dzikrtally.ui

import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.BurnIn
import id.my.sageri.dzikrtally.domain.DimLevel
import kotlinx.coroutines.delay

private const val WAKE_HOLD_MS = 600L
private val WakeSwipeDistance = 32.dp
private const val ASK_SECONDS = 30f
private const val PREVIEW_MS = 2_000L
private val DimColor = Color(0xFF7C7C7C)
private val NeutralSurface = Color(0xFF262B29)

private enum class DimGesture { TAP, WAKE }

/**
 * Tekan lama atau geser ke atas menerangkan layar. Selain itu dihitung sebagai ketukan, termasuk
 * jika jari sedikit bergeser. Null jika sentuhan dibatalkan sistem.
 */
private suspend fun AwaitPointerEventScope.awaitDimGesture(swipeDistance: Float): DimGesture? {
    val down = awaitFirstDown()
    down.consume()
    return try {
        withTimeout(WAKE_HOLD_MS) {
            var result: DimGesture? = null
            while (result == null) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                if (change == null || change.isConsumed) break
                result = when {
                    down.position.y - change.position.y >= swipeDistance -> DimGesture.WAKE
                    change.changedToUp() -> DimGesture.TAP
                    else -> null
                }
                change.consume()
            }
            result
        }
    } catch (_: PointerEventTimeoutCancellationException) {
        DimGesture.WAKE
    }
}

@Composable
fun DimScreen(name: String, latin: String?, count: Int, target: Int?, onTap: () -> Unit, onWake: () -> Unit) {
    var shift by remember { mutableStateOf(BurnIn.shiftAt(SystemClock.elapsedRealtime())) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(BurnIn.untilNext(SystemClock.elapsedRealtime()))
            shift = BurnIn.shiftAt(SystemClock.elapsedRealtime())
        }
    }
    val tap by rememberUpdatedState(onTap)
    val wake by rememberUpdatedState(onWake)
    val label = stringResource(R.string.add_or_hold_to_wake)
    val countText = count.toString()
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(Unit) {
                awaitEachGesture {
                    when (awaitDimGesture(WakeSwipeDistance.toPx())) {
                        DimGesture.TAP -> tap()
                        DimGesture.WAKE -> wake()
                        null -> Unit
                    }
                }
            }
            .semantics {
                contentDescription = label
                stateDescription = countText
                onClick { tap(); true }
            },
        contentAlignment = Alignment.Center,
    ) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        val (x, y) = shift
        DimContent(c, name, latin, countText, target, Modifier.offset(c.dp(x), c.dp(y)))
    }
}

@Composable
private fun DimContent(c: Canvas432, name: String, latin: String?, countText: String, target: Int?, modifier: Modifier = Modifier) =
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Styled(name, c.text(24, 32, FontWeight.Medium), color = DimColor)
        latin?.let { Styled(it, c.text(28, 34, FontWeight.Medium), Modifier.width(c.dp(340)), DimColor) }
        CountText(
            countText, c.text(120, 116, FontWeight.Light),
            Modifier.padding(top = c.dp(12)).lineBox(c.dp(116)), DimColor,
        )
        target?.let { Styled(stringResource(R.string.of_target, it), c.text(24, 32, FontWeight.Medium), color = DimColor) }
    }

/** Contoh mode redup di Pengaturan, dengan kecerahan sebenarnya. Ketukan menutupnya lebih cepat. */
@Composable
internal fun DimPreview(level: DimLevel, onClose: () -> Unit) {
    val window = LocalActivity.current?.window
    val close by rememberUpdatedState(onClose)
    DisposableEffect(window, level) {
        fun brightness(value: Float) {
            window?.attributes = window.attributes.apply { screenBrightness = value }
        }
        brightness(level.brightness)
        onDispose { brightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) }
    }
    LaunchedEffect(level) {
        delay(PREVIEW_MS)
        close()
    }
    BackHandler { close() }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(interactionSource = null, indication = null) { close() },
        contentAlignment = Alignment.Center,
    ) {
        val latin = if (LocalShowsReading.current) stringResource(textOf("tasbih").latin) else null
        DimContent(Canvas432(maxWidth / 432, LocalDensity.current), stringResource(nameOf("tasbih")), latin, "33", 100)
    }
}

/** Tidak menangkap sentuhan, jadi ketukan pertama tetap dihitung oleh penghitung di bawahnya. */
@Composable
fun ChangeCueScreen(name: String) =
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Styled(name, c.text(48, 56, FontWeight.SemiBold), Modifier.width(c.dp(360)), MaterialTheme.colorScheme.secondary)
    }

@Composable
fun TargetReachedScreen(
    name: String,
    nextName: String,
    count: Int,
    target: Int,
    onNext: () -> Unit,
    onRepeat: () -> Unit,
    onKeepCounting: () -> Unit,
) {
    BackHandler(onBack = onKeepCounting)
    SessionPage { c ->
        ProgressRing(1f)
        Column(
            Modifier.fillMaxWidth().offset(y = c.dp(62)),
            verticalArrangement = Arrangement.spacedBy(c.dp(4)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(stringResource(R.string.target_reached), c.text(34, 40, FontWeight.SemiBold), Modifier.lineBox(c.dp(40)))
            Styled(progressText(name, count, target), c.text(26, 32, FontWeight.Medium), Modifier.lineBox(c.dp(32)), color = MaterialTheme.colorScheme.secondary)
        }
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = c.dp(162)),
            verticalArrangement = Arrangement.spacedBy(c.dp(12)),
        ) {
            val next = stringResource(R.string.continue_with, nextName)
            Pill(c, next, 320, 88, if (next.length > 18) 25 else 30, true, onNext)
            Row(horizontalArrangement = Arrangement.spacedBy(c.dp(12))) {
                Pill(c, stringResource(R.string.repeat), 154, 88, 27, false, onRepeat)
                val keep = stringResource(R.string.keep_counting)
                Pill(c, keep, 154, 88, if (keep.length > 9) 24 else 27, false, onKeepCounting)
            }
        }
    }
}

@Composable
fun AskScreen(name: String, count: Int, target: Int?, secondsLeft: Int, onYes: () -> Unit, onNo: () -> Unit) {
    BackHandler(onBack = onYes)
    val colors = MaterialTheme.colorScheme
    SessionPage { c ->
        ProgressRing(secondsLeft / ASK_SECONDS, track = NeutralSurface, progress = colors.onSurface)
        Column(
            Modifier.fillMaxWidth().offset(y = c.dp(62)),
            verticalArrangement = Arrangement.spacedBy(c.dp(8)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(stringResource(R.string.still_counting), c.text(36, 42, FontWeight.SemiBold), Modifier.width(c.dp(280)))
            Styled(progressText(name, count, target), c.text(26, 32, FontWeight.Medium), color = colors.secondary)
        }
        Row(
            Modifier.align(Alignment.TopCenter).offset(y = c.dp(208)),
            horizontalArrangement = Arrangement.spacedBy(c.dp(12)),
        ) {
            Pill(c, stringResource(R.string.no), 154, 96, 32, false, onNo, NeutralSurface)
            Pill(c, stringResource(R.string.yes), 154, 96, 32, true, onYes)
        }
        Styled(
            stringResource(R.string.closing_in, secondsLeft),
            c.text(24, 28, FontWeight.Normal).copy(fontFeatureSettings = "tnum"),
            Modifier.fillMaxWidth().offset(y = c.dp(322)), colors.onSurfaceVariant,
        )
    }
}

@Composable
fun ResumeScreen(name: String, count: Int, target: Int?, onResume: () -> Unit, onStartOver: () -> Unit) {
    SessionPage { c ->
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(c.dp(16), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(stringResource(R.string.session_saved), c.text(30, 36, FontWeight.SemiBold))
            Styled(
                progressText(name, count, target), c.text(26, 32, FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Pill(c, stringResource(R.string.resume_session), 300, 88, 30, true, onResume)
            Pill(c, stringResource(R.string.start_over), 260, 88, 30, false, onStartOver)
        }
    }
}

@Composable
private fun progressText(name: String, count: Int, target: Int?): String =
    if (target == null) stringResource(R.string.progress_free, name, count)
    else stringResource(R.string.progress_with_target, name, count, target)

/** Halaman penuh yang menahan semua sentuhan supaya tidak tembus ke penghitung di bawahnya. */
@Composable
private fun SessionPage(content: @Composable BoxScope.(Canvas432) -> Unit) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black)
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } },
    ) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Box(Modifier.fillMaxSize()) { content(c) }
    }
}

@Composable
internal fun Pill(
    c: Canvas432,
    text: String,
    width: Int,
    height: Int,
    textSize: Int,
    primary: Boolean,
    onClick: () -> Unit,
    surface: Color = MaterialTheme.colorScheme.surfaceContainer,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.size(c.dp(width), c.dp(height)).clip(CircleShape)
            .background(if (primary) colors.primary else surface)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Styled(text, c.text(textSize, textSize + 4, FontWeight.SemiBold), color = if (primary) colors.onPrimary else colors.onSurface)
    }
}
