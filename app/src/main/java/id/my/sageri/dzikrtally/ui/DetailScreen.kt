package id.my.sageri.dzikrtally.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Dzikir
import kotlin.math.abs

@Composable
fun DetailScreen(
    dzikir: Dzikir,
    target: Int,
    onTarget: (Int) -> Unit,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    val text = textOf(dzikir.id)
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    val scrollFocus = remember { FocusRequester() }
    val targetFocus = remember { FocusRequester() }
    // Bezel menggulir halaman, dan mengubah target hanya setelah angkanya diketuk.
    var editing by remember { mutableStateOf(false) }
    LaunchedEffect(editing) { (if (editing) targetFocus else scrollFocus).requestFocus() }

    ScreenScaffold(scrollState = scroll) {
        Column(
            Modifier.fillMaxSize()
                .rotaryScrollable(RotaryScrollableDefaults.behavior(scroll), scrollFocus)
                .verticalScroll(scroll)
                .padding(start = 19.dp, end = 19.dp, top = 17.dp, bottom = 33.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            val backLabel = stringResource(R.string.back)
            Row(
                Modifier.width(132.dp).heightIn(min = 28.dp)
                    .clickable(role = Role.Button, onClickLabel = backLabel, onClick = onBack),
                horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.ic_back), null, Modifier.size(11.dp), colors.primary)
                Label(text.name, 12.7.sp, 15.sp, FontWeight.SemiBold)
            }
            ArabicText(dzikir.arabic, TextStyle(fontSize = 20.sp, lineHeight = 36.sp), colors.onSurface, Modifier.fillMaxWidth())
            Label(text.latin, 13.2.sp, 18.sp, FontWeight.Medium)
            Label(text.meaning, 12.2.sp, 17.sp, FontWeight.Normal, colors.onSurfaceVariant)
            Label(
                if (dzikir.targetFromHadith) R.string.target else R.string.target_optional,
                11.3.sp, 13.sp, FontWeight.Medium, colors.secondary, Modifier.padding(top = 6.dp),
            )
            Row(
                Modifier.width(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundButton("−", R.string.decrease_target) { onTarget(target - 1) }
                TargetNumber(target, editing, targetFocus, { editing = !editing }, onTarget)
                RoundButton("+", R.string.increase_target) { onTarget(target + 1) }
            }
            Box(
                Modifier.padding(top = 6.dp).width(113.dp).heightIn(min = 41.dp).clip(CircleShape)
                    .background(colors.primary).clickable(role = Role.Button, onClick = onStart),
                contentAlignment = Alignment.Center,
            ) { Label(R.string.start, 15.sp, 18.sp, FontWeight.SemiBold, colors.onPrimary) }
        }
    }
}

@Composable
private fun TargetNumber(
    target: Int,
    editing: Boolean,
    focus: FocusRequester,
    onToggle: () -> Unit,
    onTarget: (Int) -> Unit,
) {
    val step = with(LocalDensity.current) { 24.dp.toPx() }
    var turned by remember { mutableFloatStateOf(0f) }
    val border = if (editing) MaterialTheme.colorScheme.primary else Color.Transparent
    Box(
        Modifier
            .onRotaryScrollEvent {
                if (!editing) return@onRotaryScrollEvent false
                turned += it.verticalScrollPixels
                if (abs(turned) >= step) {
                    onTarget(target + if (turned > 0) 1 else -1)
                    turned = 0f
                }
                true
            }
            .focusRequester(focus)
            .focusable()
            .clip(CircleShape)
            .border(1.5.dp, border, CircleShape)
            .clickable(onClickLabel = stringResource(R.string.adjust_target_with_bezel), onClick = onToggle)
            .padding(horizontal = 6.dp),
    ) {
        Text(
            "%d".format(target),
            style = LocalTextStyle.current.merge(
                TextStyle(fontSize = 30.sp, lineHeight = 33.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            ),
        )
    }
}

@Composable
private fun RoundButton(symbol: String, @StringRes label: Int, onClick: () -> Unit) {
    val description = stringResource(label)
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Text(symbol, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun Label(
    @StringRes text: Int,
    size: TextUnit,
    lineHeight: TextUnit,
    weight: FontWeight,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
) = Text(
    stringResource(text), modifier, color,
    style = LocalTextStyle.current.merge(
        TextStyle(
            fontSize = size, lineHeight = lineHeight, fontWeight = weight,
            textAlign = TextAlign.Center, lineBreak = LineBreak.Heading,
        ),
    ),
)
