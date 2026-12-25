package id.my.sageri.dzikrtally.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.concurrent.futures.await
import androidx.core.net.toUri
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.remote.interactions.RemoteActivityHelper
import id.my.sageri.dzikrtally.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val SITE_URL = "https://sageri.my.id"
private const val PHONE_TIMEOUT_MS = 10_000L
private const val RESULT_MS = 4_000L
private val IconGreen = Color(0xFF0B7A55)
private val noteStyle =
    TextStyle(fontSize = 11.5.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)

@Composable
internal fun appVersion(): String {
    val context = LocalContext.current
    return remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sending by remember { mutableStateOf(false) }
    var opened by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(opened) {
        if (opened != null) {
            delay(RESULT_MS)
            opened = null
        }
    }
    val spec = rememberCurveSpec()
    BackList(stringResource(R.string.about), onBack) {
        item {
            Row(
                Modifier.fillMaxWidth().followCurve(this, spec),
                horizontalArrangement = Arrangement.spacedBy(6.5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Gambar ikon 108 dp, dan bagian yang terlihat hanya 72 dp di tengahnya.
                Box(Modifier.size(28.dp).clip(CircleShape).background(IconGreen), contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.requiredSize(42.dp))
                }
                Styled(
                    stringResource(R.string.app_name),
                    TextStyle(fontSize = 18.8.sp, lineHeight = 22.6.sp, fontWeight = FontWeight.SemiBold), color = colors.secondary,
                )
            }
        }
        item {
            Column(Modifier.fillMaxWidth().followCurve(this, spec), horizontalAlignment = Alignment.CenterHorizontally) {
                Styled(stringResource(R.string.version, appVersion()), noteStyle, color = colors.onSurfaceVariant)
                Styled(stringResource(R.string.made_by), noteStyle, Modifier.padding(top = 6.dp), colors.onSurfaceVariant)
                Styled(stringResource(R.string.author), noteStyle)
            }
        }
        item {
            Box(Modifier.fillMaxWidth().followCurve(this, spec), contentAlignment = Alignment.Center) {
                Button(
                    onClick = {
                        if (!sending) scope.launch {
                            sending = true
                            opened = openOnPhone(context)
                            sending = false
                        }
                    },
                    modifier = Modifier.width(127.dp * widthScale()).heightIn(min = 38.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Styled(
                            stringResource(R.string.site), TextStyle(fontSize = 13.2.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold),
                            color = colors.onPrimary,
                        )
                        Icon(painterResource(R.drawable.ic_open_outside), null, Modifier.size(12.dp), colors.onPrimary)
                    }
                }
            }
        }
        item {
            val message = opened?.let { stringResource(if (it) R.string.opened_on_phone else R.string.phone_unavailable) }
            Styled(
                message.orEmpty(), noteStyle,
                Modifier.fillMaxWidth().followCurve(this, spec).heightIn(min = 14.dp).semantics { liveRegion = LiveRegionMode.Polite },
                colors.onSurfaceVariant,
            )
        }
    }
}

/** Jam umumnya tidak punya browser, jadi situs dibuka di ponsel yang terhubung. */
private suspend fun openOnPhone(context: Context): Boolean = try {
    val intent = Intent(Intent.ACTION_VIEW, SITE_URL.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
    withTimeoutOrNull(PHONE_TIMEOUT_MS) {
        RemoteActivityHelper(context.applicationContext).startRemoteActivity(intent).await()
        true
    } ?: false
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    false
}
