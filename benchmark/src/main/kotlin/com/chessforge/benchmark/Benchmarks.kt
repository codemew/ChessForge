package com.chessforge.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The numbers behind the budgets in docs/DEVICES.md. Only a real device gives numbers that mean something. */
@RunWith(AndroidJUnit4::class)
class Benchmarks {

    @get:Rule val rule = MacrobenchmarkRule()

    private fun start(mode: CompilationMode) = rule.measureRepeated(
        packageName = APP,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = mode,
        iterations = 10,
        startupMode = StartupMode.COLD,
    ) {
        pressHome()
        startActivityAndWait()
    }

    @Test
    fun startWithProfile() = start(CompilationMode.Partial())

    @Test
    fun startWithoutProfile() = start(CompilationMode.None())

    @OptIn(androidx.benchmark.macro.ExperimentalMetricApi::class)
    @Test
    fun framesWhilePlaying() = rule.measureRepeated(
        packageName = APP,
        metrics = listOf(FrameTimingMetric(), MemoryUsageMetric(MemoryUsageMetric.Mode.Max)),
        compilationMode = CompilationMode.Partial(),
        iterations = 5,
        startupMode = StartupMode.WARM,
        setupBlock = {
            pressHome()
            startActivityAndWait()
        },
    ) {
        playFirstMoves()
    }
}
