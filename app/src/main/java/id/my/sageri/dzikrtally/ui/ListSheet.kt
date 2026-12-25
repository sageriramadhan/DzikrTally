package id.my.sageri.dzikrtally.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.LocalScreenIsActive
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import id.my.sageri.dzikrtally.domain.SheetRule
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Lebih jauh dari geseran kecil saat mengetuk cepat, supaya ketukan itu tetap dihitung. */
private val DragStart = 24.dp

/** Geseran membuka harus mulai dari bagian bawah layar. */
private const val OPEN_FROM = 0.4f
private const val SCRIM = 0.6f
private const val FIRST_FRAMES = 3

/**
 * Panel daftar yang mengikuti jari. Panel hanya tampil selama digeser: begitu terbuka penuh,
 * halaman daftar yang sebenarnya menggantikannya lewat [showList].
 */
@Stable
internal class ListSheet(
    private val scope: CoroutineScope,
    private val showList: suspend (TransformingLazyColumnState) -> Unit,
    private val leaveList: () -> Unit,
    private val counterReady: suspend () -> Unit,
) {
    var active by mutableStateOf(false)
        private set
    var fraction by mutableFloatStateOf(0f)
        private set

    /** Posisi gulir panel, selalu mulai dari atas. */
    var list by mutableStateOf(TransformingLazyColumnState())
        private set
    private var wasOpen = false
    private var settling: Job? = null

    /** Di antara terbuka dan tertutup. Di kedua ujungnya, panel sudah bisa disentuh seperti halaman biasa. */
    val moving get() = active && fraction > 0f && fraction < 1f

    /** Membuka tanpa geseran, dari nama dzikir. */
    fun open() {
        if (moving) return
        begin(open = false)
        settle(opens = true, velocity = 0f)
    }

    fun begin(open: Boolean) {
        settling?.cancel()
        list = TransformingLazyColumnState()
        wasOpen = open
        fraction = if (open) 1f else 0f
        active = true
        if (open) leaveList()
    }

    /** [moved] dalam tinggi layar, positif ke arah membuka. */
    fun drag(moved: Float) {
        fraction = ((if (wasOpen) 1f else 0f) + moved).coerceIn(0f, 1f)
    }

    fun release(velocity: Float) {
        settle(SheetRule.opens(wasOpen, fraction, velocity), velocity)
    }

    private fun settle(opens: Boolean, velocity: Float) {
        settling = scope.launch {
            // Panel yang baru muncul butuh waktu untuk digambar pertama kali. Tanpa jeda ini, awal gerakannya terlewat.
            if (fraction == 0f) repeat(FIRST_FRAMES) { withFrameMillis { } }
            animate(
                fraction, if (opens) 1f else 0f, velocity,
                spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow, visibilityThreshold = 0.002f),
            ) { value, _ -> fraction = value.coerceIn(0f, 1f) }
            if (opens) showList(list) else counterReady()
            active = false
        }
    }

    /** Layar sesi mengambil alih, misalnya "Masih ingin berdzikir?". */
    fun cancel() {
        settling?.cancel()
        active = false
    }
}

/** Dipasang di atas semua halaman, jadi tetap menerima jari saat halaman berganti di bawahnya. */
internal fun Modifier.listSheetGesture(sheet: ListSheet, canOpen: () -> Boolean, canClose: () -> Boolean) = pointerInput(sheet) {
    val start = DragStart.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (sheet.moving) {
            // Panel sedang bergerak sendiri. Sentuhan tidak boleh mengenai tombol yang sedang lewat.
            down.consume()
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
            return@awaitEachGesture
        }
        val closing = canClose()
        val opening = !closing && canOpen() && down.position.y >= size.height * OPEN_FROM
        if (!closing && !opening) return@awaitEachGesture
        val upward = if (closing) -1f else 1f
        val tracker = VelocityTracker().apply { addPointerInputChange(down) }
        var dragging = false
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
            if (change == null) {
                if (dragging) sheet.release(0f)
                break
            }
            tracker.addPointerInputChange(change)
            val moved = down.position - change.position
            val along = moved.y * upward
            if (!dragging) {
                // Geser ke samping milik navigasi kembali.
                if (abs(moved.x) >= start && abs(moved.x) >= along) break
                if (along >= start) {
                    dragging = true
                    sheet.begin(open = closing)
                }
            }
            if (dragging) {
                change.consume()
                sheet.drag((along - start).coerceAtLeast(0f) * upward / size.height)
            }
            if (!change.pressed) {
                if (dragging) sheet.release(-tracker.calculateVelocity().y / size.height)
                break
            }
        }
    }
}

/**
 * Halaman bulat yang naik dari bawah, sementara penghitung di belakangnya menggelap.
 * [counter] adalah salinan yang diam. Salinan itu menutupi animasi pindah halaman yang sebenarnya.
 */
@Composable
internal fun ListSheetOverlay(sheet: ListSheet, counter: @Composable () -> Unit, content: @Composable () -> Unit) {
    if (!sheet.active) return
    val edge = MaterialTheme.colorScheme.outline
    Box(Modifier.fillMaxSize().clearAndSetSemantics {}) {
        CompositionLocalProvider(LocalScreenIsActive provides false, content = counter)
        Box(Modifier.fillMaxSize().drawBehind { drawRect(Color.Black, alpha = sheet.fraction * SCRIM) })
        Box(
            Modifier.fillMaxSize()
                .graphicsLayer {
                    translationY = (1f - sheet.fraction) * size.height
                    shape = CircleShape
                    clip = true
                }
                .background(MaterialTheme.colorScheme.background)
                .drawWithContent {
                    drawContent()
                    val width = 1.5.dp.toPx()
                    drawCircle(edge, (size.minDimension - width) / 2, alpha = 1f - sheet.fraction, style = Stroke(width))
                },
        ) {
            // Bezel dan fokus tetap milik halaman yang sebenarnya.
            CompositionLocalProvider(LocalScreenIsActive provides false, content = content)
        }
    }
}
