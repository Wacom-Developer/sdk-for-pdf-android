package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFNumberOfPagesHelper {
    companion object {
        /**
         * Return the number of pages contained in a pdf
         *
         * @param fileName pdf file name
         * @param password pdf open password
         * @param licenseContent license content
         * @return number of pages
         */
        suspend fun getNumPages(ctx : Context, uri: Uri, password: String, licenseContent: String): Int {
            return withContext(Dispatchers.IO) {
                var numPages = 0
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
                        numPages = pdfSdkEngine.pageCount
                    } catch (e: Exception) {
                        numPages = 0
                        e.printStackTrace()
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    return@withContext numPages
                } catch (e: Exception) {
                    numPages = 0
                    e.printStackTrace()
                    return@withContext numPages
                }
            }
        }
    }
}
