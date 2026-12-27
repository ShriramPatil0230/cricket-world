package com.example.cricketworld.core.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import java.io.ByteArrayOutputStream
import kotlin.math.min

enum class ImageType(val maxWidth: Int, val maxHeight: Int, val targetSizeKb: Int) {
    AVATAR(512, 512, 100),
    TEAM_LOGO(512, 512, 150),
    BANNER(1600, 900, 200)
}

object ImageCompressor {

    /**
     * Resizes the input bitmap to fit within the max dimensions for [imageType]
     * while maintaining aspect ratio, then compresses it into WebP format aiming
     * for a size under targetSizeKb (100-200 KB).
     */
    fun compressImage(
        bitmap: Bitmap,
        imageType: ImageType = ImageType.TEAM_LOGO
    ): ByteArray {
        val scaledBitmap = scaleBitmapDown(bitmap, imageType.maxWidth, imageType.maxHeight)
        val format = getWebpFormat(hasAlpha = scaledBitmap.hasAlpha())

        var quality = 90
        val targetSizeBytes = imageType.targetSizeKb * 1024
        var byteArray: ByteArray

        do {
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(format, quality, outputStream)
            byteArray = outputStream.toByteArray()
            quality -= 10
        } while (byteArray.size > targetSizeBytes && quality >= 30)

        if (scaledBitmap != bitmap) {
            scaledBitmap.recycle()
        }

        return byteArray
    }

    /**
     * Compresses byte array of an existing image.
     */
    fun compressByteArray(
        data: ByteArray,
        imageType: ImageType = ImageType.TEAM_LOGO
    ): ByteArray {
        val bitmap = BitmapFactory.decodeByteArray(data, 0, data.size) ?: return data
        val compressed = compressImage(bitmap, imageType)
        bitmap.recycle()
        return compressed
    }

    /**
     * Scales bitmap to max width and height preserving aspect ratio.
     */
    fun scaleBitmapDown(bitmap: Bitmap, maxW: Int, maxH: Int): Bitmap {
        val originalWidth = bitmap.width
        val originalHeight = bitmap.height

        if (originalWidth <= maxW && originalHeight <= maxH) {
            return bitmap
        }

        val widthRatio = maxW.toFloat() / originalWidth
        val heightRatio = maxH.toFloat() / originalHeight
        val scaleRatio = min(widthRatio, heightRatio)

        val targetW = (originalWidth * scaleRatio).toInt()
        val targetH = (originalHeight * scaleRatio).toInt()

        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    @Suppress("DEPRECATION")
    private fun getWebpFormat(hasAlpha: Boolean): Bitmap.CompressFormat {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (hasAlpha) {
                Bitmap.CompressFormat.WEBP_LOSSLESS
            } else {
                Bitmap.CompressFormat.WEBP_LOSSY
            }
        } else {
            Bitmap.CompressFormat.WEBP
        }
    }
}
