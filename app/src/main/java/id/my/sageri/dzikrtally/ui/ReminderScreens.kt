package id.my.sageri.dzikrtally.ui

import android.Manifest
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
import android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
import android.provider.Settings.ACTION_SETTINGS
import android.provider.Settings.EXTRA_APP_PACKAGE
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SplitSwitchButton
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SwitchButtonDefaults
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.data.LocationSource
import id.my.sageri.dzikrtally.domain.PRAYERS
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TimePart
import id.my.sageri.dzikrtally.domain.alertPlace
import id.my.sageri.dzikrtally.domain.stepTime
import id.my.sageri.dzikrtally.domain.timeText
import id.my.sageri.dzikrtally.domain.withAlert
import id.my.sageri.dzikrtally.domain.withDzikir
import java.time.ZonedDateTime

private val Context.notificationsAllowed get() = getSystemService(NotificationManager::class.java).areNotificationsEnabled()

@Composable
private fun rememberAskPermission(onBlocked: () -> Unit, onResult: (Boolean) -> Unit) = rememberAskPermission(
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else null,
    { notificationsAllowed }, onBlocked, onResult,
)

/**
 * Meminta [permission] jika belum ada. Null berarti sistem tidak punya dialognya. [onBlocked]: sistem tidak mau
 * lagi menampilkan dialognya, jadi izinnya hanya bisa dinyalakan dari pengaturan jam.
 */
@Composable
internal fun rememberAskPermission(
    permission: String?, allowed: Context.() -> Boolean, onBlocked: () -> Unit, onResult: (Boolean) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var deniedBefore by remember { mutableStateOf(false) }
    fun denied() = permission != null && activity?.shouldShowRequestPermissionRationale(permission) == true
    val launcher = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        when {
            context.allowed() -> onResult(true)
            granted || !deniedBefore && !denied() -> onBlocked()
            else -> onResult(false)
        }
    }
    return {
        when {
            context.allowed() -> onResult(true)
            permission != null -> {
                deniedBefore = denied()
                launcher.launch(permission)
            }
            else -> onBlocked()
        }
    }
}

private fun Context.openNotificationSettings() =
    openFirst(Intent(ACTION_APP_NOTIFICATION_SETTINGS).putExtra(EXTRA_APP_PACKAGE, packageName), appDetails())

internal fun Context.appDetails() = Intent(ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))

internal fun Context.openFirst(vararg intents: Intent) {
    for (intent in intents) {
        try {
            return startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Tidak semua jam punya semua halaman pengaturan.
        }
    }
}

/** Ditampilkan sekali, setelah tur atau setelah memperbarui dari versi tanpa pengingat. */
@Composable
fun ReminderPromptScreen(settings: Settings, onAnswer: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ask = rememberAskPermission(onBlocked = { onAnswer(false) }, onResult = onAnswer)
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(c.dp(10), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(c.dp(50)).background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_dzal), null, Modifier.size(c.dp(50)), colors.onPrimary)
            }
            Styled(stringResource(R.string.reminder_prompt_title), c.text(31, 37, FontWeight.SemiBold))
            val (first, second) = settings.reminderTimes.map { timeText(it, settings.language) }
            Styled(
                stringResource(R.string.reminder_prompt_text, first, second), c.text(23, 29, FontWeight.Medium),
                Modifier.width(c.dp(330)), colors.onSurfaceVariant,
            )
            Pill(c, stringResource(R.string.reminder_turn_on), 260, 78, 29, true, ask)
            Pill(c, stringResource(R.string.reminder_later), 214, 68, 26, false, { onAnswer(false) })
        }
    }
}

@Composable
fun reminderSummary(settings: Settings): String {
    val on = listOfNotNull(
        if (settings.prayerAlert) stringResource(R.string.reminder_prayer) else null,
        if (settings.reminder) stringResource(R.string.settings_dzikir) else null,
    )
    return when {
        on.isEmpty() -> stringResource(R.string.off)
        !LocalContext.current.notificationsAllowed -> stringResource(R.string.reminder_blocked)
        else -> on.joinToString(" · ")
    }
}

/** Selama mati, ketukan di mana pun menyalakannya. Setelah nyala, namanya membuka pilihan waktunya. */
@Composable
fun ReminderScreen(
    settings: Settings,
    locations: LocationSource,
    onSettings: (Settings) -> Unit,
    onBack: () -> Unit,
    onPrayer: () -> Unit,
    onDzikir: () -> Unit,
    onPlace: () -> Unit,
    onTips: () -> Unit,
) {
    val context = LocalContext.current
    val spec = rememberCurveSpec()
    // Izin bisa dicabut dari luar aplikasi, jadi diperiksa lagi setiap kali layar ini tampil.
    var allowed by remember { mutableStateOf(context.notificationsAllowed) }
    LifecycleResumeEffect(Unit) {
        allowed = context.notificationsAllowed
        onPauseOrDispose { }
    }
    @Composable
    fun ask(change: (Boolean) -> Settings, onAllowed: () -> Unit = {}) = rememberAskPermission(
        // Langsung menyala begitu izinnya diberikan di pengaturan jam.
        onBlocked = {
            onSettings(change(true))
            context.openNotificationSettings()
        },
        onResult = {
            allowed = it
            onSettings(change(it))
            if (it) onAllowed()
        },
    )
    val askPrayer = ask({ settings.copy(prayerAlert = it) }) { if (hasSleepingApps) onTips() }
    val askDzikir = ask({ settings.copy(reminder = it) })
    val hasPlace = rememberHasPlace(settings, locations)
    val prayerOn = settings.prayerAlert && allowed && hasPlace != false
    val dzikirOn = settings.reminder && allowed
    BackList(stringResource(R.string.settings_reminder), onBack) {
        item {
            SplitRow(
                stringResource(R.string.reminder_prayer),
                when {
                    settings.prayerAlert && !allowed -> stringResource(R.string.reminder_blocked)
                    hasPlace == false -> stringResource(R.string.reminder_need_place)
                    !settings.prayerAlert -> stringResource(R.string.off)
                    settings.prayerAlertTimes.size == PRAYERS.size -> stringResource(R.string.on)
                    else -> namesOf(settings.prayerAlertTimes)
                },
                prayerOn, Modifier.transformedHeight(this, spec), SurfaceTransformation(spec),
                onSwitch = {
                    when {
                        prayerOn -> onSettings(settings.copy(prayerAlert = false))
                        hasPlace == false -> onPlace()
                        else -> askPrayer()
                    }
                },
                onOpen = onPrayer,
            )
        }
        item {
            SplitRow(
                stringResource(R.string.settings_dzikir),
                when {
                    dzikirOn && hasPlace == true -> namesOf(settings.dzikirTimes)
                    dzikirOn -> settings.reminderTimes.joinToString(" · ") { timeText(it, settings.language) }
                    settings.reminder -> stringResource(R.string.reminder_blocked)
                    else -> stringResource(R.string.off)
                },
                dzikirOn, Modifier.transformedHeight(this, spec), SurfaceTransformation(spec),
                onSwitch = { if (dzikirOn) onSettings(settings.copy(reminder = false)) else askDzikir() },
                onOpen = onDzikir,
            )
        }
    }
}

/** Null selama data kota masih dibaca. */
@Composable
private fun rememberHasPlace(settings: Settings, locations: LocationSource): Boolean? =
    rememberCities(locations)?.let { it.alertPlace(settings, ZonedDateTime.now().offset.totalSeconds / 60) != null }

@Composable
private fun namesOf(times: Set<PrayerTime>) = PRAYERS.filter { it in times }.map { stringResource(it.label) }.joinToString(" · ")

@Composable
private fun SplitRow(
    label: String, value: String, checked: Boolean, modifier: Modifier, transformation: SurfaceTransformation,
    onSwitch: () -> Unit, onOpen: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // Sedikit lebih terang dari barisnya, supaya terlihat sebagai tombol sendiri.
    val split = lerp(colors.surfaceContainer, colors.onSurface, 0.08f)
    SplitSwitchButton(
        checked = checked,
        onCheckedChange = { onSwitch() },
        toggleContentDescription = label,
        onContainerClick = if (checked) onOpen else onSwitch,
        modifier = modifier.fillMaxWidth(),
        colors = SwitchButtonDefaults.splitSwitchButtonColors(
            checkedContainerColor = colors.surfaceContainer,
            checkedSplitContainerColor = split,
            checkedThumbColor = colors.onPrimary,
            checkedThumbIconColor = colors.primary,
            checkedTrackColor = colors.primary,
            checkedTrackBorderColor = colors.primary,
            uncheckedContainerColor = colors.surfaceContainer,
            uncheckedSplitContainerColor = split,
            uncheckedThumbColor = colors.onSurfaceVariant,
            uncheckedTrackColor = colors.surfaceContainer,
            uncheckedTrackBorderColor = colors.onSurfaceVariant,
        ),
        transformation = transformation,
        secondaryLabel = {
            Styled(value, TextStyle(fontSize = 12.sp, lineHeight = 14.4.sp, fontWeight = FontWeight.Medium), color = colors.secondary)
        },
        label = { Styled(label, TextStyle(fontSize = 13.5.sp, lineHeight = 16.2.sp, fontWeight = FontWeight.SemiBold)) },
    )
}

@Composable
fun PrayerReminderScreen(settings: Settings, onSettings: (Settings) -> Unit, onBack: () -> Unit, onTips: () -> Unit) {
    val spec = rememberCurveSpec()
    BackList(stringResource(R.string.prayer_reminder), onBack) {
        items(PRAYERS.toList()) { time ->
            val on = settings.prayerAlert && time in settings.prayerAlertTimes
            SettingRow(
                stringResource(time.label), stringResource(if (on) R.string.on else R.string.off),
                Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), checked = on,
            ) {
                val new = settings.withAlert(time, !on)
                onSettings(new)
                // Yang terakhir dimatikan, jadi tidak ada lagi yang bisa dipilih di sini.
                if (!new.prayerAlert) onBack()
            }
        }
        if (hasSleepingApps) item {
            SettingRow(
                stringResource(R.string.reminder_tips), stringResource(R.string.reminder_tips_hint),
                Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onTips,
            )
        }
    }
}

/** Jam tetap hanya tampil selama lokasi atau kota belum ada. Setelah itu, daftar sholat menggantikannya. */
@Composable
fun DzikirReminderScreen(
    settings: Settings,
    locations: LocationSource,
    onSettings: (Settings) -> Unit,
    onBack: () -> Unit,
    onTime: (Int) -> Unit,
    onDelay: () -> Unit,
    onPlace: () -> Unit,
) {
    val spec = rememberCurveSpec()
    val hasPlace = rememberHasPlace(settings, locations) ?: return
    BackList(stringResource(R.string.reminder_channel), onBack) {
        if (hasPlace) {
            items(PRAYERS.toList()) { time ->
                val on = settings.reminder && time in settings.dzikirTimes
                SettingRow(
                    stringResource(R.string.reminder_after_prayer, stringResource(time.label)), stringResource(if (on) R.string.on else R.string.off),
                    Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), checked = on,
                ) {
                    val new = settings.withDzikir(time, !on)
                    onSettings(new)
                    if (!new.reminder) onBack()
                }
            }
            item {
                SettingRow(
                    stringResource(R.string.reminder_delay), stringResource(R.string.reminder_minutes, settings.dzikirDelay),
                    Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onDelay,
                )
            }
        } else {
            items(settings.reminderTimes.size) { index ->
                SettingRow(
                    stringResource(R.string.reminder_number, index + 1), timeText(settings.reminderTimes[index], settings.language),
                    Modifier.transformedHeight(this, spec), SurfaceTransformation(spec),
                ) { onTime(index) }
            }
            item {
                SettingRow(
                    stringResource(R.string.reminder_by_prayer), stringResource(R.string.reminder_need_place),
                    Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onPlace,
                )
            }
        }
    }
}

@Composable
fun DzikirDelayScreen(settings: Settings, onBack: () -> Unit, onPick: (Int) -> Unit) {
    val labels = Settings.DZIKIR_DELAYS.map { stringResource(R.string.reminder_minutes, it) }
    ChoiceList(
        stringResource(R.string.reminder_delay), labels, labels[Settings.DZIKIR_DELAYS.indexOf(settings.dzikirDelay)], onBack,
    ) { onPick(Settings.DZIKIR_DELAYS[labels.indexOf(it)]) }
}

/** Hemat daya Samsung membekukan aplikasi yang masuk daftar Aplikasi nonaktif, sehingga alarmnya terlambat. */
private val hasSleepingApps = Build.MANUFACTURER.equals("samsung", ignoreCase = true)

@Composable
fun ReminderTipsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(c.dp(10), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(stringResource(R.string.reminder_tips_title), c.text(29, 35, FontWeight.SemiBold), Modifier.width(c.dp(290)))
            Styled(
                stringResource(R.string.reminder_tips_text, stringResource(R.string.app_name)), c.text(22, 28, FontWeight.Medium),
                Modifier.width(c.dp(360)), colors.onSurfaceVariant,
            )
            Pill(c, stringResource(R.string.reminder_tips_open), 270, 76, 26, true, { context.openFirst(Intent(ACTION_SETTINGS)) })
            Pill(c, stringResource(R.string.reminder_tips_done), 214, 66, 25, false, onBack)
        }
    }
}

/** Ketuk jam atau menit untuk memilih bagian yang diubah oleh tombol dan bezel. */
@Composable
fun ReminderTimeScreen(index: Int, settings: Settings, onBack: () -> Unit, onSave: (Int) -> Unit) {
    var time by rememberSaveable { mutableIntStateOf(settings.reminderTimes[index]) }
    var part by rememberSaveable { mutableStateOf(TimePart.HOUR) }
    val bezel = rememberBezelSteps()
    val focus = remember { FocusRequester() }
    val colors = MaterialTheme.colorScheme
    fun change(by: Int) {
        time = stepTime(time, part, by)
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Column(
        Modifier.fillMaxSize().background(colors.background)
            .onRotaryScrollEvent {
                change(bezel.turn(it.verticalScrollPixels))
                true
            }
            .focusRequester(focus).focusable()
            .padding(top = 17.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BackHeader(stringResource(R.string.reminder_number, index + 1), onBack, Modifier.width(132.dp))
        // Jam selalu di kiri menit, juga di bahasa Arab.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val (hour, minute) = timeText(time, settings.language).chunked(3)
                TimeNumber(hour.take(2), R.string.hour, part == TimePart.HOUR) { part = TimePart.HOUR }
                CountText(hour.drop(2), timeStyle)
                TimeNumber(minute, R.string.minute, part == TimePart.MINUTE) { part = TimePart.MINUTE }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.5.dp)) {
            RoundButton("−", R.string.decrease, 40.dp) { change(-1) }
            Button(
                onClick = { onSave(time) },
                modifier = Modifier.size(62.dp * widthScale(), 40.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
            ) {
                Styled(
                    stringResource(R.string.save),
                    TextStyle(fontSize = 12.7.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                    Modifier.fillMaxWidth(), colors.onPrimary,
                )
            }
            RoundButton("+", R.string.increase, 40.dp) { change(1) }
        }
        Styled(stringResource(R.string.or_turn_bezel), TextStyle(fontSize = 11.3.sp, lineHeight = 14.sp), color = colors.onSurfaceVariant)
    }
}

private val timeStyle = TextStyle(fontSize = 38.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold)

@Composable
private fun TimeNumber(text: String, @StringRes label: Int, selected: Boolean, onClick: () -> Unit) {
    val description = stringResource(label)
    Box(
        Modifier.clip(CircleShape)
            .border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
            .selectable(selected, onClick = onClick)
            .semantics { contentDescription = "$description $text" }
            .padding(horizontal = 9.dp),
    ) { CountText(text, timeStyle) }
}
