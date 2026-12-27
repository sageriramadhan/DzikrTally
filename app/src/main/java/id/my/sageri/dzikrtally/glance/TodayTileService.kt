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
import androidx.wear.protolayout.TypeBuilders.StringLayoutConstraint
import androidx.wear.protolayout.expression.AnimationParameterBuilders.AnimationParameters
import androidx.wear.protolayout.expression.AnimationParameterBuilders.AnimationSpec
import androidx.wear.protolayout.expression.AnimationParameterBuilders.Easing
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicFloat
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInstant
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInt32
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicString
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
import androidx.wear.protolayout.modifiers.opacity
import androidx.wear.protolayout.modifiers.padding
import androidx.wear.protolayout.modifiers.translateX
import androidx.wear.protolayout.types.LayoutColor
import androidx.wear.protolayout.types.LayoutString
import androidx.wear.protolayout.types.argb
import androidx.wear.protolayout.types.layoutString
import androidx.wear.tiles.Material3TileService
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tile
import id.my.sageri.dzikrtally.MainActivity
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.NextPrayer
import id.my.sageri.dzikrtally.domain.TodaySummary
import id.my.sageri.dzikrtally.domain.WEEK_DAYS
import id.my.sageri.dzikrtally.domain.cardEntries
import id.my.sageri.dzikrtally.domain.timeText
import id.my.sageri.dzikrtally.ui.label
import id.my.sageri.dzikrtally.ui.theme.schemeOf
import java.time.Instant

/** Kartu bulat satu layar penuh: dzikir hari ini bergantian dengan sholat berikutnya, dan grafik tujuh hari. Ketukan membuka penghitung. */
class TodayTileService : Material3TileService(allowDynamicTheme = false) {

    override suspend fun MaterialScope.tileResponse(requestParams: TileRequest): Tile {
        val (today, tomorrow) = summaries()
        val context = localized(today.language)
        fun entry(summary: TodaySummary, next: NextPrayer?) = TimelineEntry.Builder().setLayout(
            Layout.fromLayoutElement(TodayTile(protoLayoutScope, requestParams.deviceConfiguration, context, isRtl, summary, next).content()),
        )
        // Jam menukar sendiri isinya tepat pukul 00.00 dan di tiap waktu sholat, tanpa menjalankan aplikasi.
        val end = startOfDayMillis(tomorrow.day + 1)
        val timeline = Timeline.Builder()
        for (part in cardEntries(cardPlace(), System.currentTimeMillis(), startOfDayMillis(tomorrow.day), end)) {
            val validity = TimeInterval.Builder().setStartMillis(part.from).setEndMillis(part.until).build()
            timeline.addTimelineEntry(entry(if (part.tomorrow) tomorrow else today, part.next).setValidity(validity).build())
        }
        // Dipakai jika isinya terlambat diminta ulang, jadi tidak pernah menampilkan waktu sholat yang sudah lewat.
        return tile(timeline.addTimelineEntry(entry(tomorrow, null).build()).build())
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
    /** Null berarti kartu tidak beranimasi dan hanya berisi dzikir. */
    private val next: NextPrayer?,
) {
    private val scheme = schemeOf(summary.accent)
    private val accent = scheme.primary.toArgb().argb
    private val rtl = context.isRtl

    fun content(): LayoutElement = box(
        *listOfNotNull(dzikirFace(), next?.let(::prayerFace), chart()).toTypedArray(),
        width = expand(),
        height = expand(),
        modifier = LayoutModifier
            .background(Color.BLACK.argb)
            .clickable(launchAction(ComponentName(context, MainActivity::class.java)), id = "open")
            .contentDescription(context.spoken(summary, next)),
    )

    // Baris huruf Arab lebih tinggi, jadi dimulai lebih atas supaya tidak menyentuh grafik.
    private fun dzikirFace() = face(
        shownFirst = true,
        side(picture(), start = true, margin = 36, top = 108),
        if (summary.isEmpty) side(message(), start = false, margin = 62, top = if (rtl) 110 else 122)
        else side(count(), start = false, margin = 62, top = if (rtl) 62 else 78),
    )

    private fun prayerFace(next: NextPrayer) = face(
        shownFirst = false,
        side(badge(R.drawable.ic_prayer, 68), start = true, margin = 36, top = 108),
        side(prayer(next), start = false, margin = 62, top = if (rtl) 62 else 78),
    )

    /**
     * Dua muka bergantian tiap [FACE_SECONDS] detik: yang lama keluar ke satu sisi, yang baru masuk dari sisi lain.
     * Selagi tidak terlihat, muka itu dipindah ke sisi masuknya. Jam yang tidak mendukungnya hanya menampilkan dzikir.
     */
    private fun face(shownFirst: Boolean, vararg elements: LayoutElement): LayoutElement {
        if (next == null) return box(*elements, width = expand(), height = expand())
        val epoch = DynamicInstant.withSecondsPrecision(Instant.EPOCH)
        val second = epoch.durationUntil(DynamicInstant.platformTimeWithSecondsPrecision()).toIntSeconds()
            .plus(if (shownFirst) 0 else FACE_SECONDS).rem(2 * FACE_SECONDS)
        val outside = size(SLIDE) * if (rtl) -1 else 1
        val shown = second.lt(FACE_SECONDS)
        val x = DynamicFloat.onCondition(shown).use(0f).elseUse(
            DynamicFloat.onCondition(second.lt(FACE_SECONDS + 2)).use(-outside).elseUse(outside),
        )
        val opacity = DynamicFloat.onCondition(shown).use(1f).elseUse(0f)
        return box(
            *elements,
            width = expand(),
            height = expand(),
            modifier = LayoutModifier
                .opacity(if (shownFirst) 1f else 0f, opacity.animate(lasting(350)))
                .translateX(0f, x.animate(lasting(500))),
        )
    }

    private fun lasting(ms: Long) = AnimationSpec.Builder()
        .setAnimationParameters(AnimationParameters.Builder().setDurationMillis(ms).setEasing(Easing.cubicBezier(0.2f, 0f, 0f, 1f)).build())
        .build()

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
        if (summary.isEmpty) return image(R.drawable.ic_sayu, accent)
        return badge(R.drawable.ic_dzal, 108)
    }

    private fun badge(resource: Int, iconSize: Int): LayoutElement {
        val side = dp(size(108))
        return box(
            image(resource, scheme.surfaceContainer.toArgb().argb, iconSize),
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

    private fun prayer(next: NextPrayer): LayoutElement = column(
        text(context.getString(next.time.label), 28, accent, FONT_WEIGHT_MEDIUM, lineHeight = 31),
        box(
            text(timeText(next.minutes, summary.language), 80, scheme.onSurface.toArgb().argb, FONT_WEIGHT_MEDIUM, lineHeight = 80),
            height = dp(size(94)),
            verticalAlignment = VERTICAL_ALIGN_CENTER,
        ),
        text(timeLeft(next.at), 23, Color.WHITE.argb, lineHeight = 28),
        horizontalAlignment = if (rtl) HORIZONTAL_ALIGN_LEFT else HORIZONTAL_ALIGN_RIGHT,
    )

    /** Dihitung jam setiap menit. Dibulatkan ke atas, sama seperti di layar Jadwal sholat. */
    private fun timeLeft(at: Long): LayoutString {
        val left = DynamicInstant.platformTimeWithSecondsPrecision()
            .durationUntil(DynamicInstant.withSecondsPrecision(Instant.ofEpochMilli(at + 59_000)))
        val hours = left.toIntHours()
        val minutes = left.minutesPart
        val value = DynamicString.onCondition(hours.eq(0)).use(fill(R.string.prayer_in_minutes, minutes)).elseUse(
            DynamicString.onCondition(minutes.eq(0)).use(fill(R.string.prayer_in_hours, hours))
                .elseUse(fill(R.string.prayer_in_both, hours, minutes)),
        )
        val longest = context.getString(R.string.prayer_in_both, 20, 58)
        return LayoutString(longest, value, StringLayoutConstraint.Builder(longest).setAlignment(TEXT_ALIGN_END).build())
    }

    /** Mengisi %1$d dan %2$d dengan angka yang dihitung jam. */
    private fun fill(template: Int, vararg values: DynamicInt32): DynamicString {
        var result = DynamicString.constant("")
        var rest = context.getString(template)
        while (true) {
            val found = Regex("%(\\d)\\\$d").find(rest) ?: return result.concat(DynamicString.constant(rest))
            result = result.concat(DynamicString.constant(rest.substring(0, found.range.first)))
                .concat(values[found.groupValues[1].toInt() - 1].format())
            rest = rest.substring(found.range.last + 1)
        }
    }

    private fun message() = text(context.getString(R.string.today_empty), 32, Color.WHITE.argb, FONT_WEIGHT_MEDIUM, lines = 2, lineHeight = 40)

    private fun text(
        text: LayoutString,
        size: Int,
        color: LayoutColor,
        weight: Int = FONT_WEIGHT_NORMAL,
        lines: Int = 1,
        lineHeight: Int,
    ): LayoutElement {
        // Ruangnya tetap, jadi huruf tidak ikut membesar bersama pengaturan huruf jam.
        val scale = device.fontScale.coerceAtLeast(0.5f)
        return basicText(
            text,
            fontStyle(size = size(size) / scale, color = color, weight = weight),
            maxLines = lines,
            alignment = TEXT_ALIGN_END,
            lineHeight = size(lineHeight) / scale,
        )
    }

    private fun text(text: String, size: Int, color: LayoutColor, weight: Int = FONT_WEIGHT_NORMAL, lines: Int = 1, lineHeight: Int) =
        text(text.layoutString, size, color, weight, lines, lineHeight)

    private fun size(px: Int) = px * device.screenWidthDp / 432f

    private companion object {
        const val FACE_SECONDS = 5
        const val SLIDE = 70
        const val BAR_WIDTH = 26
        const val BAR_GAP = 17
        const val PAST_BAR = 0x40FFFFFF
    }
}
