package id.my.sageri.dzikrtally.glance

import android.content.ComponentName
import android.content.Context
import android.graphics.Color
import androidx.annotation.OptIn
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ActionBuilders.launchAction
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_MEDIUM
import androidx.wear.protolayout.LayoutElementBuilders.FONT_WEIGHT_NORMAL
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_LEFT
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_RIGHT
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.TEXT_ALIGN_END
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_BOTTOM
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_TOP
import androidx.wear.protolayout.ProtoLayoutScope
import androidx.wear.protolayout.TimelineBuilders.TimeInterval
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.protolayout.expression.ProtoLayoutExperimental
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.basicImage
import androidx.wear.protolayout.layout.basicText
import androidx.wear.protolayout.layout.box
import androidx.wear.protolayout.layout.column
import androidx.wear.protolayout.layout.fontStyle
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.layout.row
import androidx.wear.protolayout.layout.spacer
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.background
import androidx.wear.protolayout.modifiers.clickable
import androidx.wear.protolayout.modifiers.clip
import androidx.wear.protolayout.modifiers.contentDescription
import androidx.wear.protolayout.modifiers.padding
import androidx.wear.protolayout.types.LayoutColor
import androidx.wear.protolayout.types.argb
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.Material3TileService
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tile
import id.my.sageri.dzikrtally.MainActivity
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.TodaySummary
import id.my.sageri.dzikrtally.domain.WEEK_DAYS
import id.my.sageri.dzikrtally.ui.theme.schemeOf

/** Kartu bulat satu layar penuh: total dzikir hari ini dan grafik tujuh hari. Ketukan membuka penghitung. */
class TodayTileService : Material3TileService(allowDynamicTheme = false) {

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): Tile {
        val (today, tomorrow) = summaries()
        val context = localized(today.language)
        fun entry(summary: TodaySummary) = TimelineEntry.Builder().setLayout(
            Layout.fromLayoutElement(TodayTile(protoLayoutScope, requestParams.deviceConfiguration, context, isRtl, summary).content()),
        )
        // Jam menukar sendiri ke isi besok tepat pukul 00.00, tanpa menjalankan aplikasi.
        val untilMidnight = TimeInterval.Builder().setEndMillis(startOfDayMillis(tomorrow.day)).build()
        return tile(
            Timeline.Builder()
                .addTimelineEntry(entry(today).setValidity(untilMidnight).build())
                .addTimelineEntry(entry(tomorrow).build())
                .build(),
        )
    }
}

/** Ukuran memakai kanvas 432 seperti layar lain, lalu mengikuti lebar jam. */
@OptIn(ProtoLayoutExperimental::class)
private class TodayTile(
    private val scope: ProtoLayoutScope,
    private val device: DeviceParameters,
    private val context: Context,
    /** Jam berbahasa Arab membalik urutan baris sendiri. */
    private val deviceRtl: Boolean,
    private val summary: TodaySummary,
) {
    private val scheme = schemeOf(summary.accent)
    private val accent = scheme.primary.toArgb().argb
    private val rtl = context.isRtl

    fun content(): LayoutElement = box(
        side(picture(), start = true, margin = 36, top = 108),
        // Baris huruf Arab lebih tinggi, jadi dimulai lebih atas supaya tidak menyentuh grafik.
        if (summary.isEmpty) side(message(), start = false, margin = 62, top = if (rtl) 110 else 122)
        else side(count(), start = false, margin = 62, top = if (rtl) 62 else 78),
        chart(),
        width = expand(),
        height = expand(),
        modifier = LayoutModifier
            .background(Color.BLACK.argb)
            .clickable(launchAction(ComponentName(context, MainActivity::class.java)), id = "open")
            .contentDescription(context.spoken(summary)),
    )

    /** Tepi kiri dan kanan ditentukan bahasa aplikasi, bukan bahasa jam, jadi tidak memakai start dan end. */
    private fun side(element: LayoutElement, start: Boolean, margin: Int, top: Int): LayoutElement {
        val left = start != rtl
        return box(
            element,
            width = expand(),
            height = expand(),
            horizontalAlignment = if (left) HORIZONTAL_ALIGN_LEFT else HORIZONTAL_ALIGN_RIGHT,
            verticalAlignment = VERTICAL_ALIGN_TOP,
            modifier = LayoutModifier.padding(
                start = if (left) size(margin) else 0f,
                top = size(top),
                end = if (left) 0f else size(margin),
                bottom = 0f,
                rtlAware = false,
            ),
        )
    }

    private fun chart(): LayoutElement {
        val letters = context.getString(R.string.weekday_letters)
        val heights = summary.barHeights
        val bars = summary.weekdays.mapIndexed { index, weekday ->
            bar(heights[index], letters[weekday].toString(), today = index == WEEK_DAYS - 1)
        }
        val ordered = if (rtl != deviceRtl) bars.reversed() else bars
        return box(
            row(
                *ordered.flatMap { listOf(space(BAR_GAP), it) }.drop(1).toTypedArray(),
                verticalAlignment = VERTICAL_ALIGN_BOTTOM,
            ),
            width = expand(),
            height = expand(),
            horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
            verticalAlignment = VERTICAL_ALIGN_BOTTOM,
            modifier = LayoutModifier.padding(start = 0f, top = 0f, end = 0f, bottom = size(68), rtlAware = false),
        )
    }

    private fun bar(height: Int, letter: String, today: Boolean): LayoutElement = column(
        if (today && summary.isEmpty) image(R.drawable.ic_day_open, accent, BAR_WIDTH)
        else box(
            width = dp(size(BAR_WIDTH)),
            height = dp(size(height)),
            modifier = LayoutModifier.background(if (today) accent else PAST_BAR.argb).clip(size(minOf(BAR_WIDTH, height)) / 2),
        ),
        space(4),
        text(letter, 22, if (today) accent else scheme.onSurfaceVariant.toArgb().argb, lineHeight = 24),
        width = dp(size(BAR_WIDTH)),
        horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
    )

    private fun space(px: Int) = spacer(width = dp(size(px)), height = dp(size(px)))

    private fun picture(): LayoutElement {
        val side = dp(size(108))
        if (summary.isEmpty) return image(R.drawable.ic_sayu, accent)
        return box(
            image(R.drawable.ic_dzal, scheme.surfaceContainer.toArgb().argb),
            width = side,
            height = side,
            horizontalAlignment = HORIZONTAL_ALIGN_CENTER,
            verticalAlignment = VERTICAL_ALIGN_CENTER,
            modifier = LayoutModifier.background(accent).clip(size(54)),
        )
    }

    private fun image(resource: Int, color: LayoutColor, side: Int = 108) = scope.basicImage(
        resource = imageResource(androidImageResource(resource)),
        width = dp(size(side)),
        height = dp(size(side)),
        tintColor = color,
    )

    private fun count(): LayoutElement {
        val digits = summary.totalText
        val numberSize = if (digits.length > 7) 44 else if (digits.length > 5) 58 else if (digits.length > 3) 72 else 94
        return column(
            text(context.getString(R.string.today), 26, scheme.onSurfaceVariant.toArgb().argb, lineHeight = 31),
            box(
                text(digits, numberSize, scheme.onSurface.toArgb().argb, FONT_WEIGHT_MEDIUM, lineHeight = numberSize),
                height = dp(size(94)),
                verticalAlignment = VERTICAL_ALIGN_CENTER,
            ),
            text(context.getString(R.string.today_caption), 23, Color.WHITE.argb, lineHeight = 28),
            horizontalAlignment = if (rtl) HORIZONTAL_ALIGN_LEFT else HORIZONTAL_ALIGN_RIGHT,
        )
    }

    private fun message() = text(context.getString(R.string.today_empty), 32, Color.WHITE.argb, FONT_WEIGHT_MEDIUM, lines = 2, lineHeight = 40)

    private fun text(
        text: String,
        size: Int,
        color: LayoutColor,
        weight: Int = FONT_WEIGHT_NORMAL,
        lines: Int = 1,
        lineHeight: Int,
    ): LayoutElement {
        // Ruangnya tetap, jadi huruf tidak ikut membesar bersama pengaturan huruf jam.
        val scale = device.fontScale.coerceAtLeast(0.5f)
        return basicText(
            text.layoutString,
            fontStyle(size = size(size) / scale, color = color, weight = weight),
            maxLines = lines,
            alignment = TEXT_ALIGN_END,
            lineHeight = size(lineHeight) / scale,
        )
    }

    private fun size(px: Int) = px * device.screenWidthDp / 432f

    private companion object {
        const val BAR_WIDTH = 26
        const val BAR_GAP = 17
        const val PAST_BAR = 0x40FFFFFF
    }
}
