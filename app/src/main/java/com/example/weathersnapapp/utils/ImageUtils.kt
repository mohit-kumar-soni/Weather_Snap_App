package com.example.weathersnapapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream

object ImageUtils {
    fun compressImage(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (bitmap == null) {
                Log.e("ImageUtils", "Failed to decode bitmap from URI: $uri")
                return null
            }
            
            val compressedFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
            FileOutputStream(compressedFile).use { out ->
                // 80% quality par compress kar rahe hain
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                out.flush()
            }
            
            compressedFile
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error compressing image", e)
            null
        }
    }

    fun getFileSize(file: File): Long {
        return if (file.exists()) file.length() else 0
    }
}
