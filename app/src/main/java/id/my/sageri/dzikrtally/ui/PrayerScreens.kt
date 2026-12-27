package id.my.sageri.dzikrtally.ui

import android.Manifest
import android.content.Intent
import android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.data.LocationSource
import id.my.sageri.dzikrtally.domain.City
import id.my.sageri.dzikrtally.domain.DaySchedule
import id.my.sageri.dzikrtally.domain.PlaceState
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.SavedLocation
import id.my.sageri.dzikrtally.domain.SchedulePlace
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.placeOf
import id.my.sageri.dzikrtally.domain.scheduleOf
import id.my.sageri.dzikrtally.domain.shouldSearch
import id.my.sageri.dzikrtally.domain.timeText
import id.my.sageri.dzikrtally.domain.zoneName
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.delay

/** Alasan lokasi tidak bisa diperbarui. */
private enum class Trouble(@StringRes val title: Int, @StringRes val text: Int) {
    FAILED(R.string.prayer_failed, R.string.prayer_failed_text),
    DENIED(R.string.prayer_denied, R.string.prayer_denied_text),
    OFF(R.string.prayer_off, R.string.prayer_off_text),
}

internal val PrayerTime.label
    @StringRes get() = when (this) {
        PrayerTime.SUBUH -> R.string.prayer_subuh
        PrayerTime.SUNRISE -> R.string.prayer_sunrise
        PrayerTime.DZUHUR -> R.string.prayer_dzuhur
        PrayerTime.ASHAR -> R.string.prayer_ashar
        PrayerTime.MAGHRIB -> R.string.prayer_maghrib
        PrayerTime.ISYA -> R.string.prayer_isya
    }

/** Lokasi hanya dicari selama layar ini tampil. Begitu ditinggalkan, pencariannya dibatalkan. */
@Composable
fun PrayerScreen(
    settings: Settings,
    locations: LocationSource,
    today: () -> Long,
    onChange: (Settings.() -> Settings) -> Unit,
    onBack: () -> Unit,
    onPickCity: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latest by rememberUpdatedState(settings)
    // Pengguna yang meminta, jadi batas 12 jam tidak berlaku.
    var asked by rememberSaveable { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var trouble by rememberSaveable { mutableStateOf<Trouble?>(null) }
    // Lokasi yang masih baru dipakai lagi, jadi tanpa tanda ini ketukan pengguna terlihat tidak berpengaruh.
    var upToDate by remember { mutableStateOf(false) }

    LaunchedEffect(asked) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            val offset = ZonedDateTime.now().offset.totalSeconds / 60
            if (!locations.allowed() || !asked && !shouldSearch(latest, System.currentTimeMillis(), offset)) return@repeatOnLifecycle
            if (!locations.enabled()) {
                trouble = Trouble.OFF
                asked = false
                return@repeatOnLifecycle
            }
            searching = true
            try {
                // Lokasi yang sudah diketahui jam tidak dipakai setelah zona waktu berubah, karena bisa dari kota lama.
                val old = latest.location
                val known = if (old == null || !asked && old.offsetMinutes == offset) locations.known()?.takeIf { it.time > (old?.at ?: 0) } else null
                val found = known ?: locations.find()
                trouble = if (found == null) Trouble.FAILED else null
                onChange {
                    if (found == null) copy(locationFailedAt = System.currentTimeMillis())
                    else copy(location = SavedLocation.of(found.latitude, found.longitude, found.time, offset), city = null, locationFailedAt = 0)
                }
                upToDate = asked && found != null
                asked = false
            } finally {
                searching = false
            }
        }
    }
    LifecycleResumeEffect(Unit) {
        // Mungkin baru dinyalakan di pengaturan jam.
        if (trouble == Trouble.DENIED && locations.allowed() || trouble == Trouble.OFF && locations.enabled()) trouble = null
        onPauseOrDispose { }
    }
    val askPermission = rememberAskPermission(
        Manifest.permission.ACCESS_COARSE_LOCATION, { locations.allowed() },
        onBlocked = {
            // Penjelasannya tampil dulu. Pengaturan jam baru dibuka pada ketukan berikutnya.
            if (trouble == Trouble.DENIED) context.openFirst(context.appDetails())
            trouble = Trouble.DENIED
        },
        onResult = { granted ->
            if (granted) asked = true
            trouble = if (granted) null else Trouble.DENIED
        },
    )
    val update = {
        when {
            searching -> Unit
            trouble == Trouble.OFF && !locations.enabled() -> context.openFirst(Intent(ACTION_LOCATION_SOURCE_SETTINGS))
            else -> askPermission()
        }
    }

    // Layar yang padam menghentikan pencarian. Paling lama 1 menit.
    val view = LocalView.current
    DisposableEffect(searching) {
        view.keepScreenOn = searching
        onDispose { view.keepScreenOn = false }
    }

    val cities = rememberCities(locations) ?: return
    val now = currentMinute()
    when (val state = remember(cities, settings.city, settings.location) { cities.placeOf(settings) }) {
        // Kota yang berganti tampil dari atas, supaya namanya langsung terlihat.
        is PlaceState.Ready -> key(state.at.city.name, state.at.picked) {
            ScheduleList(
                state.at, scheduleOf(state.at, now), settings,
                status = when {
                    searching -> stringResource(R.string.prayer_searching)
                    trouble == Trouble.DENIED || trouble == Trouble.OFF -> stringResource(trouble!!.title)
                    trouble == Trouble.FAILED || settings.locationFailedAt > 0 -> settings.location
                        ?.let { stringResource(R.string.prayer_failed_since, momentOf(it.at, today(), settings)) }
                        ?: stringResource(R.string.prayer_failed)
                    upToDate && !state.at.picked -> stringResource(R.string.prayer_up_to_date)
                    state.at.picked -> stringResource(R.string.prayer_picked)
                    else -> settings.location?.let { momentOf(it.at, today(), settings) }.orEmpty()
                },
                onBack, update, onPickCity,
            )
        }
        else -> {
            val problem = trouble
            when {
                searching -> Notice(stringResource(R.string.prayer_searching), stringResource(R.string.prayer_searching_hint), null, {}, onPickCity)
                problem != null -> Notice(
                    stringResource(problem.title), stringResource(problem.text),
                    stringResource(if (problem == Trouble.FAILED) R.string.prayer_retry else R.string.reminder_turn_on), update, onPickCity,
                )
                state is PlaceState.ZoneDiffers -> Notice(
                    stringResource(R.string.prayer_zone), stringResource(R.string.prayer_zone_text, state.city.name),
                    stringResource(R.string.prayer_retry), update, onPickCity,
                )
                state == PlaceState.OutsideIndonesia -> Notice(
                    stringResource(R.string.prayer_outside), stringResource(R.string.prayer_outside_text),
                    stringResource(R.string.prayer_retry), update, onPickCity,
                )
                else -> Notice(
                    stringResource(R.string.prayer_title), stringResource(R.string.prayer_intro),
                    stringResource(R.string.prayer_use_location), update, onPickCity,
                )
            }
        }
    }
}

@Composable
internal fun rememberCities(locations: LocationSource): List<City>? =
    produceState<List<City>?>(null, locations) { value = locations.cities() }.value

/** Berganti tepat di awal menit, dan hanya selama layarnya tampil. */
@Composable
private fun currentMinute(): ZonedDateTime {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    return produceState(ZonedDateTime.now(), lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = ZonedDateTime.now()
                delay(MINUTE_MS - System.currentTimeMillis() % MINUTE_MS)
            }
        }
    }.value
}

private const val MINUTE_MS = 60_000L

/** Contoh: "Hari ini, 16.30", di zona waktu jam. */
@Composable
private fun momentOf(at: Long, today: Long, settings: Settings): String {
    val time = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault())
    return "${dayLabel(time.toLocalDate().toEpochDay(), today)}, ${timeText(time.hour * 60 + time.minute, settings.language)}"
}

@Composable
private fun leftText(minutes: Int): String = when {
    minutes < 60 -> stringResource(R.string.prayer_in_minutes, minutes)
    minutes % 60 == 0 -> stringResource(R.string.prayer_in_hours, minutes / 60)
    else -> stringResource(R.string.prayer_in_both, minutes / 60, minutes % 60)
}

@Composable
private fun ScheduleList(
    at: SchedulePlace,
    schedule: DaySchedule,
    settings: Settings,
    status: String,
    onBack: () -> Unit,
    onUpdate: () -> Unit,
    onPickCity: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val spec = rememberCurveSpec()
    BackList(stringResource(R.string.prayer_title), onBack) {
        item {
            Column(Modifier.fillMaxWidth().followCurve(this, spec), horizontalAlignment = Alignment.CenterHorizontally) {
                Styled("${at.city.name} · ${at.city.zoneName}", captionStyle, Modifier.padding(horizontal = 14.dp), colors.onSurfaceVariant)
                val next = stringResource(schedule.next.label)
                Styled(
                    if (schedule.nextIsTomorrow) stringResource(R.string.prayer_tomorrow, next) else next,
                    TextStyle(fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                    Modifier.padding(top = 5.dp),
                )
                CountText(
                    timeText(schedule.nextAt, settings.language),
                    TextStyle(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold), color = colors.primary,
                )
                Styled(leftText(schedule.minutesLeft), captionStyle)
            }
        }
        items(PrayerTime.entries) { time ->
            val active = time == schedule.next && !schedule.nextIsTomorrow
            val color = if (active) colors.primary else if (time.isPrayer) colors.onSurface else colors.onSurfaceVariant
            Row(
                Modifier.fillMaxWidth().followCurve(this, spec).heightIn(min = 28.dp).padding(horizontal = 22.dp)
                    .semantics(mergeDescendants = true) { selected = active },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Styled(stringResource(time.label), rowStyle, Modifier.weight(1f), color)
                CountText(timeText(schedule.times.getValue(time), settings.language), rowStyle, color = color)
            }
        }
        item {
            SettingRow(
                stringResource(R.string.prayer_update), status,
                Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onUpdate,
            )
        }
        item {
            SettingRow(
                stringResource(R.string.prayer_pick_city), stringResource(R.string.prayer_pick_hint),
                Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onPickCity,
            )
        }
        item { Note(stringResource(R.string.prayer_note), Modifier.followCurve(this, spec)) }
    }
}

private val captionStyle = TextStyle(fontSize = 12.5.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)

/** Belum ada jadwal. [action] null selama lokasi masih dicari. */
@Composable
private fun Notice(title: String, text: String, action: String?, onAction: () -> Unit, onPickCity: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(c.dp(12), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(title, c.text(31, 37, FontWeight.SemiBold), Modifier.width(c.dp(320)))
            Styled(text, c.text(23, 29, FontWeight.Medium), Modifier.width(c.dp(350)), colors.onSurfaceVariant)
            if (action != null) Pill(c, action, 270, 78, 27, true, onAction)
            Pill(c, stringResource(R.string.prayer_pick_city), 230, 68, 26, false, onPickCity)
        }
    }
}

@Composable
fun ProvinceScreen(locations: LocationSource, onBack: () -> Unit, onPick: (String) -> Unit) {
    val provinces = rememberCities(locations)?.map { it.province }?.distinct() ?: return
    ChoiceList(stringResource(R.string.prayer_pick_city), provinces, null, onBack, onPick)
}

@Composable
fun CityScreen(province: String, current: String?, locations: LocationSource, onBack: () -> Unit, onPick: (String) -> Unit) {
    val names = rememberCities(locations)?.filter { it.province == province }?.map { it.name } ?: return
    ChoiceList(province, names, current, onBack, onPick)
}

@Composable
internal fun ChoiceList(title: String, choices: List<String>, current: String?, onBack: () -> Unit, onPick: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spec = rememberCurveSpec()
    BackList(title, onBack) {
        items(choices, key = { it }) { choice ->
            val active = choice == current
            val content = if (active) colors.onPrimary else colors.onSurface
            Button(
                onClick = { onPick(choice) },
                modifier = Modifier.fillMaxWidth().heightIn(min = RowMinHeight).transformedHeight(this, spec).semantics {
                    role = Role.Button
                    selected = active
                },
                transformation = SurfaceTransformation(spec),
                colors = ButtonDefaults.buttonColors(containerColor = if (active) colors.primary else colors.surfaceContainer, contentColor = content),
            ) { Styled(choice, rowStyle, Modifier.weight(1f), content) }
        }
    }
}
