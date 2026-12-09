package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.encryption.DocumentPermission
import com.wacom.pdf.sdk.signature.CertificationLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.Exception
import java.lang.StringBuilder

class PDFFilePermission {
    companion object {
        /**
         * Explain how to use certification level and document permission
         *
         * @param fileName pdf file name
         * @param password user pdf password
         * @param licenseContent license content
         * @return
         */
        suspend fun determineFilePermissions(ctx : Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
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
                        val certifyLevel = when (pdfSdkEngine.certificationLevel) {
                            CertificationLevel.NO_CHANGES_ALLOWED -> 1
                            CertificationLevel.FILLING_FORMS -> 2
                            CertificationLevel.ADDING_ANNOTATIONS -> 3
                            else -> 0
                        }

                        var canSign = certifyLevel == 0 || certifyLevel == 3
                        var canSignPreDefined = canSign || certifyLevel == 2
                        var canDraw = certifyLevel == 0 || certifyLevel == 3
                        var canComment = certifyLevel == 0 || certifyLevel == 3
                        var canFormFill =
                            certifyLevel == 0 || certifyLevel == 2 || certifyLevel == 3
                        var canPrint = true
                        var canPrintHQ = true

                        val documentInfo = pdfSdkEngine.documentInfo
                        val permissions = pdfSdkEngine.permissions
                        if (documentInfo.isEncrypted) {
                            canSign = canSign && pdfSdkEngine.isSigningAllowed
                            canSignPreDefined =
                                canSignPreDefined && pdfSdkEngine.isFormFillingAllowed || pdfSdkEngine.isAnnotationAllowed || permissions.contains(
                                    DocumentPermission.MODIFY_DOCUMENT
                                )

                            canSignPreDefined =
                                canSignPreDefined && pdfSdkEngine.isFormFillingAllowed || pdfSdkEngine.isAnnotationAllowed || permissions.contains(
                                    DocumentPermission.MODIFY_DOCUMENT
                                )

                            canDraw = canDraw && pdfSdkEngine.isAnnotationAllowed
                            canComment = canComment && pdfSdkEngine.isAnnotationAllowed

                            canFormFill =
                                canFormFill && pdfSdkEngine.isFormFillingAllowed || pdfSdkEngine.isAnnotationAllowed || permissions.contains(
                                    DocumentPermission.MODIFY_DOCUMENT
                                )

                            canPrint = canPrint && permissions.contains(
                                DocumentPermission.PRINT
                            )
                            canPrintHQ = canPrintHQ && permissions.contains(
                                DocumentPermission.PRINT_HIGH_RESOLUTION
                            )
                        }
                        val canAddSigArea = canSign && !pdfSdkEngine.isSigned

                        sb.append("CanSign : $canSign\n")
                        sb.append("CanSignPreDefined : $canSignPreDefined\n")
                        sb.append("CanDraw : $canDraw\n")
                        sb.append("CanComment : $canComment\n")
                        sb.append("CanFormFill : $canFormFill\n")
                        sb.append("CanPrint : $canPrint\n")
                        sb.append("CanPrintHQ : $canPrintHQ\n")
                        // Note: C# version calculates CanAddSigArea but doesn't append it. We are appending it.
                        sb.append("CanAddSigArea : $canAddSigArea\n")

                    } catch (e: Exception) {
                        sb.setLength(0)
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid : ${e.message}\n")
                        }
                        e.printStackTrace()
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                } catch (e: Exception) {
                    sb.setLength(0)
                    e.printStackTrace()
                }
                return@withContext sb
            }
        }
    }
}
