package com.chessforge.learn

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.ReviewRepository
import com.chessforge.data.StudyRepository
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Course
import com.chessforge.knowledge.Lesson
import com.chessforge.player.Curriculum
import com.chessforge.player.NextLesson
import com.chessforge.player.Studied
import com.chessforge.player.nextLesson
import com.chessforge.player.profile
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

@Immutable
data class LessonUi(val lesson: Lesson, val studied: Studied?, val isDue: Boolean, val returnsInDays: Int)

@Immutable
data class CourseUi(
    val course: Course,
    val lessons: List<LessonUi>,
    /** When its examination was last passed, or null. */
    val passedAtMillis: Long? = null,
) {
    val learned: Int get() = lessons.count { it.studied?.isLearned == true }
}

@Immutable
data class AcademyUi(val next: NextLesson?, val courses: List<CourseUi>) {
    val learned: Int get() = courses.sumOf { it.learned }
    val total: Int get() = courses.sumOf { it.lessons.size }
}

/** The curriculum with what the player has made of it. */
class AcademyViewModel(load: suspend () -> Academy, study: StudyRepository, reviews: ReviewRepository, private val clock: () -> Long) : ViewModel() {

    /** Null until everything has been read. */
    val state: StateFlow<AcademyUi?> = combine(flow { emit(load().let { it to Curriculum(it) }) }, study.lessons, study.tries, reviews.player) { (academy, curriculum), studied, tries, player ->
        val now = clock()
        AcademyUi(
            nextLesson(academy, studied, player.focus, player.strength, now, profile(player, tries, studied, curriculum)),
            academy.courses.map { course ->
                CourseUi(
                    course,
                    course.lessons.map { lesson ->
                        val own = studied[lesson.id]
                        val wait = (own?.progress?.dueAtMillis ?: now) - now
                        LessonUi(lesson, own, own?.isDue(now) == true, ((wait + DAY - 1) / DAY).toInt().coerceAtLeast(1))
                    },
                    passedAtMillis = studied[course.examination]?.let { it.revisedAtMillis ?: it.learnedAtMillis },
                )
            },
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private companion object {
        val DAY = 1.days.inWholeMilliseconds
    }
}
