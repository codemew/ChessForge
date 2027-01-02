package com.chessforge.lab

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.chess.Square
import com.chessforge.vision.Arrangement
import com.chessforge.vision.BoardFinder
import com.chessforge.vision.Photo
import com.chessforge.vision.PhotoReader
import com.chessforge.vision.Reading
import com.chessforge.vision.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** How far the app has got with a photo of a board. */
@Immutable
sealed interface PhotoUi {
    /** There is none. */
    data object None : PhotoUi

    /** The board is being looked for, or its pieces. */
    data class Working(val picture: ImageBitmap?) : PhotoUi

    /** The file is no picture, or cannot be read. */
    data object Unreadable : PhotoUi

    /**
     * @property corners of the board in the [picture], clockwise, from 0 to 1 on either side.
     * @property found what stands there, or null if no board was seen: then somebody has to show where the [corners] are.
     * @property number counts how often a photo has been read, so that what was read takes the place of other pieces only once.
     */
    data class Seen(val picture: ImageBitmap, val corners: List<Spot>, val found: Arrangement?, val number: Int) : PhotoUi
}

/** What the page needs of Android: to keep the photo for as long as the page is open, and to turn it into something that can be drawn. */
interface PhotoFiles {
    /** Takes over the photo behind this address, turned the right way up and made small enough to work with. Null if it cannot be read. */
    suspend fun take(address: String): Photo?

    /** The one that was last taken over, if the app has been away in the meantime. */
    suspend fun last(): Photo?
    fun forget()
    fun drawable(photo: Photo): ImageBitmap
}

/** Turns a photo of a real board into pieces on the board of the app. Nothing of it leaves the device, and it is not kept. */
class PhotoViewModel(
    private val saved: SavedStateHandle,
    private val files: PhotoFiles,
    private val reader: suspend () -> PhotoReader,
) : ViewModel(), PhotoActions {
    private val mutableState = MutableStateFlow<PhotoUi>(PhotoUi.None)
    val state: StateFlow<PhotoUi> = mutableState.asStateFlow()

    private var photo: Photo? = null
    private var picture: ImageBitmap? = null
    private var reading: Reading? = null
    private var job: Job? = null

    init {
        // Android has closed the app while it was away. The pieces are still there, and the photo belongs to them.
        if (saved.contains(NUMBER)) job = viewModelScope.launch { show(files.last(), saved.get<DoubleArray>(CORNERS)?.spots()) }
    }

    override fun open(address: String) {
        job?.cancel()
        job = viewModelScope.launch {
            mutableState.value = PhotoUi.Working(null)
            count()
            show(files.take(address), corners = null)
        }
    }

    override fun setCorners(corners: List<Spot>) {
        val photo = photo ?: return
        job?.cancel()
        job = viewModelScope.launch {
            mutableState.value = PhotoUi.Working(picture)
            count()
            val rough = corners.map { Spot(it.x * photo.width, it.y * photo.height) }
            show(photo, withContext(Dispatchers.Default) { BoardFinder.refined(photo, rough) })
        }
    }

    private fun count() {
        saved[NUMBER] = (saved.get<Int>(NUMBER) ?: 0) + 1
    }

    private suspend fun show(taken: Photo?, corners: List<Spot>?) {
        photo = taken
        if (taken == null) {
            mutableState.value = PhotoUi.Unreadable
            return
        }
        val drawn = picture?.takeIf { it.width == taken.width && it.height == taken.height && corners != null } ?: withContext(Dispatchers.Default) { files.drawable(taken) }
        picture = drawn
        mutableState.value = PhotoUi.Working(drawn)
        val board = corners ?: withContext(Dispatchers.Default) { BoardFinder.find(taken) }?.corners
        reading = board?.let { reader().read(taken, it) }
        saved[CORNERS] = board?.flatMap { listOf(it.x, it.y) }?.toDoubleArray()
        mutableState.value = PhotoUi.Seen(
            drawn,
            board?.map { Spot(it.x / taken.width, it.y / taken.height) } ?: INSET,
            reading?.let { read -> withContext(Dispatchers.Default) { read.arranged(read.likelyTurn) } },
            checkNotNull(saved.get<Int>(NUMBER)),
        )
    }

    /** What the photo shows on [square]. @param isTurned whether the player has turned the pieces round since. */
    override suspend fun cutOut(square: Square, isTurned: Boolean): ImageBitmap? {
        val reading = reading ?: return null
        return withContext(Dispatchers.Default) { files.drawable(reading.cutOut(square, (reading.likelyTurn + if (isTurned) 2 else 0) % 4, CUT)) }
    }

    override fun onCleared() = files.forget()

    private fun DoubleArray.spots() = asList().chunked(2).map { (x, y) -> Spot(x, y) }

    private companion object {
        const val NUMBER = "number"
        const val CORNERS = "corners"
        const val CUT = 240

        /** Somewhere to begin. */
        val INSET = listOf(Spot(0.15, 0.85), Spot(0.15, 0.15), Spot(0.85, 0.15), Spot(0.85, 0.85))
    }
}
