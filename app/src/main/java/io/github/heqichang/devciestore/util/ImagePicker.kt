package io.github.heqichang.devciestore.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImagePicker {

    private const val FILENAME_PREFIX = "device_"
    private const val FILENAME_SUFFIX = ".jpg"
    private const val MAX_IMAGE_SIZE = 1024
    private const val COMPRESS_QUALITY = 80

    fun createImageFile(context: Context): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(
            "$FILENAME_PREFIX${timeStamp}_",
            FILENAME_SUFFIX,
            storageDir
        )
    }

    fun getImageUri(context: Context, photoFile: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    fun copyImageToPrivateDir(context: Context, sourceUri: Uri): String? {
        return try {
            val photoFile = createImageFile(context)
            val inputStream: InputStream? = context.contentResolver.openInputStream(sourceUri)
            val outputStream = FileOutputStream(photoFile)

            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }

            val compressedFile = compressImage(photoFile)
            compressedFile?.absolutePath ?: photoFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun compressImage(file: File): File? {
        return try {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null

            val width = bitmap.width
            val height = bitmap.height

            val scaleFactor = if (width > height) {
                MAX_IMAGE_SIZE.toFloat() / width
            } else {
                MAX_IMAGE_SIZE.toFloat() / height
            }

            if (scaleFactor >= 1f) {
                return file
            }

            val scaledWidth = (width * scaleFactor).toInt()
            val scaledHeight = (height * scaleFactor).toInt()

            val scaledBitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)

            val outputStream = FileOutputStream(file)
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESS_QUALITY, outputStream)
            outputStream.flush()
            outputStream.close()

            bitmap.recycle()
            scaledBitmap.recycle()

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteImageFile(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        return try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            } else {
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getFileNameFromPath(path: String?): String {
        if (path.isNullOrBlank()) return ""
        return try {
            val file = File(path)
            file.name
        } catch (e: Exception) {
            ""
        }
    }
}
