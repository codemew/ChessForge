package com.chessforge.learn

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Step
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskTextTest {

    private val resources = ApplicationProvider.getApplicationContext<Context>().resources
    private val academy = Academy.load()

    @Test
    fun `every task says what is wanted, in one or two short sentences`() {
        for (lesson in academy.lessons) for (step in lesson.steps.filterIsInstance<Step.Task>() + academy.revision(lesson, 1, emptyMap(), 3)) {
            val words = resources.taskWords(step)
            assertWithMessage(step.id).that(words).isNotEmpty()
            assertWithMessage(step.id).that(words.length).isAtMost(160)
        }
    }

    @Test
    fun `hints tell what to look for, but never the move`() {
        val finds = academy.lessons.flatMap { it.steps }.filterIsInstance<Step.Find>()
        assertThat(finds).isNotEmpty()
        for (step in finds) {
            val hint = resources.hint(step)
            val move = step.problem.line.first()
            assertWithMessage(step.id).that(hint).isNotEmpty()
            assertWithMessage("${step.id}: $hint").that(hint).doesNotContain("${move.from}${move.to}")
        }
    }
}
