package id.my.sageri.dzikrtally.ui

import android.view.accessibility.AccessibilityManager
import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.wear.compose.material3.MaterialTheme
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.Tour
import id.my.sageri.dzikrtally.domain.TourStep
import kotlinx.coroutines.delay

private const val PRACTICE = "tasbih"
private const val COUNT_SHOWN_MS = 700L
private const val LIST_SHOWN_MS = 900L
private const val VEIL = 0.96f

/** Bagian layar yang tetap terang, dalam ukuran kanvas 432. */
private class Spot(val x: Int, val y: Int, val width: Int, val height: Int)

private val CountSpot = Spot(164, 181, 104, 104)

/** Tanpa latin dan arti, angkanya lebih besar dan lebih tinggi. */
private val BigCountSpot = Spot(158, 160, 116, 116)
private val ButtonsSpot = Spot(114, 308, 204, 88)
private val HandleSpot = Spot(180, 388, 72, 32)

/**
 * Tur interaktif, pengganti layar teks Cara pakai. Penghitung, mode redup, dan panel daftarnya sama
 * dengan yang asli, tetapi hitungannya hanya latihan. Pembaca layar mendapat versi teks, karena
 * gerakannya berbeda saat fitur itu menyala.
 */
@Composable
fun TourScreen(catalog: DzikirCatalog, language: Language, onDone: () -> Unit) {
    val accessibility = LocalContext.current.getSystemService(AccessibilityManager::class.java)
    val dzikir = catalog.find(PRACTICE)
    if (dzikir == null || accessibility?.isTouchExplorationEnabled == true) return HowToScreen(onDone)

    var step by rememberSaveable { mutableStateOf(TourStep.COUNT) }
    var count by rememberSaveable { mutableIntStateOf(0) }
    val tour = Tour(step, count)
    fun update(next: Tour) {
        step = next.step
        count = next.count
    }
    if (step == TourStep.DONE) return TourDone(onDone)
    LaunchedEffect(tour.showingCount) {
        if (!tour.showingCount) return@LaunchedEffect
        delay(COUNT_SHOWN_MS)
        update(Tour(step, count).countShown())
    }

    val scope = rememberCoroutineScope()
    val sheet = remember {
        ListSheet(
            scope = scope,
            showList = {
                delay(LIST_SHOWN_MS)
                update(Tour(step, count).listShown())
            },
            leaveList = {},
            counterReady = {},
        )
    }
    val name = stringResource(nameOf(dzikir.id))
    val counter: @Composable (String) -> Unit = {
        CounterScreen(
            name = it, dzikir = dzikir, count = count, target = dzikir.defaultTarget, alternating = false,
            onToggleMeaning = {}, onIncrement = {}, onDecrement = {}, onReset = {}, onOpenList = {},
        )
    }
    // Ukuran huruf bawaan, supaya sorotan selalu tepat walaupun bacaan diperbesar atau disembunyikan.
    CompositionLocalProvider(LocalReadingScale provides Settings(language = language).readingScale()) {
        BoxWithConstraints(
            Modifier.fillMaxSize().listSheetGesture(sheet, canOpen = { step == TourStep.LIST && !sheet.active }, canClose = { false }),
        ) {
            val c = Canvas432(maxWidth / 432, LocalDensity.current)
            // Nama dikosongkan, karena tempatnya dipakai tombol Lewati.
            Box(Modifier.fillMaxSize().clearAndSetSemantics {}) { counter("") }
            if (step == TourStep.DIM) {
                val latin = if (LocalShowsReading.current) stringResource(textOf(dzikir.id).latin) else null
                DimScreen(name, latin, count, target = null, onTap = {}, onWake = { update(tour.wake()) })
            } else {
                // Menutupi tombol yang asli, jadi ketukan di mana saja adalah latihan.
                Box(
                    Modifier.fillMaxSize()
                        .clickable(interactionSource = null, indication = null) { update(Tour(step, count).tap()) },
                )
            }
            when (step) {
                TourStep.COUNT -> {
                    Spotlight(if (LocalShowsReading.current) CountSpot else BigCountSpot)
                    Tip(c, R.string.tour_count, top = 88)
                }
                TourStep.BUTTONS -> {
                    Spotlight(ButtonsSpot)
                    Tip(c, R.string.tour_buttons, top = 168)
                }
                TourStep.DIM -> {
                    Tip(c, R.string.tour_wake, top = 318)
                    SwipeHint(c, top = 384)
                }
                TourStep.LIST -> {
                    Spotlight(HandleSpot)
                    Tip(c, R.string.howto_2, top = 176)
                    SwipeHint(c, top = 318)
                }
                TourStep.DONE -> Unit
            }
            Steps(step)
            Box(
                Modifier.align(Alignment.TopCenter).offset(y = c.dp(8)).size(c.dp(150), c.dp(52))
                    .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onDone),
                contentAlignment = Alignment.Center,
            ) {
                Styled(stringResource(R.string.tour_skip), c.text(22, 28, FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ListSheetOverlay(sheet, { counter(name) }) {
                DzikirListScreen(
                    ids = catalog.order, activeId = dzikir.id, targetOf = { catalog.find(it)?.defaultTarget },
                    onPick = {}, onDetail = {}, onHistory = {}, onPrayer = {}, onSettings = {}, listState = sheet.list,
                )
            }
        }
    }
}

/** Menggelapkan layar kecuali [spot]. */
@Composable
private fun Spotlight(spot: Spot) {
    val edge = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val unit = size.width / 432
        val at = Offset(spot.x * unit, spot.y * unit)
        val area = Size(spot.width * unit, spot.height * unit)
        val corner = CornerRadius(area.minDimension / 2)
        drawRect(Color.Black, alpha = VEIL)
        // Panah kecil di samping nama dzikir ikut ditutup, karena tempatnya dipakai Lewati.
        drawRect(Color.Black, Offset(116 * unit, 20 * unit), Size(200 * unit, 46 * unit))
        drawRoundRect(Color.Black, at, area, corner, blendMode = BlendMode.Clear)
        drawRoundRect(edge, at, area, corner, style = Stroke(3 * unit))
    }
}

@Composable
private fun BoxScope.Tip(c: Canvas432, @StringRes text: Int, top: Int) = Styled(
    stringResource(text), c.text(27, 33, FontWeight.SemiBold),
    Modifier.align(Alignment.TopCenter).offset(y = c.dp(top)).width(c.dp(300)),
)

/** Panah yang bergerak ke atas. */
@Composable
private fun BoxScope.SwipeHint(c: Canvas432, top: Int) {
    val color = MaterialTheme.colorScheme.primary
    val move by rememberInfiniteTransition().animateFloat(0f, 1f, infiniteRepeatable(tween(1_400, easing = LinearEasing)))
    Canvas(Modifier.align(Alignment.TopCenter).offset(y = c.dp(top)).size(c.dp(28), c.dp(32))) {
        val unit = size.width / 28
        val y = (6 - 12 * move) * unit
        val arrow = Path().apply {
            moveTo(3 * unit, 13 * unit + y)
            lineTo(14 * unit, 2 * unit + y)
            lineTo(25 * unit, 13 * unit + y)
            moveTo(14 * unit, 2 * unit + y)
            lineTo(14 * unit, 30 * unit + y)
        }
        drawPath(arrow, color, alpha = 1f - move * move, style = Stroke(4 * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Empat titik penanda langkah. */
@Composable
private fun Steps(step: TourStep) {
    val colors = MaterialTheme.colorScheme
    Canvas(Modifier.fillMaxSize()) {
        val unit = size.width / 432
        repeat(TourStep.DONE.ordinal) {
            val active = it == step.ordinal
            val x = 186 + 20 * if (layoutDirection == LayoutDirection.Rtl) 3 - it else it
            drawCircle(if (active) colors.primary else colors.outline, (if (active) 5 else 4) * unit, Offset(x * unit, 70 * unit))
        }
    }
}

@Composable
private fun TourDone(onDone: () -> Unit) = BeadPage(33) { c ->
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(c.dp(16), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Styled(stringResource(R.string.tour_ready), c.text(32, 40, FontWeight.SemiBold), color = MaterialTheme.colorScheme.secondary)
        Styled(stringResource(R.string.howto_pinch), c.text(25, 31, FontWeight.Medium), Modifier.width(c.dp(300)))
        val text = stringResource(R.string.welcome_go)
        Pill(c, text, 220, 80, if (text.length > 9) 26 else 29, true, onDone)
    }
}
