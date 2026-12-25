package id.my.sageri.dzikrtally.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onPreRotaryScrollEvent
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.BezelSteps
import id.my.sageri.dzikrtally.domain.Dzikir
import id.my.sageri.dzikrtally.ui.theme.BaseTextStyle

@Composable
fun DetailScreen(
    dzikir: Dzikir,
    target: Int,
    onChangeTarget: (Int) -> Unit,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    val text = textOf(dzikir.id)
    val scale = LocalReadingScale.current.allShown()
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val scrollFocus = remember { FocusRequester() }
    // Bezel menggulir halaman, dan mengubah target hanya setelah angkanya diketuk.
    var editing by remember { mutableStateOf(false) }
    val bezel = rememberBezelSteps()
    LaunchedEffect(Unit) { scrollFocus.requestFocus() }

    ScreenScaffold(scrollState = scroll) {
        Column(
            Modifier.fillMaxSize()
                .onPreRotaryScrollEvent {
                    if (!editing) return@onPreRotaryScrollEvent false
                    val step = bezel.turn(it.verticalScrollPixels)
                    if (step != 0) onChangeTarget(step)
                    true
                }
                .rotaryScrollable(RotaryScrollableDefaults.behavior(scroll), scrollFocus)
                .verticalScroll(scroll)
                .padding(start = 19.dp, end = 19.dp, top = 17.dp, bottom = 33.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            BackHeader(stringResource(text.name), onBack, Modifier.width(132.dp))
            ArabicText(dzikir.arabic, TextStyle(fontSize = 20.sp * scale.arabic, lineHeight = 36.sp * scale.arabic), colors.onSurface, Modifier.fillMaxWidth())
            if (LocalShowsReading.current) {
                Label(text.latin, 13.2.sp * scale.latin, 18.sp * scale.latin, FontWeight.Medium)
                Label(text.meaning, 12.2.sp * scale.meaning, 17.sp * scale.meaning, FontWeight.Normal, color = colors.onSurfaceVariant)
            }
            Label(
                if (dzikir.targetFromHadith) R.string.target else R.string.target_optional,
                11.3.sp, 13.sp, FontWeight.Medium, Modifier.padding(top = 6.dp), colors.secondary,
            )
            Row(
                Modifier.width(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundButton("−", R.string.decrease_target) { onChangeTarget(-1) }
                TargetNumber(target, editing) { editing = !editing }
                RoundButton("+", R.string.increase_target) { onChangeTarget(1) }
            }
            Box(
                Modifier.padding(top = 6.dp).width(113.dp).heightIn(min = 41.dp).clip(CircleShape)
                    .background(colors.primary).clickable(role = Role.Button, onClick = onStart),
                contentAlignment = Alignment.Center,
            ) { Label(R.string.start, 15.sp, 18.sp, FontWeight.SemiBold, color = colors.onPrimary) }
        }
    }
}

/** Satu ketukan putaran bezel jauh di atas 24 dp, jadi selalu berarti satu langkah. */
@Composable
internal fun rememberBezelSteps(): BezelSteps {
    val perStep = with(LocalDensity.current) { 24.dp.toPx() }
    return remember(perStep) { BezelSteps(perStep) }
}

/** Judul layar yang juga menjadi tombol kembali. */
/** [oneLine]: judul panjang mengecil sampai muat di lengkung atas layar, juga saat huruf jam diperbesar. */
@Composable
internal fun BackHeader(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, oneLine: Boolean = false) = Row(
    modifier.heightIn(min = 28.dp)
        .clickable(role = Role.Button, onClickLabel = stringResource(R.string.back), onClick = onBack),
    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
) {
    Icon(painterResource(R.drawable.ic_back), null, Modifier.size(11.dp), MaterialTheme.colorScheme.primary)
    val style = TextStyle(fontSize = 14.sp, lineHeight = 16.5.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    if (oneLine) {
        BasicText(
            title, Modifier.widthIn(max = LocalConfiguration.current.screenWidthDp.dp * TITLE_FRACTION),
            style = BaseTextStyle.merge(style).copy(color = MaterialTheme.colorScheme.onSurface), maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 14.sp),
        )
    } else {
        Styled(title, style)
    }
}

/** Lebar judul terhadap layar, supaya panah kembali tetap terlihat. */
private const val TITLE_FRACTION = 0.66f

@Composable
private fun TargetNumber(target: Int, editing: Boolean, onToggle: () -> Unit) {
    val border = if (editing) MaterialTheme.colorScheme.primary else Color.Transparent
    Box(
        Modifier
            .clip(CircleShape)
            .border(1.5.dp, border, CircleShape)
            .clickable(onClickLabel = stringResource(R.string.adjust_target_with_bezel), onClick = onToggle)
            .padding(horizontal = 6.dp),
    ) {
        Text(
            target.toString(),
            style = BaseTextStyle.merge(
                TextStyle(fontSize = 30.sp, lineHeight = 33.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            ),
        )
    }
}

@Composable
internal fun RoundButton(symbol: String, @StringRes label: Int, size: Dp = 36.dp, onClick: () -> Unit) {
    val description = stringResource(label)
    Box(
        Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Text(symbol, style = BaseTextStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold)) }
}

@Composable
private fun Label(
    @StringRes text: Int,
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) = Text(
    stringResource(text), modifier, color,
    style = BaseTextStyle.merge(
        TextStyle(
            fontSize = size, lineHeight = lineHeight, fontWeight = weight,
            textAlign = TextAlign.Center, lineBreak = LineBreak.Heading,
        ),
    ),
)
