package id.my.sageri.dzikrtally.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Accent
import id.my.sageri.dzikrtally.domain.DimLevel
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSensitivity
import id.my.sageri.dzikrtally.domain.PinchSource
import id.my.sageri.dzikrtally.domain.pinchSource
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TextScale
import id.my.sageri.dzikrtally.domain.Vibration
import id.my.sageri.dzikrtally.ui.theme.schemeOf

private const val DEFAULT_CUSTOM = 40
private val optionStyle = TextStyle(fontSize = 13.2.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold)

enum class SettingsGroup(@StringRes val title: Int, @StringRes val hint: Int) {
    DZIKIR(R.string.settings_dzikir, R.string.settings_dzikir_hint_pinch),
    DISPLAY(R.string.settings_display, R.string.settings_display_hint),
}

enum class Setting(@StringRes val title: Int, val group: SettingsGroup) {
    PINCH(R.string.pinch, SettingsGroup.DZIKIR),
    PINCH_SENSITIVITY(R.string.pinch_sensitivity, SettingsGroup.DZIKIR),
    PINCH_VIBRATION(R.string.pinch_vibration, SettingsGroup.DZIKIR),
    VIBRATION(R.string.vibration, SettingsGroup.DZIKIR),
    MULTIPLE(R.string.vibrate_every, SettingsGroup.DZIKIR),
    CHANGE_CUE(R.string.change_cue, SettingsGroup.DZIKIR),
    DIM(R.string.dim_after, SettingsGroup.DZIKIR),
    IDLE(R.string.idle_limit, SettingsGroup.DZIKIR),
    COLOR(R.string.color, SettingsGroup.DISPLAY),
    DIM_LEVEL(R.string.dim_level, SettingsGroup.DISPLAY),
    ARABIC(R.string.size_arabic, SettingsGroup.DISPLAY),
    LATIN(R.string.size_latin, SettingsGroup.DISPLAY),
    MEANING(R.string.size_meaning, SettingsGroup.DISPLAY),
}

/** [result] null berarti pilihan ini membuka layar angka sendiri. */
private class Option(val label: String, val selected: Boolean, val result: Settings?, val swatch: Color? = null, val note: String? = null)

@Composable
fun SettingsScreen(
    language: Language,
    onBack: () -> Unit,
    onGroup: (SettingsGroup) -> Unit,
    reminder: String,
    onReminder: () -> Unit,
    onLanguage: () -> Unit,
    onGuide: () -> Unit,
    onAbout: () -> Unit,
) {
    val spec = rememberCurveSpec()
    BackList(stringResource(R.string.settings), onBack) {
        items(SettingsGroup.entries) { group ->
            SettingRow(stringResource(group.title), stringResource(group.hint), Modifier.transformedHeight(this, spec), SurfaceTransformation(spec)) { onGroup(group) }
        }
        item {
            SettingRow(stringResource(R.string.settings_reminder), reminder, Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onReminder)
        }
        item {
            SettingRow(stringResource(R.string.settings_language), language.nativeName, Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onLanguage)
        }
        item {
            SettingRow(stringResource(R.string.settings_guide), stringResource(R.string.settings_guide_hint), Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onGuide)
        }
        item {
            SettingRow(
                stringResource(R.string.settings_about), "${stringResource(R.string.app_name)} ${appVersion()}",
                Modifier.transformedHeight(this, spec), SurfaceTransformation(spec), onClick = onAbout,
            )
        }
    }
}

@Composable
fun SettingsGroupScreen(
    group: SettingsGroup,
    settings: Settings,
    systemPinch: Boolean,
    previewArabic: String,
    onBack: () -> Unit,
    onOpen: (Setting) -> Unit,
) {
    val spec = rememberCurveSpec()
    val reading = LocalShowsReading.current
    val scale = LocalReadingScale.current
    BackList(stringResource(group.title), onBack) {
        if (group == SettingsGroup.DISPLAY && scale.arabic + scale.latin + scale.meaning > 0f) item { ReadingPreview(previewArabic, Modifier.followCurve(this, spec)) }
        val shown = Setting.entries.filter {
            it.group == group && when (it) {
                Setting.LATIN, Setting.MEANING -> reading
                // Kepekaan hanya berlaku untuk pendeteksi sendiri.
                Setting.PINCH_SENSITIVITY -> pinchSource(settings.pinch, systemPinch) == PinchSource.SENSOR
                Setting.PINCH_VIBRATION -> settings.pinch != PinchMode.OFF
                else -> true
            }
        }
        items(shown) { setting ->
            SettingRow(stringResource(setting.title), valueOf(setting, settings), Modifier.transformedHeight(this, spec), SurfaceTransformation(spec)) { onOpen(setting) }
        }
    }
}

@Composable
fun SettingOptionsScreen(
    setting: Setting,
    settings: Settings,
    onBack: () -> Unit,
    onPick: (Settings) -> Unit,
    onCustom: () -> Unit,
) {
    val options = optionsOf(setting, settings)
    val colors = MaterialTheme.colorScheme
    val spec = rememberCurveSpec()
    var preview by remember { mutableStateOf<DimLevel?>(null) }
    BackList(stringResource(setting.title), onBack) {
        items(options) { option ->
            val content = if (option.selected) colors.onPrimary else colors.onSurface
            Button(
                onClick = {
                    option.result?.let(onPick) ?: onCustom()
                    if (setting == Setting.DIM_LEVEL) preview = option.result?.dimLevel
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = RowMinHeight).transformedHeight(this, spec)
                    .semantics {
                        role = Role.RadioButton
                        selected = option.selected
                    },
                transformation = SurfaceTransformation(spec),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (option.selected) colors.primary else colors.surfaceContainer,
                    contentColor = content,
                ),
            ) {
                Column(Modifier.weight(1f)) {
                    Styled(option.label, optionStyle, color = content)
                    option.note?.let { Styled(it, TextStyle(fontSize = 11.3.sp, lineHeight = 13.6.sp, fontWeight = FontWeight.Medium), color = content) }
                }
                Box(
                    Modifier.size(15.dp).border(1.4.dp, content, CircleShape).padding(1.4.dp)
                        .background(option.swatch ?: if (option.selected) content else Color.Transparent, CircleShape),
                )
            }
        }
    }
    preview?.let { DimPreview(it) { preview = null } }
}

@Composable
fun CustomMultipleScreen(current: Int, onBack: () -> Unit, onSave: (Int) -> Unit) {
    var value by rememberSaveable { mutableIntStateOf(if (current in Settings.MULTIPLES) DEFAULT_CUSTOM else current) }
    val bezel = rememberBezelSteps()
    val focus = remember { FocusRequester() }
    val colors = MaterialTheme.colorScheme
    fun change(by: Int) {
        value = (value + by).coerceIn(Settings.MULTIPLE_RANGE)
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
        BackHeader(stringResource(R.string.vibrate_every_title), onBack, Modifier.width(118.dp))
        CountText(value.toString(), TextStyle(fontSize = 49.sp, lineHeight = 52.sp, fontWeight = FontWeight.SemiBold))
        Row(horizontalArrangement = Arrangement.spacedBy(7.5.dp)) {
            RoundButton("−", R.string.decrease, 40.dp) { change(-1) }
            Button(
                onClick = { onSave(value) },
                modifier = Modifier.size(62.dp * widthScale(), 40.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
            ) {
                Styled(
                    stringResource(R.string.save), optionStyle.copy(fontSize = 12.7.sp, textAlign = TextAlign.Center),
                    Modifier.fillMaxWidth(), colors.onPrimary,
                )
            }
            RoundButton("+", R.string.increase, 40.dp) { change(1) }
        }
        Styled(
            stringResource(R.string.or_turn_bezel), TextStyle(fontSize = 11.3.sp, lineHeight = 14.sp),
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun ReadingPreview(arabic: String, modifier: Modifier) {
    val scale = LocalReadingScale.current
    val text = textOf("tasbih")
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().heightIn(min = 70.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (scale.arabic > 0f) ArabicText(arabic, TextStyle(fontSize = 18.8.sp * scale.arabic, lineHeight = 26.4.sp * scale.arabic), colors.secondary)
        if (scale.latin > 0f) Styled(
            stringResource(text.latin),
            TextStyle(fontSize = 13.2.sp * scale.latin, lineHeight = 15.8.sp * scale.latin, fontWeight = FontWeight.SemiBold),
        )
        if (scale.meaning > 0f) Styled(
            stringResource(text.meaning),
            TextStyle(fontSize = 11.8.sp * scale.meaning, lineHeight = 15.3.sp * scale.meaning),
            color = colors.onSurfaceVariant,
        )
    }
}

/** [checked] null berarti baris biasa, bukan saklar. */
@Composable
internal fun SettingRow(
    label: String,
    value: String,
    modifier: Modifier,
    transformation: SurfaceTransformation,
    checked: Boolean? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val content = if (checked == true) colors.onPrimary else colors.onSurface
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = RowMinHeight).semantics {
            if (checked != null) {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            }
        },
        transformation = transformation,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (checked == true) colors.primary else colors.surfaceContainer,
            contentColor = content,
        ),
    ) {
        Column(Modifier.weight(1f)) {
            Styled(label, TextStyle(fontSize = 13.5.sp, lineHeight = 16.2.sp, fontWeight = FontWeight.SemiBold), color = content)
            Styled(
                value, TextStyle(fontSize = 12.sp, lineHeight = 14.4.sp, fontWeight = FontWeight.Medium),
                color = if (checked == true) content else colors.secondary,
            )
        }
    }
}

@Composable
private fun valueOf(setting: Setting, settings: Settings): String =
    if (setting == Setting.MULTIPLE) settings.multiple.toString()
    else optionsOf(setting, settings).first { it.selected }.label

@Composable
private fun labelOf(level: Vibration) = stringResource(
    when (level) {
        Vibration.OFF -> R.string.off
        Vibration.LIGHT -> R.string.vibration_light
        Vibration.MEDIUM -> R.string.vibration_medium
        Vibration.STRONG -> R.string.vibration_strong
    },
)

@Composable
private fun optionsOf(setting: Setting, s: Settings): List<Option> = when (setting) {
    Setting.PINCH -> PinchMode.entries.map {
        val label = when (it) {
            PinchMode.OFF -> R.string.off
            PinchMode.SINGLE -> R.string.pinch_single
            PinchMode.DOUBLE -> R.string.pinch_double
        }
        val note = if (it == PinchMode.SINGLE) stringResource(R.string.pinch_single_note) else null
        Option(stringResource(label), it == s.pinch, s.copy(pinch = it), note = note)
    }
    Setting.PINCH_SENSITIVITY -> PinchSensitivity.entries.map {
        val label = when (it) {
            PinchSensitivity.LOW -> R.string.level_low
            PinchSensitivity.MEDIUM -> R.string.level_medium
            PinchSensitivity.HIGH -> R.string.level_high
        }
        Option(stringResource(label), it == s.pinchSensitivity, s.copy(pinchSensitivity = it))
    }
    Setting.VIBRATION -> Vibration.entries.map { Option(labelOf(it), it == s.vibration, s.copy(vibration = it)) }
    Setting.PINCH_VIBRATION -> Vibration.entries.map { Option(labelOf(it), it == s.pinchVibration, s.copy(pinchVibration = it)) }
    Setting.MULTIPLE -> Settings.MULTIPLES.map { Option(it.toString(), it == s.multiple, s.copy(multiple = it)) } +
        Option(stringResource(R.string.custom), s.multiple !in Settings.MULTIPLES, null)
    Setting.CHANGE_CUE -> listOf(false to R.string.off, true to R.string.on).map { (on, label) ->
        Option(stringResource(label), on == s.changeCue, s.copy(changeCue = on))
    }
    Setting.DIM -> Settings.DIM_CHOICES_MS.map {
        val locale = LocalConfiguration.current.locales[0]
        val seconds = if (it % 1_000 == 0) (it / 1_000).toString() else "%.1f".format(locale, it / 1_000f)
        Option(stringResource(R.string.seconds_value, seconds), it == s.dimMs, s.copy(dimMs = it))
    }
    Setting.IDLE -> listOf(30 to R.string.idle_30s, 60 to R.string.idle_1m).map { (seconds, label) ->
        Option(stringResource(label), seconds == s.idleSeconds, s.copy(idleSeconds = seconds))
    }
    Setting.COLOR -> Accent.entries.map {
        val label = when (it) {
            Accent.EMERALD -> R.string.color_emerald
            Accent.BLUE -> R.string.color_blue
            Accent.PURPLE -> R.string.color_purple
            Accent.GOLD -> R.string.color_gold
            Accent.WHITE -> R.string.color_white
        }
        Option(stringResource(label), it == s.accent, s.copy(accent = it), schemeOf(it).primary)
    }
    Setting.DIM_LEVEL -> DimLevel.entries.map {
        val label = when (it) {
            DimLevel.LOWEST -> R.string.dim_lowest
            DimLevel.LOW -> R.string.dim_low
            DimLevel.MEDIUM -> R.string.size_medium
            DimLevel.HIGH -> R.string.dim_high
        }
        Option(stringResource(label), it == s.dimLevel, s.copy(dimLevel = it))
    }
    Setting.ARABIC -> sizeOptions(s.arabicSize) { s.copy(arabicSize = it) }
    Setting.LATIN -> sizeOptions(s.latinSize) { s.copy(latinSize = it) }
    Setting.MEANING -> sizeOptions(s.meaningSize) { s.copy(meaningSize = it) }
}

@Composable
private fun sizeOptions(current: TextScale, change: (TextScale) -> Settings) = TextScale.entries.map {
    val label = when (it) {
        TextScale.SMALL -> R.string.size_small
        TextScale.MEDIUM -> R.string.size_medium
        TextScale.LARGE -> R.string.size_large
        TextScale.HIDDEN -> R.string.size_hidden
    }
    Option(stringResource(label), it == current, change(it))
}
