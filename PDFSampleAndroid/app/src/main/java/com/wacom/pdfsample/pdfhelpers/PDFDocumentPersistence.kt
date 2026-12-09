package com.wacom.pdfsample.pdfhelpers

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class PDFDocumentPersistence {
    companion object{
        fun saveToDownloads(context: Context, byteArray: ByteArray, fileName: String, mimeType: String = "application/pdf") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }

                val uri =
                    context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: return

                try {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(byteArray)
                    }

                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)

                    // Toast.makeText(context, "Saved to Downloads", Toast.LENGTH_SHORT).show()
                } catch (e: IOException) {
                    e.printStackTrace()
                    // clean up
                    context.contentResolver.delete(uri, null, null)
                }
            } else {
                // Legacy way – Android 9 and below
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(dir, fileName)

                try {
                    FileOutputStream(file).use { fos ->
                        fos.write(byteArray)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }
}