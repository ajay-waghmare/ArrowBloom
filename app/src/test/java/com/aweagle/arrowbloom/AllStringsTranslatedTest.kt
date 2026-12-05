package com.aweagle.arrowbloom

import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Ensures all 6 non-English translations (`de`, `es`, `ja`, `ko`, `pt-rBR`, `tr`) stay 100%
 * in parity with `values/strings.xml`, including matching positional format specifiers.
 */
class AllStringsTranslatedTest {

    private data class ResEntry(
        val kind: String,
        val name: String,
        val formatTokens: Set<String>,
    )

    private fun resDir(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate res directory from ${File("").absolutePath}")
    }

    private fun extractFormatTokens(text: String): Set<String> =
        Regex("""%\d+\$[dsf]""").findAll(text).map { it.value }.toSet()

    private fun loadTranslatable(file: File): Map<String, ResEntry> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val root = doc.documentElement
        val out = linkedMapOf<String, ResEntry>()
        val children = root.childNodes
        for (i in 0 until children.length) {
            val node = children.item(i) as? Element ?: continue
            val tag = node.tagName
            if (tag != "string" && tag != "plurals") continue
            if (node.getAttribute("translatable") == "false") continue
            val name = node.getAttribute("name")
            val text = node.textContent ?: ""
            out["$tag:$name"] = ResEntry(tag, name, extractFormatTokens(text))
        }
        return out
    }

    @Test
    fun allLocales_coverEveryBaseStringAndPlurals() {
        val dir = resDir()
        val base = loadTranslatable(File(dir, "values/strings.xml"))
        assertTrue("Expected >100 translatable base entries", base.size > 100)

        val locales = listOf("values-de", "values-es", "values-ja", "values-ko", "values-pt-rBR", "values-tr")
        for (loc in locales) {
            val targetFile = File(dir, "$loc/strings.xml")
            assertTrue("Missing $loc/strings.xml", targetFile.isFile)
            val locEntries = loadTranslatable(targetFile)
            val missing = base.keys - locEntries.keys
            assertTrue("$loc is missing ${missing.size} keys: $missing", missing.isEmpty())

            val formatMismatches = base.entries.mapNotNull { (key, expected) ->
                val actual = locEntries[key] ?: return@mapNotNull null
                if (expected.formatTokens != actual.formatTokens) {
                    "$key expected=${expected.formatTokens} actual=${actual.formatTokens}"
                } else null
            }
            assertTrue("$loc has format token mismatches: $formatMismatches", formatMismatches.isEmpty())
        }
    }
}
