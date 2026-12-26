package com.chessforge.app

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.chessforge.study.Hinge
import kotlinx.coroutines.flow.map

/**
 * The fold, while it divides the window into two parts. A foldable opened flat is one large surface, so its
 * crease is ignored.
 */
@Composable
fun rememberHinge(activity: Activity): Hinge? {
    val folds = remember(activity) {
        WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).map { info ->
            info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull { it.isSeparating || it.state == FoldingFeature.State.HALF_OPENED }
        }
    }
    val fold by folds.collectAsStateWithLifecycle(null)
    return fold?.let {
        with(LocalDensity.current) {
            if (it.orientation == FoldingFeature.Orientation.VERTICAL) {
                Hinge(isVertical = true, it.bounds.left.toDp(), it.bounds.right.toDp())
            } else {
                Hinge(isVertical = false, it.bounds.top.toDp(), it.bounds.bottom.toDp())
            }
        }
    }
}
