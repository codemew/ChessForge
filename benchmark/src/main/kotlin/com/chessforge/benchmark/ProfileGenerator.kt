package com.chessforge.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Writes down which code the app needs first, so that Android can translate it when the app is installed instead of while
 * somebody is waiting. Run it with `./gradlew :app:generateReleaseBaselineProfile` after larger changes.
 */
@RunWith(AndroidJUnit4::class)
class ProfileGenerator {

    @get:Rule val rule = BaselineProfileRule()

    /** Also decides which code lies side by side in the app's file. */
    @Test
    fun start() = rule.collect(APP, maxIterations = ITERATIONS, stableIterations = 1, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun lookAroundAndPlay() = rule.collect(APP, maxIterations = ITERATIONS, stableIterations = 1) {
        pressHome()
        startActivityAndWait()
        visitTabs()
        playFirstMoves()
    }

    private companion object {
        /** Later ones hardly find anything new, and take minutes each. */
        const val ITERATIONS = 3
    }
}
