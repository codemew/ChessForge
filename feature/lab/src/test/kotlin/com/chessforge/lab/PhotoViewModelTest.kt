package com.chessforge.lab

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.core.graphics.createBitmap
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Square
import com.chessforge.vision.Photo
import com.chessforge.vision.PhotoReader
import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class PhotoViewModelTest {

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val store = PhotoStore(context)
    private val saved = SavedStateHandle()
    private fun model() = PhotoViewModel(saved, store) { PhotoReader.load() }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun file(name: String, bitmap: Bitmap) = folder.newFile(name).also { file -> file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) } }
    private val scene: Bitmap by lazy { BitmapFactory.decodeStream(javaClass.getResourceAsStream("/scene.jpg")) }
    private val kept get() = File(context.cacheDir, "photos/board.jpg")
    private suspend fun PhotoViewModel.seen() = state.first { it is PhotoUi.Seen } as PhotoUi.Seen

    @Test
    fun `a photo becomes pieces, is still there after the app was closed, and is gone with the page`() = runBlocking {
        val model = model()
        model.open(file("board.jpg", scene).toURI().toString())
        val seen = model.seen()
        // White king and black king, whatever else there is.
        assertThat(seen.found!!.pieces.values.count { it.type == com.chessforge.chess.PieceType.KING }).isEqualTo(2)
        assertThat(seen.number).isEqualTo(1)
        assertThat(seen.corners.all { it.x in 0.0..1.0 && it.y in 0.0..1.0 }).isTrue()
        assertThat(model.cutOut(Square.parse("e4"), isTurned = false)!!.height).isEqualTo(360)

        // The same again, for the same pieces.
        val later = model().seen()
        assertThat(later.number).isEqualTo(1)
        assertThat(later.found).isEqualTo(seen.found)

        // The player moves the corners a little, and the board is where it was.
        model.setCorners(seen.corners.map { it.copy(x = it.x + 0.01) })
        val again = model.state.first { it is PhotoUi.Seen && it.number == 2 } as PhotoUi.Seen
        assertThat(again.found).isEqualTo(seen.found)
        assertThat(kept.exists()).isTrue()
        store.forget()
        assertThat(kept.exists()).isFalse()
    }

    @Test
    fun `a photo without a board asks for the corners, and something else is no photo`() = runBlocking {
        val model = model()
        model.open(file("wall.jpg", createBitmap(300, 200).apply { eraseColor(Color.GRAY) }).toURI().toString())
        assertThat(model.seen().found).isNull()
        assertThat(model.seen().corners).hasSize(4)
        assertThat(model.cutOut(Square.parse("e4"), isTurned = false)).isNull()
        model.open(folder.newFile("text.jpg").apply { writeText("no picture") }.toURI().toString())
        model.state.first { it == PhotoUi.Unreadable }
        model.open("content://nobody/nothing")
        model.state.first { it == PhotoUi.Unreadable }
        Unit
    }

    @Test
    fun `a large photo is made smaller, and one that lies on its side is put upright`() = runBlocking {
        val large = file("large.jpg", createBitmap(4_000, 3_000).apply { eraseColor(Color.GREEN); for (x in 0 until 400) for (y in 0 until 400) setPixel(x, y, Color.RED) })
        ExifInterface(large).apply { setAttribute(ExifInterface.TAG_ORIENTATION, "${ExifInterface.ORIENTATION_ROTATE_90}"); saveAttributes() }
        val photo: Photo = store.take(large.toURI().toString())!!
        assertThat(photo.width to photo.height).isEqualTo(1_200 to 1_600)
        // What was at the upper left is at the upper right now.
        assertThat(Color.red(photo.pixels[40 * photo.width + photo.width - 40])).isGreaterThan(200)
        assertThat(Color.red(photo.pixels[40 * photo.width + 40])).isLessThan(60)
    }
}
