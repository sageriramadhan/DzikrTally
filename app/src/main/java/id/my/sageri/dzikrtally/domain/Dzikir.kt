package id.my.sageri.dzikrtally.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val FREE_ID = "bebas"
val TARGET_RANGE = 1..999

/** Nama, latin, dan arti diambil dari string resources, bukan dari sini. */
@Serializable
data class Dzikir(
    val id: String,
    @SerialName("arab") val arabic: String,
    @SerialName("target_awal") val defaultTarget: Int,
    @SerialName("target_berdasar_hadits") val targetFromHadith: Boolean,
    @SerialName("bacaan_panjang") val isLong: Boolean,
)

@Serializable
data class DzikirCatalog(
    @SerialName("urutan_tampil") val order: List<String>,
    @SerialName("dzikir") val items: List<Dzikir>,
) {
    /** Null untuk dzikir bebas atau id yang tidak dikenal. */
    fun find(id: String): Dzikir? = items.firstOrNull { it.id == id }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): DzikirCatalog = json.decodeFromString(text)
    }
}
