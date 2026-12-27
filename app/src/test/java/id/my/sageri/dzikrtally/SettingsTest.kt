package id.my.sageri.dzikrtally

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import id.my.sageri.dzikrtally.data.SettingsStore
import id.my.sageri.dzikrtally.domain.Accent
import id.my.sageri.dzikrtally.domain.Buzz
import id.my.sageri.dzikrtally.domain.CounterState
import id.my.sageri.dzikrtally.domain.DimLevel
import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.domain.Language
import id.my.sageri.dzikrtally.domain.PinchMode
import id.my.sageri.dzikrtally.domain.PinchSensitivity
import id.my.sageri.dzikrtally.domain.PrayerTime
import id.my.sageri.dzikrtally.domain.SavedLocation
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.domain.TextScale
import id.my.sageri.dzikrtally.domain.Vibration
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val catalog = DzikirCatalog.parse(File("../data/dzikir.json").readText())
    private val buzzes = mutableListOf<Buzz>()
    private var settings = Settings()

    private fun session(id: String, count: Int = 0) = DzikirSession(
        catalog, CounterState(id, count), settings = { settings }, today = { 20_000 }, save = {}, buzz = { buzzes += it },
    )

    private fun <T> withStore(block: suspend (SettingsStore) -> T): T = runBlocking {
        val job = Job()
        val file = File(folder.root, "settings.preferences_pb")
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        block(SettingsStore(store)).also { job.cancelAndJoin() }
    }

    @Test
    fun `kelipatan mengikuti pengaturan dan target tetap memakai getar target`() {
        settings = Settings(multiple = 11)
        val session = session("tasbih")
        repeat(33) { session.increment() }
        assertEquals(listOf(Buzz.MULTIPLE, Buzz.MULTIPLE, Buzz.TARGET), buzzes)
    }

    @Test
    fun `kelipatan yang diubah di tengah hitungan langsung berlaku`() {
        val session = session("bebas")
        repeat(8) { session.increment() }
        settings = Settings(multiple = 10)
        repeat(2) { session.increment() }
        assertEquals(listOf(Buzz.MULTIPLE), buzzes)
    }

    @Test
    fun `mengganti dzikir tidak bergetar`() {
        val session = session("tasbih", 5)
        session.select("tasbih")
        session.select("istigfar")
        session.startNext()
        session.startFromDetail("hasbalah")
        assertEquals(emptyList<Buzz>(), buzzes)
    }

    @Test
    fun `bahasa awal mengikuti jam dan yang belum didukung memakai Inggris`() {
        assertEquals(
            listOf(Language.ID, Language.ID, Language.MS, Language.AR, Language.EN, Language.EN),
            listOf("id", "in", "ms", "ar", "en", "ja").map(Language::of),
        )
        val fromWatch = Settings(language = Language.MS)
        assertEquals(fromWatch, withStore { it.load(fromWatch) })
    }

    @Test
    fun `kecerahan redup bawaan sama dengan versi 1_0 dan tingkatnya menaik`() {
        assertEquals(0.1f, Settings().dimLevel.brightness)
        val levels = DimLevel.entries.map { it.brightness }
        assertEquals(levels.sorted().distinct(), levels)
    }

    @Test
    fun `pinch mati secara bawaan`() = assertEquals(PinchMode.OFF, Settings().pinch)

    @Test
    fun `berkas kosong memberi nilai bawaan`() {
        assertEquals(Settings(), withStore { it.load() })
    }

    @Test
    fun `pengaturan bertahan setelah dibuka ulang`() {
        val changed = Settings(
            Language.AR, true, Vibration.STRONG, 40, false, 30, 10_000, DimLevel.HIGH, Accent.GOLD, TextScale.LARGE, TextScale.SMALL, TextScale.LARGE,
            PinchMode.DOUBLE, PinchSensitivity.HIGH, Vibration.LIGHT, true, listOf(5 * 60, 23 * 60 + 59), true,
            SavedLocation(-6.25, 106.80, 1_766_800_000_000, 420), "Jakarta Selatan", 5_000L, true, setOf(PrayerTime.SUBUH, PrayerTime.ISYA),
            setOf(PrayerTime.ISYA), 30,
        )
        withStore { it.save(changed) }
        assertEquals(changed, withStore { it.load() })
        withStore { it.save(changed.copy(location = null, city = null)) }
        assertEquals(changed.copy(location = null, city = null), withStore { it.load() })
    }

    @Test
    fun `nilai tidak dikenal kembali ke bawaan`() = runBlocking {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) {
            File(folder.root, "rusak.preferences_pb")
        }
        store.edit {
            it[stringPreferencesKey("accent")] = "MERAH"
            it[intPreferencesKey("multiple")] = 0
            it[intPreferencesKey("idle_seconds")] = 5
            it[intPreferencesKey("dim_ms")] = 0
            it[stringPreferencesKey("dim_level")] = "GELAP"
            it[stringPreferencesKey("reminder_times")] = "750,1440"
            it[stringPreferencesKey("location")] = "-6.25,206.80,0,420"
            it[stringPreferencesKey("prayer_alert_times")] = "TERBIT,SUNRISE"
            it[intPreferencesKey("dzikir_delay")] = 15
        }
        assertEquals(Settings(), SettingsStore(store).load())
        job.cancelAndJoin()
    }
}
