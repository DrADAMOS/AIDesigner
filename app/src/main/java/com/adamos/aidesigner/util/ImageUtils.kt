package com.adamos.aidesigner.util

import android.content.Context
import android.graphics.*
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageUtils {

    /**
     * Compress and resize image from Uri to base64 string
     */
    fun uriToBase64(
        context: Context,
        uri: Uri,
        maxDimension: Int = Constants.MAX_IMAGE_DIMENSION,
        quality: Int = 85
    ): String {
        val bitmap = uriToBitmap(context, uri) ?: return ""
        val resized = resizeBitmap(bitmap, maxDimension)
        return bitmapToBase64(resized, quality)
    }

    /**
     * Convert Uri to Bitmap
     */
    fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Resize bitmap maintaining aspect ratio
     */
    fun resizeBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val ratio = minOf(maxDimension.toFloat() / width, maxDimension.toFloat() / height)

        if (ratio >= 1f) return bitmap

        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Convert Bitmap to Base64 string
     */
    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 85): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    /**
     * Base64 data URI prefix for API calls
     */
    fun base64ToDataUri(base64: String, format: String = "jpeg"): String {
        return "data:image/$format;base64,$base64"
    }

    /**
     * Save bitmap to local file and return Uri
     */
    fun saveBitmapToFile(
        context: Context,
        bitmap: Bitmap,
        filename: String = "design_${UUID.randomUUID()}.jpg"
    ): Uri? {
        return try {
            val file = File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), filename)
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
            outputStream.flush()
            outputStream.close()

            androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Create a fabric swatch preview (circular crop for UI)
     */
    fun createCircularSwatch(bitmap: Bitmap, size: Int): Bitmap {
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)

        val scaled = Bitmap.createScaledBitmap(bitmap, size, size, true)
        canvas.drawBitmap(scaled, 0f, 0f, paint)

        return output
    }
}