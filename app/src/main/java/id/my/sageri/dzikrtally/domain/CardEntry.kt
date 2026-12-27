package id.my.sageri.dzikrtally.domain

import java.time.Instant
import java.time.ZoneOffset

/** Sholat berikutnya di kartu. [minutes] jamnya sejak 00.00 di zona kotanya, dan [at] waktu Unix dalam ms. */
data class NextPrayer(val time: PrayerTime, val minutes: Int, val at: Long)

/** Isi kartu dari [from] sampai [until], waktu Unix dalam ms. [next] null jika lokasinya belum ada. */
data class CardEntry(val from: Long, val until: Long, val tomorrow: Boolean, val next: NextPrayer?)

/**
 * Potongan isi kartu dari [now] sampai [end], berganti di [midnight] dan di tiap waktu sholat. Jam menukarnya
 * sendiri, jadi aplikasi tidak perlu dijalankan.
 */
fun cardEntries(at: SchedulePlace?, now: Long, midnight: Long, end: Long): List<CardEntry> = buildList {
    var from = now
    while (from < end) {
        val next = at?.let {
            val (time, start) = nextPrayer(Instant.ofEpochMilli(from).atZone(ZoneOffset.ofHours(it.city.zone)), it.place)
            NextPrayer(time, start.hour * 60 + start.minute, start.toInstant().toEpochMilli())
        }
        val until = listOfNotNull(if (from < midnight) midnight else end, next?.at).min()
        add(CardEntry(from, until, tomorrow = from >= midnight, next))
        from = until
    }
}
