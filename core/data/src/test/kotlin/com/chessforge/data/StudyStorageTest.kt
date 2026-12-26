package com.chessforge.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.player.Mastery
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
import com.chessforge.player.Studied
import com.chessforge.player.Try
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudyStorageTest {

    private val database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), ChessForgeDatabase::class.java).build()
    private val day = 1.days.inWholeMilliseconds

    @Test
    fun `a lesson is begun, finished and revised, until the player is forgotten`() = runTest {
        var now = 0L
        val storage = Storage(database, backgroundScope) { now }
        val study = storage.study
        suspend fun forks(): Studied? {
            study.seenAt() // Everything written before has been stored by then.
            return study.lessons.first()["forks"]
        }

        assertThat(forks()).isNull()
        study.reach("forks", 2)
        study.reach("forks", 3)
        assertThat(forks()).isEqualTo(Studied(3, null))
        assertThat(forks()!!.mastery).isEqualTo(Mastery.LEARNING)

        study.note("forks:4", "forks", Outcome.ALONE, 1_500)
        study.finish("forks", listOf(Outcome.ALONE))
        assertThat(forks()).isEqualTo(Studied(0, Progress(1, day), learnedAtMillis = 0))
        assertThat(study.tries.first()).containsExactly(Try("forks:4", "forks", 0, Outcome.ALONE, 1_500))

        now = 2 * day
        assertThat(forks()!!.isDue(now)).isTrue()
        study.note("forks:4", "forks", Outcome.SHOWN, 9_000)
        study.finish("forks", listOf(Outcome.ALONE, Outcome.ALONE))
        assertThat(forks()).isEqualTo(Studied(0, Progress(2, 5 * day), learnedAtMillis = 0, revisedAtMillis = 2 * day))
        assertThat(study.seenAt()).containsExactly("forks:4", 2 * day)

        storage.reviews.forgetPlayer()
        assertThat(forks()).isNull()
        assertThat(study.seenAt()).isEmpty()
    }
}
