package com.chessforge.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.PlayerProfile
import com.chessforge.data.GameRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.engine.EngineException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ProgressState(val profile: PlayerProfile, val unreviewed: Int, val work: Work)

/** Reviewing the games that have not been reviewed yet. */
sealed interface Work {
    data object None : Work

    /** [done] is the part of the current game that is finished, from 0 to 1. */
    data class Running(val game: Int, val games: Int, val done: Float) : Work
    data object Failed : Work
}

class ProgressViewModel(
    private val games: GameRepository,
    private val reviews: ReviewRepository,
    private val analyst: Analyst,
) : ViewModel() {

    private val work = MutableStateFlow<Work>(Work.None)
    private var job: Job? = null

    /** What has been found out about the game being reviewed, so that a pause costs nothing. */
    private var current: Pair<String, List<Evaluated>>? = null

    /** Games already dealt with, including any that cannot be read. */
    private val handled = mutableSetOf<String>()

    /** Null until the first look at the database. */
    val state: StateFlow<ProgressState?> =
        combine(reviews.moves.map(::PlayerProfile).flowOn(Dispatchers.Default), reviews.unreviewed, work) { profile, unreviewed, work ->
            ProgressState(profile, unreviewed.size, work)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun reviewAll() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            try {
                while (true) {
                    val waiting = reviews.unreviewed.first().filter { it !in handled }
                    // One that was begun comes first, whatever was played since.
                    val next = waiting.firstOrNull { it == current?.first } ?: waiting.firstOrNull() ?: break
                    review(next, position = handled.size + 1, total = handled.size + waiting.size)
                    handled += next
                }
                finish()
            } catch (_: EngineException) {
                work.value = Work.Failed
            }
        }
    }

    private suspend fun review(id: String, position: Int, total: Int) {
        val record = try {
            games.load(id)
        } catch (_: IllegalArgumentException) {
            null
        } ?: return
        val known = current?.takeIf { it.first == id }?.second.orEmpty()
        val positions = record.game.plies.size + 1
        work.value = Work.Running(position, total, known.size.toFloat() / positions)
        analyst.evaluateAll(record.game, known) { evaluations ->
            current = id to evaluations
            work.update { Work.Running(position, total, evaluations.size.toFloat() / positions) }
        }
        val evaluations = current?.takeIf { it.first == id }?.second ?: known
        reviews.save(record, withContext(Dispatchers.Default) { GameReview(record.game, evaluations) })
        current = null
    }

    fun stop() {
        job?.cancel()
        finish()
    }

    private fun finish() {
        handled.clear()
        work.value = Work.None
    }

    /** The engine only works while someone is watching, and takes up where it left off. */
    fun setVisible(isVisible: Boolean) {
        if (isVisible) {
            if (work.value is Work.Running) reviewAll()
        } else {
            job?.cancel()
        }
    }
}
