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
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TimePart
import id.my.sageri.dzikrtally.domain.stepTime
import id.my.sageri.dzikrtally.domain.timeText

private val Context.notificationsAllowed get() = getSystemService(NotificationManager::class.java).areNotificationsEnabled()

/**
 * Meminta izin notifikasi jika belum ada. [onBlocked]: sistem tidak mau lagi menampilkan dialognya,
 * jadi izinnya hanya bisa dinyalakan dari pengaturan jam.
 */
@Composable
private fun rememberAskPermission(onBlocked: () -> Unit, onResult: (Boolean) -> Unit): () -> Unit {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var deniedBefore by remember { mutableStateOf(false) }
    fun denied() = Build.VERSION.SDK_INT >= 33 &&
        activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
    val launcher = rememberLauncherForActivityResult(RequestPermission()) { granted ->
        when {
            context.notificationsAllowed -> onResult(true)
            granted || !deniedBefore && !denied() -> onBlocked()
            else -> onResult(false)
        }
    }
    return {
        when {
            context.notificationsAllowed -> onResult(true)
            Build.VERSION.SDK_INT >= 33 -> {
                deniedBefore = denied()
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> onBlocked()
        }
    }
}

private fun Context.openNotificationSettings() {
    val app = Intent(ACTION_APP_NOTIFICATION_SETTINGS).putExtra(EXTRA_APP_PACKAGE, packageName)
    val details = Intent(ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    for (intent in listOf(app, details)) {
        try {
            return startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Tidak semua jam punya halaman notifikasi per aplikasi.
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
fun reminderSummary(settings: Settings): String = when {
    !settings.reminder -> stringResource(R.string.off)
    !LocalContext.current.notificationsAllowed -> stringResource(R.string.reminder_blocked)
    else -> settings.reminderTimes.joinToString(" · ") { timeText(it, settings.language) }
}

@Composable
fun ReminderScreen(settings: Settings, onSettings: (Settings) -> Unit, onBack: () -> Unit, onTime: (Int) -> Unit) {
    val context = LocalContext.current
    val spec = rememberCurveSpec()
    // Izin bisa dicabut dari luar aplikasi, jadi diperiksa lagi setiap kali layar ini tampil.
    var allowed by remember { mutableStateOf(context.notificationsAllowed) }
    LifecycleResumeEffect(Unit) {
        allowed = context.notificationsAllowed
        onPauseOrDispose { }
    }
    val ask = rememberAskPermission(
        // Langsung menyala begitu izinnya diberikan di pengaturan jam.
        onBlocked = {
            onSettings(settings.copy(reminder = true))
            context.openNotificationSettings()
        },
        onResult = {
            allowed = it
            onSettings(settings.copy(reminder = it))
        },
    )
    val on = settings.reminder && allowed
    BackList(stringResource(R.string.settings_reminder), onBack) {
        item {
            SettingRow(
                stringResource(R.string.reminder_me),
                stringResource(if (on) R.string.on else if (settings.reminder) R.string.reminder_blocked else R.string.off),
                Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), checked = on,
            ) { if (on) onSettings(settings.copy(reminder = false)) else ask() }
        }
        if (on) {
            items(settings.reminderTimes.size) { index ->
                SettingRow(
                    stringResource(R.string.reminder_number, index + 1), timeText(settings.reminderTimes[index], settings.language),
                    Modifier.transformedHeight(this, spec), SurfaceTransformation(spec),
                ) { onTime(index) }
            }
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
