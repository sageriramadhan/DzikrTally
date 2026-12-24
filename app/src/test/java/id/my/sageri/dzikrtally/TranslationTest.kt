package id.my.sageri.dzikrtally

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

/** Menjaga teks aplikasi tetap sama dengan tabel yang disetujui di data/teks-antarmuka.json. */
class TranslationTest {
    private val table = Json.parseToJsonElement(File("../data/teks-antarmuka.json").readText())
        .jsonObject.getValue("bagian").jsonObject.values.flatMap { it.jsonArray }.map { it.jsonObject }

    private fun approved(language: String): Map<String, String> = table.mapNotNull { row ->
        row.getValue(language).jsonPrimitive.contentOrNull?.let { row.getValue("kunci").jsonPrimitive.content to it }
    }.toMap()

    private fun resources(vararg files: String): Map<String, String> = files.flatMap { file ->
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/$file")).getElementsByTagName("string")
        (0 until nodes.length).map { nodes.item(it) }
            .filter { it.attributes.getNamedItem("translatable")?.nodeValue != "false" }
            .map { it.attributes.getNamedItem("name").nodeValue to it.textContent.replace("\\n", "\n") }
    }.toMap()

    private val indonesian = resources("values/strings.xml", "values/dzikir.xml")

    @Test
    fun `teks Indonesia sama dengan tabel`() =
        assertEquals(approved("id").filterKeys { it in indonesian }, indonesian)

    @Test
    fun `terjemahan lengkap dan sama dengan tabel`() {
        for (language in listOf("en", "ms", "ar")) {
            val expected = approved(language).filterKeys { it in indonesian }
            assertEquals(language, expected.toSortedMap(), resources("values-$language/strings.xml").toSortedMap())
        }
    }
}
