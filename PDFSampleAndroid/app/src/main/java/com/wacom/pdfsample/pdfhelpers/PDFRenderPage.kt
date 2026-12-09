package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import java.io.File
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PDFRenderPage {
    companion object {
        /**
         * Render pdf page as image
         * Ratio is not respected, image will be scratch if size provided doesn't respect the ratio
         *
         * @param ctx context
         * @param uri pdf uri
         * @param pageNum page number
         * @param renderAnnot if render pdf annotation or not
         * @param imageWidth image width
         * @param imageHeight image height
         * @return image data byte array or null
         */
        suspend fun getPageImage(
            ctx: Context,
            uri: Uri,
            password: String,
            pageNum: Int,
            renderAnnot: Boolean,
            imageWidth: Int = 0,
            imageHeight: Int = 0,
            license: String
        ): Bitmap? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    if (!file.exists()) return@withContext null

                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)

                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(ctx, pf)
                    } else {
                        PDFEngine.loadDocument(ctx, pf, password)
                    }


                    pdfSdkEngine.setLicense(license)

                    val image = try {
                        pdfSdkEngine.openPage(pageNum)
                        val pdfWidth = pdfSdkEngine.pageWidth.toInt()
                        val pdfHeight = pdfSdkEngine.pageHeight.toInt()

                        val finalWidth = if (imageWidth <= 0) pdfWidth else imageWidth
                        val finalHeight = if (imageHeight <= 0) pdfHeight else imageHeight

                        val bitmap = createBitmap(finalWidth, finalHeight)
                        Log.d("div", "$finalWidth $finalHeight")
                        pdfSdkEngine.renderPageBitmap(
                            bitmap,
                            0,
                            0,
                            bitmap.width,
                            bitmap.height,
                            renderAnnot
                        )

                        bitmap
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(ctx, e.message, Toast.LENGTH_SHORT).show()
                            e.printStackTrace()
                        }
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    image
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
        }
    }
}
