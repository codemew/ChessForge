package com.chessforge.app

import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Test

/** What the app promises about the player's data, held against its source code. */
class PrivacyTest {

    private val sources = File("..").listFiles().orEmpty().filter { it.name in setOf("app", "core", "feature", "ui", "engine") }
        .flatMap { root -> root.walkTopDown().onEnter { it.name != "build" && it.name != "test" }.filter { it.extension == "kt" } }

    @Test
    fun `only the updater goes online, and it knows nothing about games or the journal, which only go to the player's own devices`() {
        assertThat(sources.size).isAtLeast(100)
        val network = Regex("""java\.net|javax\.net|HttpURLConnection|openConnection|okhttp|ktor|DownloadManager|WebView|java\.nio\.channels\.Socket""")
        val online = sources.filter { network.containsMatchIn(it.readText()) }
        assertThat(online).isNotEmpty()
        for (file in online) assertThat(file.path).containsMatch("feature/(update|sync)/")

        // What the player's devices tell each other stays in private networks: no address is ever looked up, and no website is asked.
        val sync = sources.filter { "feature/sync/" in it.path }
        val internet = Regex("""java\.net\.UR[IL]|javax\.net|HttpURLConnection|openConnection|okhttp|ktor|DownloadManager|WebView|https?://(?!schemas)""")
        for (file in sync) assertThat(internet.find(file.readText())?.value).isNull()
        for (file in sync) if ("Socket()" in file.readText()) assertThat(file.readText()).contains("if (!Places.isNear(")

        val private = Regex("""Journal|Storage|GameRepository|ReviewRepository|StudyRepository|NotebookRepository|PracticeRepository|Backups""")
        for (file in sources.filter { "feature/update/" in it.path }) assertThat(private.find(file.readText())?.value).isNull()
    }

    @Test
    fun `nothing is copied to the cloud behind the player's back`() {
        val rules = File("src/main/res/xml/data_extraction_rules.xml").readText()
        for (domain in listOf("root", "file", "database", "sharedpref", "external")) {
            assertThat(rules.substringBefore("</cloud-backup>")).contains("""<exclude domain="$domain" />""")
        }
    }
}
