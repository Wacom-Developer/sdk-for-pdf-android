package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.forms.TextField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFTextField {
    companion object {
        /**
         * Add A Text Box to the Pdf
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param rectTextField rectangle area where create
         * @param fieldName TextField Name
         * @param fieldValue TextField Value
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun addTextField(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            rectTextField: RectF,
            fieldName: String,
            fieldValue: String,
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
                        val textField = TextField()
                        textField.name = fieldName
                        textField.text = fieldValue
                        textField.setRect(
                            rectTextField.left,
                            rectTextField.bottom,
                            rectTextField.right,
                            rectTextField.top
                        )

                        pdfSdkEngine.addFormFieldToDocument(textField)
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
                        Toast.makeText(ctx, e.message, Toast.LENGTH_SHORT).show()
                        e.printStackTrace()
                    }
                    null
                }
            }
        }

        /**
         * Update the TextField Value
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param fieldName TextField Name to be updated
         * @param fieldValue New TextField Value
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun updateTextField(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            fieldName: String,
            fieldValue: String,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path ?: "")
                    if (!file.exists()) return@withContext null

                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
                    val pdfSdkEngine = PDFEngine.loadDocument(ctx, pf, password)

                    pdfSdkEngine.setLicense(licenseContent)

                    val data = try {
                        pdfSdkEngine.openPage(numPage)
                        val textField = pdfSdkEngine.getFormField(fieldName) as? TextField
                        if (textField != null) {
                            textField.let {
                                it.text = fieldValue
                                it.value = fieldValue
                            }
                            pdfSdkEngine.closePage()
                            pdfSdkEngine.saveDocument()
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(ctx, "Text Field not found", Toast.LENGTH_SHORT)
                                    .show()
                            }
                            null
                        }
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
