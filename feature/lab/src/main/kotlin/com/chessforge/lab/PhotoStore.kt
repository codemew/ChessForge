package com.chessforge.lab

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import com.chessforge.vision.Photo
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Photos of boards, in a place that no other app can see and that is not backed up. They are deleted when the page is closed. */
class PhotoStore(private val context: Context) : PhotoFiles {
    private val kept get() = File(folder(context), "board.jpg")

    override suspend fun take(address: String): Photo? = withContext(Dispatchers.IO) {
        try {
            val bitmap = upright(address.toUri()) ?: return@withContext null
            kept.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            bitmap.toPhoto()
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            // The other app has not allowed it after all.
            null
        } finally {
            // As large as the camera makes them, and no longer needed.
            taken(context).delete()
        }
    }

    override suspend fun last(): Photo? = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(kept.path)?.toPhoto() }

    override fun forget() {
        kept.delete()
    }

    override fun drawable(photo: Photo): ImageBitmap = createBitmap(photo.width, photo.height).apply {
        setPixels(IntArray(photo.pixels.size) { photo.pixels[it] or OPAQUE }, 0, photo.width, 0, 0, photo.width, photo.height)
    }.asImageBitmap()

    private fun upright(source: Uri): Bitmap? {
        fun <T> read(use: (java.io.InputStream) -> T): T = (context.contentResolver.openInputStream(source) ?: throw IOException("$source")).use(use)
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        read { BitmapFactory.decodeStream(it, null, size) }
        if (size.outWidth <= 0 || size.outHeight <= 0) return null
        // Half, a quarter and so on, for as long as enough is left.
        val step = generateSequence(1) { it * 2 }.takeWhile { max(size.outWidth, size.outHeight) / it >= SIDE }.lastOrNull() ?: 1
        val large = read { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = step }) } ?: return null
        val turn = read { ExifInterface(it).rotationDegrees }
        val scale = (SIDE.toDouble() / max(large.width, large.height)).coerceAtMost(1.0)
        val small = if (scale < 1) large.scale((large.width * scale).toInt().coerceAtLeast(1), (large.height * scale).toInt().coerceAtLeast(1)) else large
        return if (turn == 0) small else Bitmap.createBitmap(small, 0, 0, small.width, small.height, Matrix().apply { postRotate(turn.toFloat()) }, true)
    }

    private fun Bitmap.toPhoto() = Photo(width, height, IntArray(width * height).also { getPixels(it, 0, width, 0, 0, width, height) })

    internal companion object {
        /** A square of the board then is still about a hundred pixels wide. */
        private const val SIDE = 1_600
        private const val OPAQUE = 0xFF shl 24

        fun folder(context: Context) = File(context.cacheDir, "photos").apply { mkdirs() }

        /** Always the same one, so that it is found again if Android closes the app while the camera is open. */
        fun taken(context: Context) = File(folder(context), "taken.jpg")
    }
}

/** Ways to a photo. Neither needs a permission: Android's own camera takes it, and its own gallery hands over only the one that is chosen. */
internal class PhotoSources(val take: (() -> Unit)?, val choose: () -> Unit)

@Composable
internal fun rememberPhotoSources(onPhoto: (address: String) -> Unit): PhotoSources {
    val context = LocalContext.current
    val found by rememberUpdatedState(onPhoto)
    val camera = rememberLauncherForActivityResult(TakePicture()) { isTaken -> if (isTaken) found("${PhotoStore.taken(context).toUri()}") }
    val gallery = rememberLauncherForActivityResult(PickVisualMedia()) { chosen -> if (chosen != null) found("$chosen") }
    fun open(start: () -> Unit) = try {
        start()
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.lab_photo_no_app, Toast.LENGTH_LONG).show()
    }
    return remember(context, camera, gallery) {
        PhotoSources(
            take = { open { camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.photos", PhotoStore.taken(context))) } }.takeIf { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) },
            choose = { open { gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) } },
        )
    }
}
