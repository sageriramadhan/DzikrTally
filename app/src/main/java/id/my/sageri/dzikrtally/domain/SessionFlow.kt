package id.my.sageri.dzikrtally.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

sealed interface Phase {
    data object Counting : Phase
    data object Dim : Phase
    data object TargetReached : Phase

    /** "Masih ingin berdzikir?" */
    data class Asking(val secondsLeft: Int) : Phase

    /** Dibuka lagi di tengah sesi: Lanjutkan atau Mulai baru. */
    data object Resuming : Phase

    /** Aplikasi harus ditutup. */
    data object Closed : Phase
}

data class FlowState(
    val phase: Phase = Phase.Counting,
    /** Sesi dimulai pada hitungan pertama. Layar dijaga menyala hanya selama sesi. */
    val active: Boolean = false,
    /** Arti dan bacaan panjang sedang bergantian. */
    val alternating: Boolean = false,
)

/**
 * Aturan sesi dan batas waktunya, tanpa ketergantungan pada Android.
 * Pemanggil menunggu sampai [nextDeadline], lalu memanggil [tick].
 */
class SessionFlow(
    val session: DzikirSession,
    private val now: () -> Long,
    private val buzz: (Buzz) -> Unit,
) {
    private val _state = MutableStateFlow(FlowState())
    val state: StateFlow<FlowState> = _state.asStateFlow()

    private var opened = false
    private val counterShown = MutableStateFlow(true)
    private val counterVisible get() = counterShown.value
    private var lastActivity = 0L
    private var leftAt = 0L
    private var targetShownAt = 0L
    private var askDeadline = 0L

    /** true selama pinch punya arti di layar yang tampil. Di luar itu sensor dimatikan. */
    val acceptsPinch: Flow<Boolean> = combine(_state, counterShown) { state, shown -> acceptsPinch(state.phase, shown) }
        .distinctUntilChanged()

    private val phase get() = _state.value.phase
    private val idleLimitMs get() = session.settings().idleSeconds * 1_000L

    // Daur hidup aplikasi

    fun onStart() {
        val mustAsk = !opened || phase == Phase.Closed || phase is Phase.Asking ||
            (_state.value.active && now() - leftAt > idleLimitMs)
        opened = true
        when {
            mustAsk -> _state.value = FlowState(
                if (session.state.value.count > 0) Phase.Resuming else Phase.Counting,
            )
            phase == Phase.Dim || phase == Phase.Counting -> brighten()
            else -> touch()
        }
    }

    fun onStop() {
        leftAt = now()
    }

    fun setCounterVisible(visible: Boolean) {
        if (visible == counterVisible) return
        counterShown.value = visible
        touch()
        if (!visible) update { copy(alternating = false) }
    }

    /** Sentuhan atau bezel di Daftar dan Detail. Di layar lain, aksinya sendiri yang dihitung. */
    fun onUserInteraction() {
        if (!counterVisible && phase == Phase.Counting) touch()
    }

    // Penghitung dan mode redup

    fun increment() {
        if (phase != Phase.Counting && phase != Phase.Dim) return
        touch()
        if (session.increment()) {
            targetShownAt = now()
            _state.value = FlowState(Phase.TargetReached, active = true)
        } else {
            update { copy(active = true) }
        }
    }

    /** Menghitung tanpa menerangkan layar, atau menjawab Ya tanpa menambah hitungan. */
    fun pinch() {
        if (!acceptsPinch(phase, counterVisible)) return
        // Didahulukan, supaya getar kelipatan atau target pada hitungan yang sama menggantikannya.
        buzz(Buzz.PINCH)
        if (phase is Phase.Asking) answerYes() else increment()
    }

    private fun acceptsPinch(phase: Phase, shown: Boolean) =
        phase is Phase.Asking || shown && (phase == Phase.Counting || phase == Phase.Dim)

    fun decrement() {
        touch()
        session.decrement()
    }

    fun reset() {
        session.reset()
        endSession()
    }

    fun toggleMeaning() {
        touch()
        update { copy(alternating = !alternating) }
    }

    fun wake() {
        if (phase == Phase.Dim) brighten()
    }

    // Daftar dan Detail

    fun select(id: String) = keepSessionIfSameCount { session.select(id) }

    fun startFromDetail(id: String) = keepSessionIfSameCount { session.startFromDetail(id) }

    // Target tercapai

    fun goNext() = answerTarget { session.startNext() }

    fun repeatDzikir() = answerTarget { session.reset() }

    fun keepCounting() = answerTarget { }

    // Pertanyaan sesi

    fun answerYes() {
        if (phase is Phase.Asking) brighten()
    }

    fun answerNo() {
        if (phase is Phase.Asking) _state.value = FlowState(Phase.Closed)
    }

    fun resume() {
        if (phase != Phase.Resuming) return
        touch()
        _state.value = FlowState(Phase.Counting, active = true)
    }

    fun startOver() {
        if (phase != Phase.Resuming) return
        reset()
    }

    // Waktu

    /** Null jika tidak ada yang perlu ditunggu. */
    fun nextDeadline(): Long? {
        val current = _state.value
        val phase = current.phase
        return when {
            phase is Phase.Asking -> askDeadline - (phase.secondsLeft - 1) * 1_000L
            !current.active -> null
            phase == Phase.Counting && counterVisible -> minOf(dimAt(current), idleAt())
            else -> idleAt()
        }
    }

    fun tick() {
        val current = _state.value
        val time = now()
        when {
            current.phase is Phase.Asking -> {
                val left = ((askDeadline - time + 999) / 1_000).toInt()
                if (left <= 0) answerNo() else update { copy(phase = Phase.Asking(left)) }
            }
            !current.active -> Unit
            time >= idleAt() -> {
                askDeadline = time + ASK_MS
                _state.value = FlowState(Phase.Asking((ASK_MS / 1_000).toInt()), active = true)
                buzz(Buzz.ASK)
            }
            current.phase == Phase.Counting && counterVisible && time >= dimAt(current) ->
                _state.value = FlowState(Phase.Dim, active = true)
        }
    }

    private fun idleAt() = lastActivity + idleLimitMs

    private fun dimAt(state: FlowState) = lastActivity + if (state.alternating) DIM_ALTERNATING_MS else session.settings().dimMs.toLong()

    private fun touch() {
        lastActivity = now()
    }

    private fun brighten() {
        touch()
        update { copy(phase = Phase.Counting) }
    }

    private fun endSession() {
        _state.value = FlowState()
    }

    private fun keepSessionIfSameCount(action: () -> Unit) {
        val before = session.state.value
        action()
        val after = session.state.value
        touch()
        if (before.activeId != after.activeId || before.count != after.count) endSession()
    }

    /** Ketukan sisa dari menghitung cepat tidak boleh memilih tombol tanpa sengaja. */
    private fun answerTarget(action: () -> Unit) {
        if (phase != Phase.TargetReached || now() - targetShownAt < TARGET_GUARD_MS) return
        action()
        brighten()
    }

    private inline fun update(change: FlowState.() -> FlowState) {
        _state.value = _state.value.change()
    }

    companion object {
        const val DIM_ALTERNATING_MS = 15_000L
        const val ASK_MS = 30_000L
        const val TARGET_GUARD_MS = 800L
    }
}
