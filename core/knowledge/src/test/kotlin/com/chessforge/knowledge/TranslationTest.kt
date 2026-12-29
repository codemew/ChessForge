package com.chessforge.knowledge

import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import org.junit.Test

/** The translations say the same as the English files, which are the ones that Stockfish judges. */
class TranslationTest {

    private val languages = LANGUAGES - "en"
    private val files = File("src/main/resources/knowledge/en").let { folder -> folder.walk().filter { it.isFile }.map { it.relativeTo(folder).path }.toList() }

    /** Lines with something in them. A translated opening also names the one in the books, which is English. */
    private fun lines(language: String, file: String) = File("src/main/resources/knowledge/$language/$file").readLines()
        .filter { it.isNotBlank() && !it.startsWith("#") && !(file == "openings.txt" && it.startsWith("match ")) }

    /** What must be the same in every language, and what must not. */
    private fun parts(file: String, line: String): Pair<String, String?> {
        val (key, value) = line.substringBefore(' ') to line.substringAfter(' ', "")
        return when {
            file == "variations.txt" -> line.substringBefore(" | ") to line.substringAfter(" | ")
            key == "why" || key == "play" && ": " in value -> "$key ${value.substringBefore(": ")}" to value.substringAfter(": ")
            key in TEXTS && !(file == "endgames.txt" && key == "goal") -> key to value
            else -> line to null
        }
    }

    @Test
    fun `positions, moves and everything else that is no text are the same in every language`() {
        assertThat(files.size).isAtLeast(15)
        for (language in languages) for (file in files) {
            val (english, translated) = lines("en", file).map { parts(file, it).first } to lines(language, file).map { parts(file, it).first }
            for ((index, line) in english.withIndex()) assertWithMessage("$language/$file").that(translated.getOrNull(index)).isEqualTo(line)
            assertWithMessage("$language/$file").that(translated).hasSize(english.size)
        }
    }

    @Test
    fun `a translated text names the same squares and moves, and none is left in English`() {
        for (language in languages) for (file in files) for ((english, translated) in lines("en", file).zip(lines(language, file))) {
            val (before, after) = parts(file, english).second to parts(file, translated).second
            if (before == null || after == null) continue
            fun named(text: String) = NOTATION.findAll(text).map { it.value }.sorted().toList()
            assertWithMessage("$language/$file: $after").that(named(after)).isEqualTo(named(before))
            assertWithMessage("$language/$file: $after").that(after.replace(NOTATION, " ").replace("Stockfish", " ")).doesNotContainMatch("[A-Za-z]{4,}")
            assertWithMessage("$language/$file: $after").that(after.trim()).isNotEmpty()
        }
    }

    @Test
    fun `everything can be read in every language, and texts are short enough for a card`() {
        for (language in languages) {
            fun check(where: Any, text: String?, limit: Int) {
                // Signs above, below and beside a letter take no room of their own.
                if (text != null) assertWithMessage("$language, $where: $text").that(text.replace(Regex("\\p{M}"), "").length).isAtMost(limit)
            }
            val academy = Academy.load(language)
            for (lesson in academy.lessons + academy.games.lessons) {
                check(lesson, lesson.goal, 100)
                check(lesson, lesson.pun, 110)
                for (step in lesson.steps) {
                    check(lesson, step.words, 210)
                    if (step is Step.Show) for (told in step.moves) check(lesson, told.words, 170)
                    if (step is Step.Task) check(lesson, step.praise, 150)
                    if (step is Step.Find) check(lesson, step.hint, 110)
                    if (step is Step.Find) check(lesson, step.other, 120)
                    if (step is Step.Ask) for (answer in step.answers) check(lesson, answer, 60)
                }
            }
            for (guide in Openings.load(language).guides) {
                for (text in listOf(guide.idea, guide.watch, guide.plan(Side.WHITE), guide.plan(Side.BLACK), guide.pun)) check(guide, text, 200)
            }
            for (trap in Traps.load(language).all) for (text in listOf(trap.tells, trap.avoid, trap.risk, trap.pun)) check(trap, text, 200)
            for (endgame in Endgame.all(language)) check(endgame, endgame.how, 200)
            for (theme in JournalTheme.all(language)) check(theme, theme.advice, 160)
        }
    }

    @Test
    fun `an opening is found by its name in the books, whatever the guide calls it`() {
        val english = Openings.load()
        for (language in languages) {
            val translated = Openings.load(language)
            for (named in OpeningNames.instance.all) assertWithMessage("$language: ${named.name}").that(translated.guideFor(named)?.id).isEqualTo(english.guideFor(named)?.id)
        }
    }

    /** With this list all 3,900 openings are said in Bengali. A name that is new in the books needs its words here. */
    @Test
    fun `every word in the name of an opening has a translation, and no other word is on the list`() {
        val words = OpeningNames.instance.all.flatMap { it.name.split(Regex("[ :,()/#-]+")) }.filterNot { it.isEmpty() || MOVE_IN_NAME.matches(it) }.toSet()
        for (language in languages) assertWithMessage(language).that(OpeningWords.of(language).known).isEqualTo(words)
    }

    @Test
    fun `openings are said and found in Bengali, by either name`() {
        val words = OpeningWords.of("bn")
        assertThat(words.say("Sicilian Defence: Najdorf Variation, 6. Be3")).isEqualTo("সিসিলিয়ান ডিফেন্স: নাইডর্ফ ভ্যারিয়েশন, 6. Be3")
        assertThat(words.say("Queen’s Gambit")).isEqualTo("কুইন্স গ্যাম্বিট")
        assertThat(OpeningWords.of("en").say("Queen's Gambit")).isEqualTo("Queen's Gambit")
        assertThat(OpeningWords.of("xx").say("Queen's Gambit")).isEqualTo("Queen's Gambit")
        val tree = OpeningTree(OpeningNames.instance, words)
        assertThat(tree.search("নাইডর্ফ").first().name).isEqualTo("Sicilian Defence: Najdorf Variation")
        assertThat(tree.search("najdorf")).isEqualTo(OpeningTree(OpeningNames.instance).search("najdorf"))
        assertThat(OpeningTree(OpeningNames.instance).search("নাইডর্ফ")).isEmpty()
        assertThat(tree.search("?")).isEmpty()
    }

    @Test
    fun `famous variations have a Bengali name, and all others are said in Bengali`() {
        val variations = Variations.load("bn")
        fun entered(name: String) = OpeningNames.instance.all.first { it.name == name }.let { line -> variations.enteredWith(List(5) { null } + line)!! }
        assertThat(entered("Sicilian Defence: Najdorf Variation").name).isEqualTo("নাইডর্ফ ভ্যারিয়েশন")
        assertThat(entered("Sicilian Defence: Najdorf Variation").remark).startsWith("নাইডর্ফ!")
        for (name in variations.names) {
            // More does not fit on Hoot's card in large letters on a small phone.
            val remark = variations.enteredWith(listOf(OpeningNames.instance.all.first { it.name == name || it.name.startsWith("$name,") || it.name.startsWith("$name:") }))!!.remark!!
            assertWithMessage(remark).that(remark.replace(Regex("\\p{M}"), "").length).isAtMost(36)
        }
        assertThat(entered("Sicilian Defence: Kan Variation")).isEqualTo(NamedVariation("কান ভ্যারিয়েশন", null))
    }

    @Test
    fun `the journal understands Bengali and English in both languages`() {
        for (themes in LANGUAGES.map(JournalTheme::all)) {
            fun of(text: String) = themes.filter { it.isIn(text) }.map { it.id }
            assertThat(of("আবার তাড়াহুড়ো করে নৌকাটা ঝুলিয়ে রেখেছিলাম।")).containsExactly("time", "loose")
            assertThat(of("জিতছিলাম, তারপর ঘাবড়ে গিয়ে সব শেষ।")).containsExactly("winning", "nerves")
            assertThat(of("I hurried again and left a rook hanging.")).containsExactly("time", "loose")
            // Neither a pin nor an ending: the words only have it in the middle.
            assertThat(of("আজ লেপিন ভাইয়ের সঙ্গে চা খেলাম।")).isEmpty()
        }
    }

    private companion object {
        val TEXTS = setOf(
            "name", "about", "goal", "pun", "say", "right", "hint", "yes", "no", "other", "watch", "idea", "white", "black", "tells", "avoid", "risk", "advice", "words", "how",
            "worth", "surprise", "sound", "set", "meet", "free", "force",
        )
        val NOTATION = Regex("""(?<![A-Za-z])(?:O-O(?:-O)?|[KQRBN]?[a-h]?x?[a-h][1-8](?:=[QRBN])?)(?![a-z0-9])""")
        val MOVE_IN_NAME = Regex("""\d+\.*|\.\.|[KQRBN]?[a-h]?x?[a-h][1-8]\+?|[KQRBN]xd4""")
    }
}
