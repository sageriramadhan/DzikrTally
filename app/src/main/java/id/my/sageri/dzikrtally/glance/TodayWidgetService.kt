package id.my.sageri.dzikrtally.glance

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.remote.creation.compose.action.rememberPendingIntentAction
import androidx.compose.remote.creation.compose.layout.RemoteAlignment
import androidx.compose.remote.creation.compose.layout.RemoteArrangement
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteColumn
import androidx.compose.remote.creation.compose.layout.RemoteComposable
import androidx.compose.remote.creation.compose.layout.RemoteImage
import androidx.compose.remote.creation.compose.layout.RemoteRow
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.modifier.size
import androidx.compose.remote.creation.compose.state.RemoteImageBitmap
import androidx.compose.remote.creation.compose.state.rc
import androidx.compose.remote.creation.compose.state.rdp
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.remote.creation.compose.state.rsp
import androidx.compose.remote.creation.compose.text.RemoteFontWeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.applyCanvas
import androidx.core.graphics.createBitmap
import androidx.glance.wear.AssociateWithGlanceWearWidget
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.GlanceWearWidgetService
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.core.WearWidgetParams
import androidx.wear.compose.remote.material3.RemoteText
import id.my.sageri.dzikrtally.MainActivity
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.TodaySummary
import id.my.sageri.dzikrtally.ui.theme.schemeOf

@AssociateWithGlanceWearWidget(TodayWidget::class)
class TodayWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = TodayWidget
}

/** Widget kecil: total dzikir hari ini di atas warna tema. Ketukan membuka penghitung. */
object TodayWidget : GlanceWearWidget() {
    override suspend fun provideWidgetData(context: Context, params: WearWidgetParams): WearWidgetData {
        val summary = context.todaySummary()
        val localized = context.localized(summary.language)
        val scheme = schemeOf(summary.accent)
        val picture =
            if (summary.isEmpty) localized.picture(R.drawable.ic_sayu, scheme.primary)
            else localized.picture(R.drawable.ic_dzal, scheme.surfaceContainer, circle = scheme.primary)
        return WearWidgetDocument(
            background = { RemoteBox(RemoteModifier.fillMaxSize().background(scheme.surfaceContainer.rc)) },
        ) {
            Content(localized, summary, picture)
        }
    }
}

@RemoteComposable
@Composable
private fun Content(context: Context, summary: TodaySummary, picture: Bitmap) {
    val scheme = schemeOf(summary.accent)
    val open = rememberPendingIntentAction { host ->
        PendingIntent.getActivity(
            host,
            0,
            Intent(host, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
    val image = @RemoteComposable @Composable {
        RemoteImage(
            bitmap = RemoteImageBitmap(picture.asImageBitmap()),
            contentDescription = context.spoken(summary).rs,
            modifier = RemoteModifier.size(PICTURE_DP.rdp),
        )
    }
    // Ruangnya tetap, jadi huruf tidak ikut membesar bersama pengaturan huruf jam.
    val fontScale = context.resources.configuration.fontScale.coerceAtLeast(0.5f)
    fun fixed(size: Int) = (size / fontScale).rsp
    val rtl = context.isRtl
    RemoteRow(
        modifier = RemoteModifier.fillMaxSize().clickable(open),
        horizontalArrangement = RemoteArrangement.spacedBy(
            11.rdp,
            if (rtl) RemoteAlignment.End else RemoteAlignment.Start,
        ),
        verticalAlignment = RemoteAlignment.CenterVertically,
    ) {
        if (!rtl) image()
        RemoteColumn(horizontalAlignment = if (rtl) RemoteAlignment.End else RemoteAlignment.Start) {
            if (summary.isEmpty) {
                context.getString(R.string.today_empty).lines().forEach {
                    RemoteText(it.rs, color = Color.White.rc, fontSize = fixed(14), fontWeight = RemoteFontWeight.Medium, maxLines = 1)
                }
            } else {
                RemoteText(context.getString(R.string.today).rs, color = scheme.onSurfaceVariant.rc, fontSize = fixed(12), maxLines = 1)
                RemoteText(
                    summary.totalText.rs,
                    color = scheme.onSurface.rc,
                    // Angka enam digit ke atas mengecil supaya tidak terpotong.
                    fontSize = fixed(if (summary.totalText.length > 8) 18 else if (summary.totalText.length > 6) 23 else 29),
                    fontWeight = RemoteFontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
        if (rtl) image()
    }
}

private const val PICTURE_DP = 40

private fun Context.picture(@DrawableRes id: Int, color: Color, circle: Color? = null): Bitmap {
    val side = (PICTURE_DP * resources.displayMetrics.density).toInt()
    val drawable = requireNotNull(getDrawable(id)).mutate()
    return createBitmap(side, side).applyCanvas {
        if (circle != null) {
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { this.color = circle.toArgb() }
            drawCircle(side / 2f, side / 2f, side / 2f, paint)
        }
        drawable.setTint(color.toArgb())
        drawable.setBounds(0, 0, side, side)
        drawable.draw(this)
    }
}
