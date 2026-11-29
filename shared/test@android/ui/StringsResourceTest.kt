package app.servicecalendar.ui

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.w3c.dom.Element

class StringsResourceTest {
    private class Entry(val name: String, val texts: List<String>)

    private val moduleDir: File = generateSequence(File(System.getProperty("user.dir")).absoluteFile) { it.parentFile }
        .flatMap { sequenceOf(it, File(it, "shared")) }
        .first { File(it, "composeResources/values/strings.xml").isFile }

    private val entries: List<Entry> by lazy {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File(moduleDir, "composeResources/values/strings.xml"))
        val result = mutableListOf<Entry>()
        val nodes = doc.documentElement.childNodes
        for (i in 0 until nodes.length) {
            val node = nodes.item(i) as? Element ?: continue
            when (node.tagName) {
                "string" -> result += Entry(node.getAttribute("name"), listOf(node.textContent))
                "plurals" -> error("<plurals> is not allowed: the library would pick the form by the phone's language (${node.getAttribute("name")})")
                else -> error("Unexpected element <${node.tagName}>")
            }
        }
        result
    }

    private val placeholder = Regex("""%(\d+)\$([sd])""")

    @Test
    fun `names are unique snake case with an area prefix`() {
        val prefixes = setOf("common", "shell", "error", "calendar", "entry", "catalog", "report", "backup", "snapshot")
        val names = entries.map { it.name }
        assertEquals(names.size, names.toSet().size, "Duplicate names")
        for (name in names) {
            assertTrue(Regex("[a-z][a-z0-9]*(_[a-z0-9]+)+").matches(name), name)
            assertTrue(name.substringBefore('_') in prefixes, "Unknown area prefix in $name")
        }
    }

    @Test
    fun `texts are English, not blank and have well formed placeholders`() {
        val cyrillic = Regex("[А-Яа-яІіЇїЄєҐґ]")
        for (entry in entries) {
            for (text in entry.texts) {
                assertTrue(text.isNotBlank(), entry.name)
                assertFalse(cyrillic.containsMatchIn(text), entry.name)
                assertFalse('\\' in text, "Backslash in ${entry.name}")
                val broken = Regex("""%\d+(?!\d*\$[sd])""").containsMatchIn(text)
                assertFalse(broken, "Broken placeholder in ${entry.name}: $text")
                val numbers = placeholder.findAll(text).map { it.groupValues[1].toInt() }.toSet()
                assertEquals((1..numbers.size).toSet(), numbers, "Placeholders must be numbered from 1 without gaps in ${entry.name}")
            }
        }
    }

    @Test
    fun `every _one text has an _other text with the same placeholders`() {
        val byName = entries.associateBy { it.name }
        val ones = entries.filter { it.name.endsWith("_one") }
        assertTrue(ones.isNotEmpty())
        for (one in ones) {
            val other = byName[one.name.removeSuffix("_one") + "_other"]
            assertTrue(other != null, "No _other for ${one.name}")
            assertEquals(placeholderSet(one.texts[0]), placeholderSet(other.texts[0]), one.name)
        }
        for (other in entries.filter { it.name.endsWith("_other") }) {
            assertTrue(other.name.removeSuffix("_other") + "_one" in byName, "No _one for ${other.name}")
        }
    }

    private fun placeholderSet(text: String) = placeholder.findAll(text).map { it.groupValues[1] }.toSet()

    @Test
    fun `sources use only existing keys and every key is used`() {
        val sources = File(moduleDir, "src").walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        val used = Regex("""Res\.(string|plurals)\.([a-z0-9_]+)""").let { re ->
            sources.flatMap { f -> re.findAll(f.readText()).map { it.groupValues[1] to it.groupValues[2] } }.toSet()
        }
        val declared = entries.map { "string" to it.name }.toSet()
        assertFalse(used.any { it.first == "plurals" }, "Res.plurals is not used any more")
        assertEquals(emptySet(), used - declared, "Keys used in code but missing in strings.xml")
        assertEquals(emptySet(), declared - used, "Keys in strings.xml that no code uses")
    }

    @Test
    fun `no old Strings objects remain`() {
        val leftovers = File(moduleDir, "src").walkTopDown().filter { it.isFile && it.name.endsWith("Strings.kt") }.toList()
        assertEquals(emptyList(), leftovers)
    }
}
