package id.my.sageri.dzikrtally.glance

import android.content.Context
import android.content.res.Configuration
import android.util.Log
import android.view.View
import androidx.wear.tiles.TileService
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.TodaySummary
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** Layanan widget dan kartu berjalan di proses aplikasi, jadi angkanya dari sesi yang sama. */
internal suspend fun Context.todaySummary(): TodaySummary = summaries().first

/** Ringkasan hari ini dan besok. Besok selalu kosong, dengan grafik yang sudah bergeser. */
internal suspend fun Context.summaries(): Pair<TodaySummary, TodaySummary> {
    val app = applicationContext as DzikrTallyApplication
    val session = app.flow.filterNotNull().first().session
    val today = LocalDate.now().toEpochDay()
    app.scheduleDayChange(today)
    fun on(day: Long) = TodaySummary.of(session.state.value.history, day, app.settings.value)
    return on(today) to on(today + 1)
}

/** Teks mengikuti bahasa aplikasi, bukan bahasa jam. */
internal fun Context.localized(language: Language): Context = createConfigurationContext(
    Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(language.tag)) },
)

internal val Context.isRtl get() = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL

/** Dibacakan pembaca layar. */
internal fun Context.spoken(summary: TodaySummary): String =
    if (summary.isEmpty) getString(R.string.today_empty).replace('\n', ' ')
    else "${getString(R.string.today_caption)}, ${getString(R.string.today)}: ${summary.totalText}"

/** Meminta jam mengambil ulang isi kartu dan widget. */
internal suspend fun updateGlances(context: Context) {
    TileService.getUpdater(context).requestUpdate(TodayTileService::class.java)
    try {
        TodayWidget.triggerUpdateAll(context)
    } catch (e: Exception) {
        // Batas waktu library termasuk CancellationException, jadi pembatalan asli dibedakan di sini.
        currentCoroutineContext().ensureActive()
        Log.w("DzikrTally", "Widget gagal diperbarui", e)
    }
}
