package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Base64
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.hash.HashType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.StringBuilder

class PDFHashHalper {
    companion object {
        /**
         * Retrieve the pdf hash usable for the signature binding
         *
         * @param fileName pdf file name
         * @param password pdf open password
         * @param licenseContent license content
         * @return string builder with hash info
         */
        suspend fun getHash(ctx : Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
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
                        val documentHash = pdfSdkEngine.getDocumentHash(HashType.SHA512)
                        val b64 = Base64.encodeToString(documentHash.data, Base64.NO_WRAP)
                        sb.append("Hash : Type - ")
                        sb.append(documentHash.type)
                        sb.append(" - Doc Lenght: ")
                        sb.append(documentHash.documentLength)
                        sb.append(" - Data: ")
                        sb.append(b64)
                    } catch (e: Exception) {
                        sb.setLength(0)
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid :").append(e.message)
                        }
                        e.printStackTrace()
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    return@withContext sb
                } catch (e: Exception) {
                    sb.setLength(0)
                    e.printStackTrace()
                    return@withContext sb
                }
            }
        }
    }
}
