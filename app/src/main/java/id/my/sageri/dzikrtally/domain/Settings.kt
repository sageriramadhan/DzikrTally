package id.my.sageri.dzikrtally.domain

enum class Vibration { OFF, LIGHT, MEDIUM, STRONG }

enum class Accent { EMERALD, BLUE, PURPLE, GOLD, WHITE }

/** [HIDDEN] hanya menyembunyikan teks di layar penghitung. */
enum class TextScale { SMALL, MEDIUM, LARGE, HIDDEN }

/** Kecerahan jendela di mode redup, dari 0 sampai 1. */
enum class DimLevel(val brightness: Float) { LOWEST(0.1f), LOW(0.25f), MEDIUM(0.35f), HIGH(0.5f) }

/** Angka tetap 0-9 di semua bahasa, sama seperti di penghitung. */
enum class Language(val tag: String, val nativeName: String) {
    ID("id", "Bahasa Indonesia"),
    EN("en", "English"),
    MS("ms", "Bahasa Melayu"),
    AR("ar-u-nu-latn", "العربية");

    /** Latin dan arti disembunyikan di bahasa Arab. */
    val showsReading get() = this != AR

    companion object {
        /** [code] dari sistem jam. Kode lama "in" sama dengan "id". */
        fun of(code: String) = when (code) {
            "id", "in" -> ID
            "ms" -> MS
            "ar" -> AR
            else -> EN
        }
    }
}

data class Settings(
    val language: Language = Language.ID,
    /** Sambutan sudah selesai dan tidak ditampilkan lagi. */
    val welcomed: Boolean = false,
    val vibration: Vibration = Vibration.MEDIUM,
    /** Getar di setiap kelipatan angka ini. */
    val multiple: Int = 33,
    /** Nama dzikir baru tampil sebentar, tanpa getaran. */
    val changeCue: Boolean = true,
    val idleSeconds: Int = 60,
    /** Waktu dari hitungan terakhir sampai mode redup. */
    val dimMs: Int = 1_500,
    /** Bawaan 10%, sama dengan versi 1.0. */
    val dimLevel: DimLevel = DimLevel.LOWEST,
    val accent: Accent = Accent.EMERALD,
    val arabicSize: TextScale = TextScale.MEDIUM,
    val latinSize: TextScale = TextScale.MEDIUM,
    val meaningSize: TextScale = TextScale.MEDIUM,
    /** Mati secara bawaan karena berisiko salah hitung. */
    val pinch: PinchMode = PinchMode.OFF,
    val pinchSensitivity: PinchSensitivity = PinchSensitivity.MEDIUM,
    /** Denyut setiap pinch terhitung. Terpisah dari [vibration]. */
    val pinchVibration: Vibration = Vibration.MEDIUM,
    /** Mati sampai pengguna menyetujuinya. */
    val reminder: Boolean = false,
    /** Menit sejak 00.00 waktu jam. Hanya dipakai selama lokasi atau kota belum ada. */
    val reminderTimes: List<Int> = REMINDER_TIMES,
    /** Pertanyaan pengingat sudah dijawab dan tidak ditampilkan lagi. */
    val reminderAsked: Boolean = false,
    /** Lokasi terakhir untuk jadwal sholat. Hanya satu yang disimpan, tanpa riwayat. */
    val location: SavedLocation? = null,
    /** Nama kota yang dipilih sendiri. Didahulukan dari [location] sampai lokasi diperbarui. */
    val city: String? = null,
    /** Kapan pencarian otomatis terakhir gagal, atau 0. */
    val locationFailedAt: Long = 0,
    /** Pengingat waktu sholat. Mati sampai pengguna menyalakannya. */
    val prayerAlert: Boolean = false,
    val prayerAlertTimes: Set<PrayerTime> = PRAYERS,
    /** Pengingat dzikir datang [dzikirDelay] menit setelah waktu sholat ini masuk. */
    val dzikirTimes: Set<PrayerTime> = DZIKIR_TIMES,
    val dzikirDelay: Int = 20,
) {
    fun vibrationOf(buzz: Buzz) = if (buzz == Buzz.PINCH) pinchVibration else vibration

    companion object {
        /** 12.30 dan 18.30. */
        val REMINDER_TIMES = listOf(12 * 60 + 30, 18 * 60 + 30)
        val DZIKIR_TIMES = setOf(PrayerTime.DZUHUR, PrayerTime.ASHAR, PrayerTime.MAGHRIB)

        /** Supaya jam tidak bergetar saat pengguna masih sholat. */
        val DZIKIR_DELAYS = listOf(10, 20, 30)
        val MINUTES_OF_DAY = 0 until 24 * 60
        val MULTIPLES = listOf(11, 33, 99, 100)
        val MULTIPLE_RANGE = 1..999
        val IDLE_SECONDS = listOf(30, 60)
        val DIM_CHOICES_MS = listOf(1_500, 2_500, 4_000, 6_000, 10_000)
    }
}
