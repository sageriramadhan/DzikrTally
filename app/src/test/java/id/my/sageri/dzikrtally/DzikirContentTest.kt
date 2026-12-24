package id.my.sageri.dzikrtally

import id.my.sageri.dzikrtally.domain.DzikirCatalog
import id.my.sageri.dzikrtally.domain.FREE_ID
import id.my.sageri.dzikrtally.domain.TARGET_RANGE
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Menjaga isi aplikasi tetap sama dengan data/dzikir.json yang disetujui. */
class DzikirContentTest {
    private val source = File("../data/dzikir.json").readText().replace("\r\n", "\n")

    @Test
    fun `aset sama dengan data sumber`() {
        assertEquals(source, File("src/main/assets/dzikir.json").readText().replace("\r\n", "\n"))
    }

    @Test
    fun `katalog lengkap dan urut`() {
        val catalog = DzikirCatalog.parse(source)
        assertEquals(10, catalog.items.size)
        assertEquals(listOf(FREE_ID) + catalog.items.map { it.id }, catalog.order)
        assertTrue(catalog.items.all { it.defaultTarget in TARGET_RANGE })
    }

    @Test
    fun `nama latin dan arti di string resources sama dengan data sumber`() {
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/values/dzikir.xml")).getElementsByTagName("string")
        val strings = (0 until nodes.length).map { nodes.item(it) }
            .associate { it.attributes.getNamedItem("name").nodeValue to it.textContent }
        Json.parseToJsonElement(source).jsonObject.getValue("dzikir").jsonArray.forEach {
            val item = it.jsonObject
            fun text(key: String) = item.getValue(key).jsonPrimitive.content
            val id = text("id")
            assertEquals(text("nama_id"), strings["name_$id"])
            assertEquals(text("latin_id"), strings["latin_$id"])
            assertEquals(text("arti_id"), strings["meaning_$id"])
        }
    }
}
