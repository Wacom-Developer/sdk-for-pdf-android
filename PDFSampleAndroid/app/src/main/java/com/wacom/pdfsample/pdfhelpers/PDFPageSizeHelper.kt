package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Size
import com.wacom.pdf.sdk.PDFEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

class PDFPageSizeHelper {
    companion object {
        /**
         * Provide the page Size
         *
         * @param fileName pdf file name
         * @param password pdf open password
         * @param licenseContent license content
         * @return list of page sizes
         */
        suspend fun getPagesSize(ctx : Context, uri: Uri, password: String, licenseContent: String): List<Size> {
            return withContext(Dispatchers.IO) {
                val pagesSize = mutableListOf<Size>()
                try {
                    val file = File(uri.path)
                    val pf = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )

                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(ctx, pf)
                    } else {
                        PDFEngine.loadDocument(ctx, pf, password)
                    }


                    pdfSdkEngine.setLicense(licenseContent)
                    try {
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            val width = pdfSdkEngine.pageWidth.toInt()
                            val height = pdfSdkEngine.pageHeight.toInt()
                            pagesSize.add(Size(width, height))
                            pdfSdkEngine.closePage()
                        }
                    } catch (e: Exception) {
                        pagesSize.clear()
                        e.printStackTrace()
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    return@withContext pagesSize
                } catch (e: Exception) {
                    pagesSize.clear()
                    e.printStackTrace()
                    return@withContext pagesSize
                }
            }
        }
    }
}
