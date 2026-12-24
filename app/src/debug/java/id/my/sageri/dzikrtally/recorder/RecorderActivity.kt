package id.my.sageri.dzikrtally.recorder

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Accent
import id.my.sageri.dzikrtally.ui.Canvas432
import id.my.sageri.dzikrtally.ui.Pill
import id.my.sageri.dzikrtally.ui.ScrollList
import id.my.sageri.dzikrtally.ui.Styled
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme
import kotlin.random.Random
import kotlinx.coroutines.delay

private enum class Step { LIST, READY, RECORDING, SAVED, FAILED }

/** Mengumpulkan contoh gerakan untuk pendeteksi pinch. */
class RecorderActivity : ComponentActivity() {
    private lateinit var recorder: SensorRecorder
    private var step by mutableStateOf(Step.LIST)
    private var recording by mutableStateOf(Recording.SINGLE_1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recorder = SensorRecorder(this)
        setContent {
            DzikrTallyTheme(Accent.EMERALD) {
                BackHandler(step != Step.LIST) { leave() }
                when (step) {
                    Step.LIST -> RecordingList(remember { recorder.recorded() }) {
                        recording = it
                        step = Step.READY
                    }
                    Step.READY -> ReadyScreen(recording) { begin() }
                    Step.RECORDING -> RecordingScreen(recording, recorder::mark) { end() }
                    Step.SAVED -> ResultScreen(R.string.rec_saved) { step = Step.LIST }
                    Step.FAILED -> ResultScreen(R.string.rec_failed) { step = Step.LIST }
                }
            }
        }
    }

    private fun begin() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        step = if (recorder.start(recording)) Step.RECORDING else Step.FAILED
    }

    private fun end() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        step = if (recorder.finish()) Step.SAVED else Step.FAILED
    }

    private fun leave(next: Step = Step.LIST) {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        recorder.cancel()
        step = next
    }

    /** Sensor tidak boleh tetap menyala saat layar ini ditinggalkan. */
    override fun onStop() {
        if (step == Step.RECORDING) leave(Step.FAILED)
        super.onStop()
    }

    // Untuk mengetahui apakah gestur bawaan jam ikut bereaksi saat pinch.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        recorder.mark("fokus_$hasFocus")
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        recorder.mark("tombol_$keyCode")
        return super.onKeyDown(keyCode, event)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) recorder.mark("sentuh")
        if (event.actionMasked == MotionEvent.ACTION_UP) recorder.mark("lepas")
        return super.dispatchTouchEvent(event)
    }
}

@Composable
private fun RecordingList(recorded: Set<Recording>, onPick: (Recording) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spec = rememberTransformationSpec()
    ScrollList(
        header = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Styled(stringResource(R.string.rec_title), TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold))
                Styled(
                    stringResource(R.string.rec_progress, recorded.size, Recording.entries.size),
                    TextStyle(fontSize = 11.3.sp, lineHeight = 14.sp), color = colors.onSurfaceVariant,
                )
            }
        },
    ) {
        items(Recording.entries) { item ->
            val done = item in recorded
            Button(
                onClick = { onPick(item) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 43.dp).transformedHeight(this, spec),
                transformation = SurfaceTransformation(spec),
                colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceContainer, contentColor = colors.onSurface),
            ) {
                Column {
                    Styled(stringResource(item.title), TextStyle(fontSize = 12.2.sp, lineHeight = 14.6.sp, fontWeight = FontWeight.SemiBold))
                    Styled(
                        stringResource(if (done) R.string.rec_done else R.string.rec_todo), TextStyle(fontSize = 11.3.sp, lineHeight = 13.6.sp),
                        color = if (done) colors.secondary else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Page(content: @Composable (Canvas432) -> Unit) =
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(c.dp(18), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { content(c) }
    }

@Composable
private fun ReadyScreen(recording: Recording, onStart: () -> Unit) = Page { c ->
    Styled(stringResource(recording.title), c.text(30, 36, FontWeight.SemiBold), color = MaterialTheme.colorScheme.secondary)
    Styled(stringResource(recording.hint), c.text(26, 33, FontWeight.Medium), Modifier.width(c.dp(330)))
    Pill(c, stringResource(R.string.rec_start), 220, 84, 29, true, onStart)
}

@Composable
private fun ResultScreen(message: Int, onDone: () -> Unit) = Page { c ->
    Styled(stringResource(message), c.text(32, 40, FontWeight.SemiBold), Modifier.width(c.dp(320)))
    Pill(c, stringResource(R.string.rec_finish), 220, 84, 29, true, onDone)
}

@Composable
private fun RecordingScreen(recording: Recording, mark: (String) -> Unit, onDone: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var started by remember { mutableStateOf(false) }
    var lit by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf((NORMAL_MS / 1_000).toInt()) }
    LaunchedEffect(Unit) {
        delay(3_000)
        started = true
        mark("mulai")
        when {
            recording.cued -> {
                recording.cueGaps(Random.Default).forEach { gap ->
                    delay(gap - CUE_MS)
                    mark("tanda")
                    count++
                    lit = true
                    delay(CUE_MS)
                    lit = false
                }
                delay(2_000)
            }
            recording.gesture == Gesture.NONE -> while (secondsLeft > 0) {
                delay(1_000)
                secondsLeft--
            }
            // Tempo bebas berakhir lewat tombol Selesai.
            else -> return@LaunchedEffect
        }
        mark("selesai")
        onDone()
    }
    Page { c ->
        when {
            !started -> Styled(stringResource(R.string.rec_ready), c.text(40, 48, FontWeight.SemiBold))
            recording.cued -> {
                Box(
                    Modifier.size(c.dp(250)).background(if (lit) colors.primary else colors.surfaceContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    val cue = if (recording.gesture == Gesture.DOUBLE) R.string.rec_cue_double else R.string.rec_cue_single
                    Styled(
                        stringResource(if (lit) cue else R.string.rec_wait), c.text(44, 52, FontWeight.SemiBold),
                        color = if (lit) colors.onPrimary else colors.onSurfaceVariant,
                    )
                }
                Styled(stringResource(R.string.rec_count, count, PINCHES), c.text(30, 36, FontWeight.Medium))
            }
            recording.gesture == Gesture.NONE -> {
                Styled(stringResource(recording.hint), c.text(24, 31, FontWeight.Medium), Modifier.width(c.dp(330)))
                Styled(stringResource(R.string.rec_seconds_left, secondsLeft), c.text(34, 42, FontWeight.SemiBold), color = colors.secondary)
            }
            else -> {
                Styled(stringResource(R.string.rec_own_pace, PINCHES), c.text(27, 34, FontWeight.Medium), Modifier.width(c.dp(320)))
                Pill(c, stringResource(R.string.rec_finish), 220, 84, 29, true, onClick = {
                    mark("selesai")
                    onDone()
                })
            }
        }
    }
}
