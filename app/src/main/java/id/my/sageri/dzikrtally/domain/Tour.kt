package id.my.sageri.dzikrtally.domain

enum class TourStep { COUNT, BUTTONS, DIM, LIST, DONE }

/**
 * Tur di layar penghitung. Setiap langkah hanya maju setelah gerakannya dilakukan.
 * [count] adalah hitungan latihan, tidak pernah masuk ke sesi atau riwayat.
 */
data class Tour(val step: TourStep = TourStep.COUNT, val count: Int = 0) {
    /** Hitungan pertama sudah masuk dan sedang ditampilkan sebelum langkah berikutnya. */
    val showingCount get() = step == TourStep.COUNT && count > 0

    fun tap() = when {
        step == TourStep.COUNT && count == 0 -> copy(count = 1)
        step == TourStep.BUTTONS -> copy(step = TourStep.DIM)
        else -> this
    }

    fun countShown() = if (showingCount) copy(step = TourStep.BUTTONS) else this

    fun wake() = if (step == TourStep.DIM) copy(step = TourStep.LIST) else this

    fun listShown() = if (step == TourStep.LIST) copy(step = TourStep.DONE) else this
}
