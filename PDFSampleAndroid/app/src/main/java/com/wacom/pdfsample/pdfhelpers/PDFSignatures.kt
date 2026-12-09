package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.annotations.Annotation
import com.wacom.pdf.sdk.annotations.FormField
import com.wacom.pdf.sdk.signature.Signature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.StringBuilder

class PDFSignatures {
    companion object {
        /**
         * Retrieve all signatures in the document
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param licenseContent license content
         * @return StringBuilder with signatures info
         */
        suspend fun getSignatures(ctx: Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
                try {
                    val file = File(uri.path ?: "")
                    if (!file.exists()) return@withContext sb

                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)

                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(ctx, pf)
                    } else {
                        PDFEngine.loadDocument(ctx, pf, password)
                    }


                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (page in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(page)
                            for (signature in pdfSdkEngine.signatures) {
                                sb.append("Signature Name : ${signature.name}\n")
                                sb.append("Sign Status : ${signature.signingStatus}\n")

                                if (signature.signingStatus == Signature.SigningStatus.NO_SIGNED) {
                                    sb.append("Signature Name : ${signature.name}\n")
                                    sb.append("page : ${page}\n")
                                } else {
                                    sb.append("Signature Name : ${signature.name}\n")
                                    val isValid =
                                        signature.signingStatus == Signature.SigningStatus.VALID ||
                                                signature.signingStatus == Signature.SigningStatus.UNKNOWN
                                    sb.append("Is Valid : $isValid\n")

                                    val hasUpdates =
                                        signature.signingStatus == Signature.SigningStatus.UNKNOWN
                                    sb.append("Has Updates : $hasUpdates\n")

                                    if (!isValid) {
                                        sb.append("Signature Corrupted \n")
                                    } else {
                                        sb.append(if (hasUpdates) "Document modified after the signature\n" else "Signature Valid \n")
                                    }
                                    sb.append("page : ${page}\n")
                                    sb.append("Signatory : ${signature.signatory}\n")
                                    sb.append("Reason : ${signature.reason}\n")
                                    sb.append("Contact : ${signature.contactInfo}\n")
                                    sb.append("Location : ${signature.location}\n")
                                    sb.append("Sign Date : ${signature.signingDate}\n")

                                    try {
                                        val metaData = signature.metaData
                                        if (metaData != null) {
                                            sb.append(
                                                "MetaData : ${
                                                    String(
                                                        metaData,
                                                        Charsets.UTF_8
                                                    )
                                                }\n"
                                            )
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                    sb.append("DigitalId : ${signature.certificateIssuer}\n")
                                }
                                sb.append("Annotation Rect : \n")
                                sb.append("Top : ${signature.rect.top}\n")
                                sb.append("Left : ${signature.rect.left}\n")
                                sb.append("Right : ${signature.rect.right}\n")
                                sb.append("Bottom : ${signature.rect.bottom}\n")
                                sb.append("------------------\n")
                            }
                            pdfSdkEngine.closePage()
                        }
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
         * Add an Empty Signature Field
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param rect rectangle area where create
         * @param signatureName signature field name
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun addNewSignatures(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            rect: RectF,
            signatureName: String,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    if (!file.exists()) return@withContext null

                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)

                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(ctx, pf)
                    } else {
                        PDFEngine.loadDocument(ctx, pf, password)
                    }


                    pdfSdkEngine.setLicense(licenseContent)

                    val data = try {
                        pdfSdkEngine.openPage(numPage)
                        pdfSdkEngine.createSignatureField(
                            signatureName,
                            numPage,
                            rect.left,
                            rect.bottom,
                            rect.right - rect.left,
                            rect.top - rect.bottom,
                            0
                        )
                        pdfSdkEngine.closePage()
                        pdfSdkEngine.saveDocument()
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            e.printStackTrace()
                            Toast.makeText(ctx, e.message, Toast.LENGTH_SHORT).show()
                        }
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    data
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(ctx, e.message, Toast.LENGTH_SHORT).show()
                    }
                    null
                }
            }
        }
    }
}
