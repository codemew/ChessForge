package com.chessforge.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Cause
import com.chessforge.data.Example
import com.chessforge.data.ReviewRepository
import com.chessforge.player.Measure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** A statement about the player that can be backed up. */
sealed interface Claim {
    data class Mistake(val cause: Cause) : Claim
    data class Counted(val measure: Measure, val happened: Boolean) : Claim
}

class EvidenceViewModel(claim: Claim, reviews: ReviewRepository) : ViewModel() {

    private val mutableExamples = MutableStateFlow<List<Example>?>(null)

    /** Null while they are being looked up. */
    val examples: StateFlow<List<Example>?> = mutableExamples.asStateFlow()

    init {
        viewModelScope.launch {
            mutableExamples.value = when (claim) {
                is Claim.Mistake -> reviews.examples(claim.cause, LIMIT)
                is Claim.Counted -> reviews.examples(claim.measure, claim.happened, LIMIT)
            }
        }
    }

    private companion object {
        const val LIMIT = 24
    }
}
