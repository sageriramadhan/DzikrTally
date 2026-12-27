package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DzikirAlarm
import id.my.sageri.dzikrtally.domain.FREE_ID
import id.my.sageri.dzikrtally.domain.History
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.PlaceState
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.Reminder
import id.my.sageri.dzikrtally.domain.SchedulePlace
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TimePart
import id.my.sageri.dzikrtally.domain.nextDzikir
import id.my.sageri.dzikrtally.domain.nextReminder
import id.my.sageri.dzikrtally.domain.parseCities
import id.my.sageri.dzikrtally.domain.placeOf
import id.my.sageri.dzikrtally.domain.scheduleOf
import id.my.sageri.dzikrtally.domain.stepTime
import id.my.sageri.dzikrtally.domain.timeText
import id.my.sageri.dzikrtally.domain.withDzikir
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderTest {
    private val today = 10L
    private val fixed = DzikirAlarm(0, 1)
    private val afterAshar = DzikirAlarm(6_000, 9_000, PrayerTime.ASHAR, since = 5_000)
    private val cities = parseCities(File("src/main/assets/kota.csv").readText())
    private val jaksel = (cities.placeOf(Settings(city = "Jakarta Selatan")) as PlaceState.Ready).at
    private val on = Settings(reminder = true)

    private fun dzikir(now: String, settings: Settings = on, place: SchedulePlace? = jaksel) =
        nextDzikir(settings, place, ZonedDateTime.parse(now))

    private fun millis(text: String) = ZonedDateTime.parse(text).toInstant().toEpochMilli()

    private fun state(id: String, count: Int, vararg days: Pair<Long, Map<String, Int>>, reached: Boolean = false) =
        CounterState(id, count, reached, history = History(mapOf(*days)))

    private fun next(now: String, times: List<Int> = Settings.REMINDER_TIMES) =
        nextReminder(ZonedDateTime.parse(now), times)?.toString()

    @Test
    fun `belum dzikir hari ini diingatkan walau kemarin ada sesi yang belum tuntas`() {
        assertEquals(Reminder.NotYet(), Reminder.of(CounterState(), null, today, fixed))
        assertEquals(Reminder.NotYet(), Reminder.of(state("istigfar", 45, 9L to mapOf("istigfar" to 45)), 100, today, fixed))
    }

    @Test
    fun `sesi hari ini yang belum tuntas diingatkan untuk dilanjutkan`() {
        assertEquals(
            Reminder.Continue("istigfar", 45, 100),
            Reminder.of(state("istigfar", 45, today to mapOf("istigfar" to 45)), 100, today, fixed),
        )
    }

    @Test
    fun `sesi kemarin tidak diingatkan setelah dzikir lain dikerjakan hari ini`() =
        assertNull(Reminder.of(state("istigfar", 45, 9L to mapOf("istigfar" to 45), today to mapOf("tasbih" to 33)), 100, today, fixed))

    @Test
    fun `tidak mengingatkan jika tidak ada sisa sesi`() {
        val done = today to mapOf("istigfar" to 100, FREE_ID to 7)
        assertNull(Reminder.of(state("istigfar", 100, done, reached = true), 100, today, fixed))
        assertNull(Reminder.of(state("istigfar", 99, done, reached = true), 100, today, fixed))
        assertNull(Reminder.of(state("istigfar", 0, done), 100, today, fixed))
        assertNull(Reminder.of(state(FREE_ID, 7, done), null, today, fixed))
    }

    @Test
    fun `memilih jam terdekat dan berlanjut ke esok hari`() {
        assertEquals("2026-12-27T12:30+07:00", next("2026-12-27T08:00+07:00"))
        assertEquals("2026-12-27T18:30+07:00", next("2026-12-27T12:30+07:00"))
        assertEquals("2026-12-28T12:30+07:00", next("2026-12-27T18:30:01+07:00"))
        assertEquals("2027-01-01T05:00+07:00", next("2026-12-31T21:00+07:00", listOf(20 * 60, 5 * 60)))
        assertNull(next("2026-12-27T08:00+07:00", emptyList()))
    }

    @Test
    fun `jam mengikuti zona waktu pengguna, termasuk saat waktu musim panas berganti`() {
        assertEquals("2026-12-27T12:30+08:00[Asia/Makassar]", next("2026-12-27T09:00+08:00[Asia/Makassar]"))
        assertEquals("2026-03-29T12:30+02:00[Europe/Berlin]", next("2026-03-28T20:00+01:00[Europe/Berlin]"))
    }

    @Test
    fun `jam ditulis 24 jam sesuai bahasa`() {
        assertEquals("12.30", timeText(750, Language.ID))
        assertEquals("05:05", timeText(305, Language.EN))
        assertEquals("00:00", timeText(0, Language.AR))
    }

    @Test
    fun `mengubah jam dan menit tidak saling memengaruhi`() {
        assertEquals(13 * 60 + 30, stepTime(750, TimePart.HOUR, 1))
        assertEquals(23 * 60 + 5, stepTime(5, TimePart.HOUR, -1))
        assertEquals(5, stepTime(23 * 60 + 5, TimePart.HOUR, 1))
        assertEquals(12 * 60, stepTime(12 * 60 + 55, TimePart.MINUTE, 1))
        assertEquals(12 * 60 + 55, stepTime(12 * 60, TimePart.MINUTE, -1))
    }

    @Test
    fun `setelah sholat, hitungan sebelum waktunya masuk tidak dianggap cukup`() {
        val done = state("tasbih", 33, today to mapOf("tasbih" to 33), reached = true)
        assertEquals(Reminder.NotYet(PrayerTime.ASHAR), Reminder.of(done.copy(lastCountAt = 4_999), 33, today, afterAshar))
        assertNull(Reminder.of(done.copy(lastCountAt = 5_000), 33, today, afterAshar))
        assertNull("jam tetap diperiksa per hari", Reminder.of(done.copy(lastCountAt = 4_999), 33, today, fixed))
    }

    @Test
    fun `setelah sholat, sesi hari ini yang belum tuntas tetap ditawarkan`() {
        val open = state("istigfar", 45, today to mapOf("istigfar" to 45))
        assertEquals(Reminder.Continue("istigfar", 45, 100), Reminder.of(open.copy(lastCountAt = 8_000), 100, today, afterAshar))
        assertEquals("belum dzikir sejak pagi", Reminder.NotYet(), Reminder.of(CounterState(), null, today, afterAshar))
    }

    @Test
    fun `pengingat datang sesuai jeda setelah Dzuhur, Ashar, dan Maghrib`() {
        val times = scheduleOf(jaksel, ZonedDateTime.parse("2026-12-27T00:00:00+07:00")).times
        val midnight = millis("2026-12-27T00:00:00+07:00")
        var now = "2026-12-27T00:00:00+07:00"
        for (time in listOf(PrayerTime.DZUHUR, PrayerTime.ASHAR, PrayerTime.MAGHRIB)) {
            val alarm = dzikir(now)!!
            assertEquals(time, alarm.after)
            assertEquals(midnight + times.getValue(time) * 60_000L, alarm.since)
            assertEquals(alarm.since + 20 * 60_000L, alarm.at)
            now = Instant.ofEpochMilli(alarm.at).atOffset(ZoneOffset.ofHours(7)).toString()
        }
        val tomorrow = dzikir(now)!!
        assertEquals(PrayerTime.DZUHUR, tomorrow.after)
        assertTrue(tomorrow.at > millis("2026-12-28T00:00:00+07:00"))
    }

    @Test
    fun `alarm tetap terpasang selama jedanya belum habis`() {
        val alarm = dzikir("2026-12-27T00:00:00+07:00")!!
        val between = Instant.ofEpochMilli(alarm.since + 60_000).atOffset(ZoneOffset.ofHours(7)).toString()
        assertEquals(alarm, dzikir(between))
        assertEquals(alarm.at - 10 * 60_000L, dzikir(between, on.copy(dzikirDelay = 10))!!.at)
    }

    @Test
    fun `tidak berlaku lagi setelah waktu sholat berikutnya atau hari berganti`() {
        val alarm = dzikir("2026-12-27T00:00:00+07:00")!!
        val ashar = dzikir("2026-12-27T13:00:00+07:00")!!
        assertEquals(ashar.since, alarm.until)
        assertTrue(alarm.isDue(alarm.at))
        assertFalse(alarm.isDue(alarm.until))
        assertFalse(alarm.isDue(alarm.at - 1))
        val isya = dzikir("2026-12-27T19:00:00+07:00", on.copy(dzikirTimes = setOf(PrayerTime.ISYA)))!!
        assertEquals(millis("2026-12-28T00:00:00+07:00"), isya.until)
    }

    @Test
    fun `tanpa lokasi memakai jam tetap, dan pengingat yang mati tidak dipasang`() {
        val alarm = dzikir("2026-12-27T08:00:00+07:00", place = null)!!
        assertEquals(DzikirAlarm(millis("2026-12-27T12:30:00+07:00"), millis("2026-12-28T00:00:00+07:00")), alarm)
        assertNull(dzikir("2026-12-27T08:00:00+07:00", Settings()))
        assertNull(dzikir("2026-12-27T08:00:00+07:00", Settings(), place = null))
    }

    @Test
    fun `mematikan waktu terakhir mematikan pengingat dan mengembalikan bawaannya`() {
        val one = on.copy(dzikirTimes = setOf(PrayerTime.ISYA))
        assertEquals(setOf(PrayerTime.ISYA, PrayerTime.SUBUH), one.withDzikir(PrayerTime.SUBUH, true).dzikirTimes)
        assertEquals(Settings(), one.withDzikir(PrayerTime.ISYA, false))
    }

    @Test
    fun `pengingat mati secara bawaan`() = assertFalse(Settings().reminder)
}
