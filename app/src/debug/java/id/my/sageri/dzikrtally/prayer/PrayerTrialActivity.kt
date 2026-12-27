package id.my.sageri.dzikrtally.prayer

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.DzikrTallyApplication
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.data.LocationSource
import id.my.sageri.dzikrtally.domain.Accent
import id.my.sageri.dzikrtally.domain.City
import id.my.sageri.dzikrtally.domain.CityMatch
import id.my.sageri.dzikrtally.domain.PRAYERS
import id.my.sageri.dzikrtally.domain.SavedLocation
import id.my.sageri.dzikrtally.domain.alertPlace
import id.my.sageri.dzikrtally.domain.match
import id.my.sageri.dzikrtally.domain.nextAlert
import id.my.sageri.dzikrtally.domain.nextPrayer
import id.my.sageri.dzikrtally.domain.parseCities
import id.my.sageri.dzikrtally.reminder.setPrayerAlarm
import id.my.sageri.dzikrtally.ui.Canvas432
import id.my.sageri.dzikrtally.ui.Pill
import id.my.sageri.dzikrtally.ui.ScrollList
import id.my.sageri.dzikrtally.ui.Styled
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme
import java.io.File
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private enum class Condition(val id: String, @StringRes val title: Int) {
    INSIDE_PHONE("dalam_hp", R.string.trial_inside_phone),
    INSIDE_ALONE("dalam_tanpa_hp", R.string.trial_inside_alone),
    OUTSIDE_PHONE("luar_hp", R.string.trial_outside_phone),
    OUTSIDE_ALONE("luar_tanpa_hp", R.string.trial_outside_alone),
}

internal val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH.mm.ss")

private const val TRIAL_DELAY_MS = 30_000L

private fun Context.log() = File(filesDir, "uji-jadwal.csv")

/** Satu baris per percobaan: waktu, lalu isinya. Diambil lewat adb. */
internal fun Context.writeTrial(vararg values: Any?) =
    log().appendText((listOf(LocalDateTime.now().withNano(0)) + values).joinToString(";") + "\n")

private fun Context.trialCount(id: String) = if (log().exists()) log().readLines().count { it.split(";").getOrNull(1) == id } else 0

/** Mengukur lama pencarian lokasi, dan memunculkan pengingat sholat 30 detik kemudian. */
class PrayerTrialActivity : ComponentActivity() {
    private val source by lazy { LocationSource(this) }
    private var message by mutableStateOf<String?>(null)
    private var searching by mutableStateOf(false)
    private var allowed by mutableStateOf(false to false)
    private var pending: Condition? = null
    private var search: Job? = null

    private val askLocation = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val condition = pending
        pending = null
        if (granted && condition != null) find(condition) else message = getString(R.string.trial_no_permission)
    }
    private val askNotification = registerForActivityResult(ActivityResultContracts.RequestPermission()) { refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DzikrTallyTheme(Accent.EMERALD) {
                val text = message
                BackHandler(text != null) { close() }
                if (text == null) TrialList(allowed, { trialCount(it.id) }, ::begin, ::schedule)
                else MessageScreen(text, if (searching) null else ::close)
            }
        }
    }

    /** adb: am start -n PAKET/id.my.sageri.dzikrtally.prayer.PrayerTrialActivity --ez banding true */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("banding", false)) compare()
    }

    private fun compare() {
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        close()
        searching = true
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        search = lifecycleScope.launch {
            compareLocation { message = it }
            close()
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !allowed.second) {
            askNotification.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /** Pencarian lokasi tidak boleh berlanjut setelah layar ini ditinggalkan. */
    override fun onStop() {
        if (searching) close()
        super.onStop()
    }

    private fun refresh() {
        val manager = getSystemService(NotificationManager::class.java)
        val full = Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE || manager.canUseFullScreenIntent()
        allowed = full to manager.areNotificationsEnabled()
    }

    private fun close() {
        search?.cancel()
        searching = false
        message = null
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun begin(condition: Condition) {
        if (source.allowed()) return find(condition)
        pending = condition
        askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    private fun find(condition: Condition) {
        message = getString(R.string.trial_searching)
        searching = true
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        search = lifecycleScope.launch {
            val last = source.last()
            val lastAge = last?.let { (System.currentTimeMillis() - it.time) / 1_000 }
            val start = SystemClock.elapsedRealtime()
            val location = source.find()
            val seconds = (SystemClock.elapsedRealtime() - start) / 1_000.0
            val now = ZonedDateTime.now()
            val cities = assets.open("kota.csv").bufferedReader().use { parseCities(it.readText()) }
            val cityOf = { at: Location ->
                cities.match(SavedLocation.of(at.latitude, at.longitude, at.time, now.offset.totalSeconds / 60))
            }
            val match = location?.let(cityOf)
            val age = location?.let { (System.currentTimeMillis() - it.time) / 1_000 }
            // Koordinatnya sengaja tidak dicatat.
            writeTrial(condition.id, location?.provider, lastAge, seconds, age, location?.accuracy?.toInt(), match?.let(::nameOf))
            message = if (match == null) getString(R.string.trial_not_found, seconds) +
                last?.let { "\n" + getString(R.string.trial_last, nameOf(cityOf(it)), (lastAge ?: 0) / 60) }.orEmpty() else {
                val next = (match as? CityMatch.Found)?.let { nextText(it.city, now) }.orEmpty()
                getString(R.string.trial_found, nameOf(match), seconds, location.accuracy.toInt(), (age ?: 0) / 60) + next
            }
            searching = false
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun nextText(city: City, now: ZonedDateTime): String {
        val (time, at) = nextPrayer(now, city.place)
        return "\n" + getString(R.string.trial_next, time.name, at.format(DateTimeFormatter.ofPattern("HH.mm")))
    }

    private fun nameOf(match: CityMatch) = when (match) {
        is CityMatch.Found -> match.city.name
        is CityMatch.ZoneDiffers -> getString(R.string.trial_zone_differs, match.city.name)
        CityMatch.OutsideIndonesia -> getString(R.string.trial_outside_country)
    }

    /** Memakai pengingat yang sebenarnya, dengan waktu sholat berikutnya yang dimajukan. Setelah itu alarm aslinya terpasang lagi. */
    private fun schedule() {
        lifecycleScope.launch {
            val app = application as DzikrTallyApplication
            app.flow.filterNotNull().first()
            val now = ZonedDateTime.now()
            val place = app.locations.cities().alertPlace(app.settings.value, now.offset.totalSeconds / 60)
            val alert = if (app.settings.value.prayerAlert && place != null) nextAlert(place, PRAYERS, now) else null
            if (alert != null) app.setPrayerAlarm(alert.copy(at = System.currentTimeMillis() + TRIAL_DELAY_MS))
            message = if (alert == null) getString(R.string.trial_alert_off)
            else getString(R.string.trial_set, LocalTime.now().plusSeconds(TRIAL_DELAY_MS / 1_000).format(CLOCK))
        }
    }
}

@Composable
private fun TrialList(allowed: Pair<Boolean, Boolean>, count: (Condition) -> Int, onFind: (Condition) -> Unit, onAlert: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spec = rememberTransformationSpec()
    val state = { ok: Boolean -> if (ok) R.string.trial_allowed else R.string.trial_denied }
    ScrollList(
        header = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Styled(stringResource(R.string.trial_title), TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold))
                Styled(
                    stringResource(R.string.trial_status, stringResource(state(allowed.first)), stringResource(state(allowed.second))),
                    TextStyle(fontSize = 11.3.sp, lineHeight = 14.sp), color = colors.onSurfaceVariant,
                )
            }
        },
    ) {
        // Null: pengingat sholat.
        items(listOf(null) + Condition.entries) { item ->
            Button(
                onClick = { if (item != null) onFind(item) else onAlert() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 43.dp).transformedHeight(this, spec),
                transformation = SurfaceTransformation(spec),
                colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceContainer, contentColor = colors.onSurface),
            ) {
                Column {
                    Styled(
                        stringResource(item?.title ?: R.string.trial_alert),
                        TextStyle(fontSize = 12.2.sp, lineHeight = 14.6.sp, fontWeight = FontWeight.SemiBold),
                    )
                    Styled(
                        if (item != null) stringResource(R.string.trial_tries, count(item)) else stringResource(R.string.trial_alert_hint),
                        TextStyle(fontSize = 11.3.sp, lineHeight = 13.6.sp), color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageScreen(text: String, onDone: (() -> Unit)?) =
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(c.dp(18), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(text, c.text(27, 35, FontWeight.Medium), Modifier.width(c.dp(340)))
            if (onDone != null) Pill(c, stringResource(R.string.trial_done), 220, 84, 29, true, onDone)
        }
    }
