package id.my.sageri.dzikrtally.ui

import androidx.annotation.StringRes
import id.my.sageri.dzikrtally.R

class DzikirText(@StringRes val name: Int, @StringRes val latin: Int, @StringRes val meaning: Int)

private val texts = mapOf(
    "istigfar" to DzikirText(R.string.name_istigfar, R.string.latin_istigfar, R.string.meaning_istigfar),
    "tasbih" to DzikirText(R.string.name_tasbih, R.string.latin_tasbih, R.string.meaning_tasbih),
    "tahmid" to DzikirText(R.string.name_tahmid, R.string.latin_tahmid, R.string.meaning_tahmid),
    "takbir" to DzikirText(R.string.name_takbir, R.string.latin_takbir, R.string.meaning_takbir),
    "tahlil" to DzikirText(R.string.name_tahlil, R.string.latin_tahlil, R.string.meaning_tahlil),
    "hauqalah" to DzikirText(R.string.name_hauqalah, R.string.latin_hauqalah, R.string.meaning_hauqalah),
    "tasbih_gabungan" to DzikirText(
        R.string.name_tasbih_gabungan, R.string.latin_tasbih_gabungan, R.string.meaning_tasbih_gabungan,
    ),
    "shalawat" to DzikirText(R.string.name_shalawat, R.string.latin_shalawat, R.string.meaning_shalawat),
    "nabi_yunus" to DzikirText(R.string.name_nabi_yunus, R.string.latin_nabi_yunus, R.string.meaning_nabi_yunus),
    "hasbalah" to DzikirText(R.string.name_hasbalah, R.string.latin_hasbalah, R.string.meaning_hasbalah),
)

fun textOf(id: String): DzikirText = texts.getValue(id)

@StringRes
fun nameOf(id: String): Int = texts[id]?.name ?: R.string.name_bebas
