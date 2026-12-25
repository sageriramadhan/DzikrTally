package id.my.sageri.dzikrtally.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.Language
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val BEADS = 33
private const val LANGUAGE = "language"
private const val HELLO = "hello"
private const val GLANCE = "glance"
private const val HOW_TO = "how_to"

/** Hanya saat pertama dibuka: bahasa, salam, sekilas pandang, tur. */
@Composable
fun WelcomeFlow(catalog: DzikirCatalog, language: Language, onLanguage: (Language) -> Unit, onDone: () -> Unit) {
    val nav = rememberSwipeDismissableNavController()
    val current by rememberUpdatedState(language)
    fun go(route: String) = nav.navigate(route) { launchSingleTop = true }
    AppScaffold(timeText = {}) {
        SwipeDismissableNavHost(nav, startDestination = LANGUAGE) {
            composable(LANGUAGE) { LanguageScreen(current, onBack = null) { onLanguage(it); go(HELLO) } }
            composable(HELLO) { HelloScreen { go(GLANCE) } }
            composable(GLANCE) { GlanceScreen { go(HOW_TO) } }
            composable(HOW_TO) { TourScreen(catalog, current, onDone) }
        }
    }
}

/** [onBack] null saat sambutan: judulnya dua bahasa karena bahasa belum dipilih. */
@Composable
fun LanguageScreen(current: Language, onBack: (() -> Unit)?, onPick: (Language) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spec = rememberCurveSpec()
    ScrollList(
        header = { modifier ->
            if (onBack != null) BackHeader(stringResource(R.string.settings_language), onBack, modifier.fillMaxWidth(), oneLine = true)
            else FirstLanguageHeader(modifier)
        },
    ) {
        items(Language.entries) { language ->
            val active = language == current
            val content = if (active) colors.onPrimary else colors.onSurface
            Button(
                onClick = { onPick(language) },
                modifier = Modifier.fillMaxWidth().heightIn(min = RowMinHeight).transformedHeight(this, spec).semantics {
                    role = Role.RadioButton
                    selected = active
                },
                transformation = SurfaceTransformation(spec),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (active) colors.primary else colors.surfaceContainer, contentColor = content,
                ),
            ) {
                Styled(
                    language.nativeName,
                    TextStyle(fontSize = 13.2.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                    Modifier.fillMaxWidth(), content,
                )
            }
        }
    }
}

@Composable
private fun FirstLanguageHeader(modifier: Modifier) = Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
    val colors = MaterialTheme.colorScheme
    Icon(painterResource(R.drawable.ic_globe), null, Modifier.size(21.dp), colors.primary)
    Styled(
        stringResource(R.string.choose_language_id),
        TextStyle(fontSize = 12.7.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold), Modifier.padding(top = 4.dp),
    )
    Styled(
        stringResource(R.string.choose_language_en),
        TextStyle(fontSize = 11.3.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium), color = colors.onSurfaceVariant,
    )
}

@Composable
private fun HelloScreen(onStart: () -> Unit) = BeadPage(11) { c ->
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(c.dp(14), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Styled(stringResource(R.string.welcome_greeting), c.text(36, 44, FontWeight.SemiBold))
        Styled(
            stringResource(R.string.welcome_title), c.text(27, 34, FontWeight.Medium), Modifier.width(c.dp(280)),
            MaterialTheme.colorScheme.secondary,
        )
        Box(Modifier.padding(top = c.dp(14))) { Pill(c, stringResource(R.string.welcome_start), 220, 84, 29, true, onStart) }
    }
}

@Composable
fun GlanceScreen(onNext: () -> Unit) =
    TextPage(22, R.string.glance_title, listOf(R.string.glance_1, R.string.glance_2, R.string.glance_3), R.string.welcome_next, onNext)

/** Versi teks dari [TourScreen], untuk pembaca layar. */
@Composable
fun HowToScreen(onDone: () -> Unit) =
    TextPage(
        33, R.string.howto_title, listOf(R.string.howto_1, R.string.howto_2, R.string.howto_wake, R.string.howto_pinch),
        R.string.welcome_go, onDone,
    )

@Composable
private fun TextPage(beads: Int, @StringRes title: Int, lines: List<Int>, @StringRes button: Int, onClick: () -> Unit) =
    BeadPage(beads) { c ->
        // Empat petunjuk hanya muat dengan huruf dan jarak yang sedikit lebih kecil.
        val dense = lines.size > 3
        Column(
            Modifier.align(Alignment.TopCenter).offset(y = c.dp(44)).width(c.dp(292)),
            verticalArrangement = Arrangement.spacedBy(c.dp(if (dense) 5 else 8)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(stringResource(title), c.text(26, if (dense) 33 else 36, FontWeight.SemiBold), color = MaterialTheme.colorScheme.secondary)
            lines.forEach { Styled(stringResource(it), if (dense) c.text(23, 28, FontWeight.Medium) else c.text(25, 31, FontWeight.Medium)) }
        }
        val text = stringResource(button)
        Box(Modifier.align(Alignment.TopCenter).offset(y = c.dp(304))) {
            Pill(c, text, 200, 76, if (text.length > 9) 26 else 29, true, onClick)
        }
    }

/** Bingkai 33 butir tasbih yang terisi sesuai langkah. */
@Composable
internal fun BeadPage(filled: Int, content: @Composable BoxScope.(Canvas432) -> Unit) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Canvas(Modifier.fillMaxSize()) {
            val unit = size.width / 432
            repeat(BEADS) {
                val angle = 2 * PI * it / BEADS
                val at = Offset((216 + 198 * sin(angle)).toFloat() * unit, (216 - 198 * cos(angle)).toFloat() * unit)
                drawCircle(if (it < filled) colors.primary else colors.surfaceContainer, 9 * unit, at)
            }
        }
        Box(Modifier.fillMaxSize()) { content(c) }
    }
}
