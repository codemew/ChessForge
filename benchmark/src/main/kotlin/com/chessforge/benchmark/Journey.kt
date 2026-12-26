package com.chessforge.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

const val APP = "com.chessforge.app"

private const val PATIENCE_MILLIS = 60_000L

/** From the first page to the first moves, which is what most people do most often. */
fun MacrobenchmarkScope.playFirstMoves() {
    tap("Play a friend")
    tap("Start game")
    for ((from, to) in listOf("e2" to "e4", "e7" to "e5", "g1" to "f3", "b8" to "c6", "f1" to "b5", "a7" to "a6")) {
        square(from)
        square(to)
        device.waitForIdle()
    }
}

/** A look at every tab. */
fun MacrobenchmarkScope.visitTabs() {
    for (tab in listOf("Learn", "Train", "Games", "You", "Play")) {
        tap(tab)
        device.waitForIdle()
    }
}

private fun MacrobenchmarkScope.tap(text: String) = checkNotNull(device.wait(Until.findObject(By.text(text)), PATIENCE_MILLIS)) { "\"$text\" is not there" }.click()

/** Squares are known by their names, with or without a piece. */
private fun MacrobenchmarkScope.square(name: String) =
    checkNotNull(device.wait(Until.findObject(By.descStartsWith("$name,")), PATIENCE_MILLIS)) { "$name is not there" }.click()
