package id.my.sageri.dzikrtally.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Buzz { MULTIPLE, TARGET, ASK, PINCH }

data class CounterState(
    val activeId: String = FREE_ID,
    val count: Int = 0,
    /** Target sudah ditandai dan tidak ditandai lagi sampai hitungan kembali ke 0. */
    val targetReached: Boolean = false,
    /** Hanya target yang diubah pengguna. */
    val customTargets: Map<String, Int> = emptyMap(),
    val history: History = History(),
    /** Waktu Unix hitungan terakhir dalam ms, atau 0. */
    val lastCountAt: Long = 0,
)

/**
 * Aturan hitungan, tanpa ketergantungan pada Android.
 * [save] dipanggil setiap kali keadaan berubah. [today] adalah tanggal di jam sebagai epoch day.
 */
class DzikirSession(
    val catalog: DzikirCatalog,
    initial: CounterState,
    val settings: () -> Settings = { Settings() },
    val today: () -> Long,
    private val now: () -> Long = { 0 },
    private val save: (CounterState) -> Unit,
    private val buzz: (Buzz) -> Unit,
) {
    private val _state = MutableStateFlow(
        if (initial.activeId in catalog.order) initial
        else CounterState(customTargets = initial.customTargets, history = initial.history, lastCountAt = initial.lastCountAt),
    )
    val state: StateFlow<CounterState> = _state.asStateFlow()

    init {
        val state = _state.value
        update(state.copy(history = state.history.prune(today())))
    }

    /** Null untuk dzikir bebas. */
    fun target(id: String, state: CounterState = _state.value): Int? =
        catalog.find(id)?.let { state.customTargets[id] ?: it.defaultTarget }

    /** True jika hitungan ini mencapai target. */
    fun increment(): Boolean {
        val old = _state.value
        val count = old.count + 1
        val hitsTarget = !old.targetReached && count == target(old.activeId)
        val day = today()
        update(
            old.copy(
                count = count,
                targetReached = old.targetReached || hitsTarget,
                history = old.history.add(day, old.activeId).prune(day),
                lastCountAt = now(),
            ),
        )
        when {
            hitsTarget -> buzz(Buzz.TARGET)
            count % settings().multiple == 0 -> buzz(Buzz.MULTIPLE)
        }
        return hitsTarget
    }

    fun decrement() {
        val old = _state.value
        if (old.count == 0) return
        val count = old.count - 1
        update(
            old.copy(
                count = count,
                targetReached = old.targetReached && count > 0,
                history = old.history.subtract(today(), old.activeId),
            ),
        )
    }

    /** Tidak mengubah riwayat. */
    fun reset() = update(_state.value.copy(count = 0, targetReached = false))

    /** Dzikir yang sedang aktif dilanjutkan, yang lain mulai dari 0. */
    fun select(id: String) {
        if (id != _state.value.activeId) startFromZero(id)
    }

    /** Setelah dzikir terakhir kembali ke yang pertama. Dzikir bebas tidak ikut urutan. */
    fun nextId(): String {
        val items = catalog.items
        return items[(items.indexOfFirst { it.id == _state.value.activeId } + 1) % items.size].id
    }

    fun startNext() = startFromZero(nextId())

    /** Tombol Mulai di Detail: dilanjutkan hanya jika aktif dan masih di bawah target. */
    fun startFromDetail(id: String) {
        val current = _state.value
        val target = target(id)
        if (id != current.activeId || target == null || current.count >= target) startFromZero(id)
    }

    fun setTarget(id: String, value: Int) {
        if (catalog.find(id) == null) return
        val old = _state.value
        val target = value.coerceIn(TARGET_RANGE)
        if (target == target(id)) return
        update(
            old.copy(
                customTargets = old.customTargets + (id to target),
                targetReached = if (id == old.activeId) old.count >= target else old.targetReached,
            ),
        )
    }

    private fun startFromZero(id: String) {
        require(id in catalog.order) { "Dzikir tidak dikenal: $id" }
        update(_state.value.copy(activeId = id, count = 0, targetReached = false))
    }

    private fun update(new: CounterState) {
        if (new == _state.value) return
        _state.value = new
        save(new)
    }
}
