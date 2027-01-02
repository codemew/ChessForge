package com.chessforge.lab

import androidx.compose.ui.graphics.ImageBitmap
import com.chessforge.chess.Square
import com.chessforge.vision.Spot

internal object NoPhotos : PhotoActions {
    override fun open(address: String) = Unit
    override fun setCorners(corners: List<Spot>) = Unit
    override suspend fun cutOut(square: Square, isTurned: Boolean): ImageBitmap? = null
}
