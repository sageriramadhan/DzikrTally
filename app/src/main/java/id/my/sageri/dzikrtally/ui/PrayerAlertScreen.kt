package id.my.sageri.dzikrtally.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.MaterialTheme
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.PrayerAlert
import id.my.sageri.dzikrtally.domain.timeText

private const val RING_NANOS = 7_000_000_000L

@Composable
internal fun PrayerAlertScreen(alert: PrayerAlert, language: Language, onCheck: () -> Unit, onTimeout: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var gone by remember { mutableFloatStateOf(0f) }
    // Memakai waktu bingkai, supaya tetap 7 detik walaupun animasi sistem dimatikan.
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (gone < 1f) gone = withFrameNanos { ((it - start).toFloat() / RING_NANOS).coerceAtMost(1f) }
        onTimeout()
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        val c = Canvas432(maxWidth / 432, LocalDensity.current)
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Styled(alert.city, c.text(26, 32, FontWeight.Medium), Modifier.width(c.dp(290)), colors.onSurfaceVariant)
            Styled(stringResource(alert.time.label), c.text(56, 66, FontWeight.SemiBold))
            CountText(timeText(alert.minutes, language), c.text(36, 44, FontWeight.Medium), Modifier.padding(bottom = c.dp(16)), colors.secondary)
            val label = stringResource(R.string.prayer_close)
            Box(
                Modifier.size(c.dp(148)).clip(CircleShape).clickable(role = Role.Button, onClick = onCheck)
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val width = size.width * 0.07f
                    // Habis searah jarum jam mulai dari pukul 12, juga di bahasa Arab.
                    drawArc(
                        colors.primary, -90f + 360f * gone, 360f * (1 - gone), false, Offset(width / 2, width / 2),
                        Size(size.width - width, size.height - width), style = Stroke(width, cap = StrokeCap.Round),
                    )
                }
                Box(Modifier.size(c.dp(112)).background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(c.dp(52))) {
                        val check = Path().apply {
                            moveTo(size.width * 0.08f, size.height * 0.54f)
                            lineTo(size.width * 0.38f, size.height * 0.82f)
                            lineTo(size.width * 0.94f, size.height * 0.2f)
                        }
                        drawPath(check, colors.onPrimary, style = Stroke(size.width * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }
    }
}
