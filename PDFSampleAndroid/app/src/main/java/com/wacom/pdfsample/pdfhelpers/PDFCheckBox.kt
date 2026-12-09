package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.forms.CheckBoxField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFCheckBox {
    companion object {
        /**
         * Add a CheckBox to the Pdf
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param rectChkBox rectangle area where create
         * @param chkName CheckBox Name
         * @param chkValue Value when selected
         * @param selected If must be checked or not
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun addCheckBox(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            rectChkBox: RectF,
            chkName: String,
            chkValue: String,
            selected: Boolean,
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
                        val checkBoxField = CheckBoxField()
                        checkBoxField.name = chkName
                        checkBoxField.value = chkValue
                        checkBoxField.setCheck(selected)
                        checkBoxField.setRect(
                            rectChkBox.left,
                            rectChkBox.bottom,
                            rectChkBox.right,
                            rectChkBox.top
                        )

                        pdfSdkEngine.addFormFieldToDocument(checkBoxField)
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

        /**
         * Update CheckBox
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param fieldName CheckBox Name
         * @param selected If must be checked or not
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun updateCheckBox(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            fieldName: String,
            selected: Boolean,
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
                        val checkBoxField = pdfSdkEngine.getFormField(fieldName) as? CheckBoxField
                        if (checkBoxField != null) {
                            checkBoxField?.let {
                                it.setCheck(selected)
                            }
                            pdfSdkEngine.closePage()
                            pdfSdkEngine.saveDocument()
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(ctx, "Check Box not found", Toast.LENGTH_SHORT)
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
