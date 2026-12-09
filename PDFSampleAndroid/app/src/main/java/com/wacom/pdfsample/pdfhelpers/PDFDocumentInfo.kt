package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.StringBuilder

class PDFDocumentInfo {
    companion object {
        /**
         * Provide all document informations
         *
         * @param fileName pdf file name
         * @param password pdf open password
         * @param licenseContent license content
         * @return string builder with document info
         */
        suspend fun getDocumentInfo(ctx : Context, uri: Uri,password: String, licenseContent: String): StringBuilder {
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
                        val docInfo = pdfSdkEngine.documentInfo
                        sb.append("Title : ${docInfo.title}\n")
                        sb.append("Subject : ${docInfo.subject}\n")
                        sb.append("Author : ${docInfo.author}\n")
                        sb.append("creator : ${docInfo.creator}\n")
                        sb.append("Creation Date : ${docInfo.creationDate}\n")
                        sb.append("Version : ${docInfo.version}\n")
                        sb.append("Encripted : ${docInfo.isEncrypted}\n")
                        sb.append("Encription Level : ${docInfo.encryptionLevel}\n")
                        sb.append("Keywords : ${docInfo.keywords}\n")
                        sb.append("Mod Date : ${docInfo.modDate}\n")
                        sb.append("Own Pwd Required : ${docInfo.hasOwnerPassword()}\n")
                        sb.append("User Pwd Required : ${docInfo.hasUserPassword()}\n")
                        sb.append("Producer : ${docInfo.producer}\n")
                    } catch (e: Exception) {
                        sb.setLength(0)
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid : ${e.message}\n")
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

        /**
         * Tell if Pdf is Signed or Not
         *
         * @param fileName pdf file name
         * @param password pdf open password
         * @param licenseContent license content
         * @return string builder with signed status
         */
        suspend fun isSigned(ctx : Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
                try {
                    val file = File(uri.path)
                    val pf = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                    val pdfSdkEngine = PDFEngine.loadDocument(ctx, pf, password)

                    pdfSdkEngine.setLicense(licenseContent)
                    try {
                        sb.append("Pdf Is Signed : ${pdfSdkEngine.isSigned}\n")
                    } catch (e: Exception) {
                        sb.setLength(0)
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid : ${e.message}\n")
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
