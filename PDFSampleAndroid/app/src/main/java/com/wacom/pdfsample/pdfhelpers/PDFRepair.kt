package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File


class PDFRepair {
    companion object {
        /**
         * if pdf is corrupted will be repaired
         *
         * @param fileName pdf file name
         * @param password pdf open password
         * @param licenseContent license content
         * @return repaired byte array or null
         */
        suspend fun getFileRepaired(ctx : Context, uri: Uri, password: String, licenseContent: String): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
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
                    val repaired = try {
                        false
                        ByteArray(0)
            //                    pdfSdkEngine.repairDocument() // TODO Repair is missing from the engine
                    } catch (e: Exception) {
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    repaired
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
        }
    }
}
