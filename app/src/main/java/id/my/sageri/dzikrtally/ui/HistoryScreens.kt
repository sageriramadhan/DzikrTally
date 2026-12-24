package id.my.sageri.dzikrtally.ui

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.History
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val rowStyle = TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)
private val noteStyle =
    TextStyle(fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Normal, textAlign = TextAlign.Center)

/** Total per hari, terbaru di atas. */
@Composable
fun HistoryScreen(history: History, today: () -> Long, onBack: () -> Unit, onDay: (Long) -> Unit) {
    val now = currentDay(today)
    val kept = history.prune(now)
    val days = kept.days.keys.sortedDescending()
    val colors = MaterialTheme.colorScheme
    val spec = rememberTransformationSpec()
    BackList(stringResource(R.string.history), onBack) {
        if (days.isEmpty()) {
            item {
                Styled(
                    stringResource(R.string.history_empty),
                    TextStyle(fontSize = 15.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                    Modifier.fillMaxWidth().padding(top = 20.dp),
                )
            }
            item { Note(stringResource(R.string.history_empty_hint)) }
        } else {
            items(days, key = { it }) { day ->
                Button(
                    onClick = { onDay(day) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp).transformedHeight(this, spec),
                    transformation = SurfaceTransformation(spec),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.surfaceContainer, contentColor = colors.onSurface,
                    ),
                ) {
                    Styled(dayLabel(day, now), rowStyle, Modifier.weight(1f))
                    CountText(kept.total(day).toString(), rowStyle.copy(fontSize = 14.sp), color = colors.secondary)
                }
            }
            item { Note(stringResource(R.string.history_expiry)) }
        }
    }
}

/** Rincian satu hari, urut seperti di Daftar dzikir. */
@Composable
fun HistoryDayScreen(day: Long, history: History, order: List<String>, today: () -> Long, onBack: () -> Unit) {
    val counts = history.days[day].orEmpty()
    val colors = MaterialTheme.colorScheme
    BackList(dayLabel(day, currentDay(today)), onBack) {
        item {
            CountText(
                history.total(day).toString(),
                TextStyle(fontSize = 30.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                Modifier.fillMaxWidth(),
            )
        }
        item { Note(stringResource(R.string.total_count)) }
        items(order.filter { it in counts }, key = { it }) { id ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 28.dp).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Styled(stringResource(nameOf(id)), rowStyle.copy(fontWeight = FontWeight.Medium), Modifier.weight(1f))
                CountText(counts.getValue(id).toString(), rowStyle, color = colors.secondary)
            }
        }
    }
}

@Composable
internal fun BackList(title: String, onBack: () -> Unit, content: TransformingLazyColumnScope.() -> Unit) =
    ScrollList({ BackHeader(title, onBack, Modifier.fillMaxWidth()) }, content)

/** Ruang di bawah daftar supaya tombol terakhir bisa naik sampai tidak terpotong lengkung layar. */
@Composable
internal fun roomForLastRow(padding: PaddingValues): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = padding.calculateStartPadding(direction),
        top = padding.calculateTopPadding(),
        end = padding.calculateEndPadding(direction),
        bottom = maxOf(padding.calculateBottomPadding(), LocalConfiguration.current.screenHeightDp.dp * 0.21f),
    )
}

@Composable
internal fun ScrollList(header: @Composable () -> Unit, content: TransformingLazyColumnScope.() -> Unit) {
    val state = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = state) { padding ->
        TransformingLazyColumn(state = state, contentPadding = roomForLastRow(padding)) {
            item { header() }
            content()
        }
    }
}

@Composable
private fun Note(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Styled(text, noteStyle, Modifier.fillMaxWidth().padding(horizontal = 18.dp), color)

/** Dibaca ulang saat layar kembali aktif, supaya "Hari ini" benar setelah tengah malam. */
@Composable
private fun currentDay(today: () -> Long): Long {
    var day by remember { mutableLongStateOf(today()) }
    LifecycleResumeEffect(Unit) {
        day = today()
        onPauseOrDispose { }
    }
    return day
}

@Composable
private fun dayLabel(day: Long, today: Long): String = when (day) {
    today -> stringResource(R.string.today)
    today - 1 -> stringResource(R.string.yesterday)
    else -> {
        val locale = LocalConfiguration.current.locales[0]
        val pattern = DateFormat.getBestDateTimePattern(locale, "EEEdMMM")
        LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}
