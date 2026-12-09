package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.Bitmap
import android.graphics.RectF
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.annotations.FormField
import com.wacom.pdf.sdk.signature.CertificationLevel
import com.wacom.pdf.sdk.signature.Signature
import com.wacom.pdf.sdk.signature.SignatureData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFSignDoc {
    companion object {
        /**
         * Apply Signature to an existing Signature Field
         */
        suspend fun signExisting(
            context: Context,
            uri: Uri,
            password: String,
            signatureMetaData: String,
            signatureName: String,
            signInfo: Boolean,
            keyStore: Boolean,
            signatureImage: Bitmap,
            certificate: ByteArray?,
            certPass: String,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }

                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        var signature: Signature? = null
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            for (sign in pdfSdkEngine.signatures) {
                                if (sign.name.equals(signatureName)) {
                                    signature = sign
                                    break
                                }
                            }
                        }

                        if (signature != null) {
                            val signatureData = SignatureData()
                            signatureData.signatoryName = "Who Sign"
                            signatureData.signingReason = "Reason for Sign"

                            if (!pdfSdkEngine.isSigned) {
                                signatureData.certificationLevel =
                                    CertificationLevel.ADDING_ANNOTATIONS
                            }

                            signatureData.image = signatureImage
                            signatureData.isDrawSigObj = false
                            signatureData.fieldName = signature.name
                            signatureData.metaData = signatureMetaData
                            signatureData.rotation = pdfSdkEngine.pageRotation
                            signatureData.isDrawTextInfo = signInfo

                            var certificateData: ByteArray? = null
                            var certificatePass: String? = null
                            if (keyStore) {
                                // On Android, keystore signing would typically involve a callback
                                // signatureData.signExternal = ...
                            } else {
                                certificateData = certificate
                                certificatePass = certPass
                            }

                            pdfSdkEngine.signDocument(
                                signatureData,
                                certificateData,
                                certificatePass
                            )
                            pdfSdkEngine.closePage()
                            pdfSdkEngine.saveDocument()
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "The signature field does not exist",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            null
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                        }
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                    null
                }
            }
        }

        /**
         * Apply Signature to an existing Signature Field doing the rendering from fss
         */
        suspend fun signExistingAutoRendering(
            context: Context,
            uri: Uri,
            password: String,
            signatureMetaData: String,
            signatureName: String,
            signInfo: Boolean,
            keyStore: Boolean,
            fssData: String,
            certificate: ByteArray?,
            certPass: String,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }
                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        var signature: Signature? = null
                        for (i in 1..pdfSdkEngine.pageCount) {
                            pdfSdkEngine.openPage(i)
                            for (sign in pdfSdkEngine.signatures) {
                                if (sign.name.equals(signatureName)) {
                                    signature = sign
                                    break
                                }
                            }
                        }

                        if (signature != null) {
                            val signatureData = SignatureData()
                            signatureData.signatoryName = "Who Sign"
                            signatureData.signingReason = "Reason for Sign"
                            signatureData.signatureText = fssData

                            if (!pdfSdkEngine.isSigned) {
                                signatureData.certificationLevel =
                                    CertificationLevel.ADDING_ANNOTATIONS
                            }
                            signatureData.isDrawSigObj = true
                            signatureData.minInkWidth = 1.5f
                            signatureData.maxInkWidth = 3.5f
                            signatureData.inkColor = 0xFF000000.toInt() // Black
                            signatureData.fieldName = signature.name
                            signatureData.rotation = pdfSdkEngine.pageRotation
                            signatureData.isDrawTextInfo = signInfo
                            signatureData.metaData = signatureMetaData

                            var certificateData: ByteArray? = null
                            var certificatePass: String? = null
                            if (keyStore) {
                                // signatureData.signExternal = ...
                            } else {
                                certificateData = certificate
                                certificatePass = certPass
                            }

                            pdfSdkEngine.signDocument(
                                signatureData,
                                certificateData,
                                certificatePass
                            )
                            pdfSdkEngine.closePage()
                            pdfSdkEngine.saveDocument()
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    context,
                                    "The signature field does not exist",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            null
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                        }
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                    null
                }
            }
        }

        /**
         * Create a new Signature 
         */
        suspend fun signNewField(
            context: Context,
            uri: Uri,
            password: String,
            page: Int,
            signInfo: Boolean,
            signRect: RectF,
            keyStore: Boolean,
            signatureMetaData : String,
            signatureImage: Bitmap,
            certificate: ByteArray?,
            certPass: String,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }
                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        pdfSdkEngine.openPage(page)
                        val fieldName = "Signature_" + System.currentTimeMillis()
                        val signatureData = SignatureData()
                        signatureData.signatoryName = "Who Sign"
                        signatureData.signingReason = "Reason for Sign"

                        if (!pdfSdkEngine.isSigned) {
                            signatureData.certificationLevel = CertificationLevel.ADDING_ANNOTATIONS
                        }
                        signatureData.image = signatureImage
                        signatureData.isDrawSigObj = false
                        signatureData.fieldName = fieldName
                        signatureData.metaData = signatureMetaData
                        signatureData.rotation = pdfSdkEngine.pageRotation
                        signatureData.isDrawTextInfo = signInfo

                        var certificateData: ByteArray? = null
                        var certificatePass: String? = null
                        if (keyStore) {
                            // signatureData.signExternal = ...
                        } else {
                            certificateData = certificate
                            certificatePass = certPass
                        }

                        signatureData.fieldRect = signRect
                        pdfSdkEngine.signDocument(
                            signatureData,
                            certificateData,
                            certificatePass
                        )
                        pdfSdkEngine.closePage()
                        pdfSdkEngine.saveDocument()
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                        }
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                    null
                }
            }
        }

        /**
         * Create a new Signature doing the rendering from fss
         */
        suspend fun signNewAutoRenderingField(
            context: Context,
            uri: Uri,
            password: String,
            page: Int,
            signInfo: Boolean,
            signRect: RectF,
            keyStore: Boolean,
            signature: String,
            certificate: ByteArray?,
            certPass: String,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }
                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        pdfSdkEngine.openPage(page)
                        val fieldName = "Signature_1"

                        val signatureData = SignatureData()
                        signatureData.signatoryName = "Name Signer"
                        signatureData.signingReason = "Test Sign Pdf Lib"
                        signatureData.signatureText = signature

                        if (!pdfSdkEngine.isSigned) {
                            signatureData.certificationLevel = CertificationLevel.ADDING_ANNOTATIONS
                        }
                        signatureData.isDrawSigObj = true
                        signatureData.minInkWidth = 1.5f
                        signatureData.maxInkWidth = 3.5f
                        signatureData.inkColor = 0xFF000000.toInt()
                        signatureData.fieldName = fieldName
                        signatureData.rotation = pdfSdkEngine.pageRotation
                        signatureData.isDrawTextInfo = signInfo

                        var certificateData: ByteArray? = null
                        var certificatePass: String? = null
                        if (keyStore) {
                            // signatureData.signExternal = ...
                        } else {
                            certificateData = certificate
                            certificatePass = certPass
                        }

                        signatureData.fieldRect = signRect
                        pdfSdkEngine.signDocument(
                            signatureData,
                            certificateData,
                            certificatePass
                        )
                        pdfSdkEngine.closePage()
                        pdfSdkEngine.saveDocument()
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                        }
                        null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                    null
                }
            }
        }
    }
}
