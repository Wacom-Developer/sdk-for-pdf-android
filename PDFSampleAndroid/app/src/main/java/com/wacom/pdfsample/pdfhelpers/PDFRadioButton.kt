package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.forms.RadioButtonField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFRadioButton {
    companion object {
        /**
         * Add a RadioButton to the Pdf
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param rectRadio rectangle area where create
         * @param group Radio Group
         * @param radioElement Radio Element Value
         * @param selected If must be selected or not
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun addRadioButton(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            rectRadio: RectF,
            group: String,
            radioElement: String,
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
                        var radioButtonField = pdfSdkEngine.getFormField(group) as? RadioButtonField
                        if (radioButtonField == null) {
                            radioButtonField = RadioButtonField()
                            radioButtonField.name = group
                            radioButtonField.addOption(
                                radioElement,
                                rectRadio,
                                selected
                            )
                            pdfSdkEngine.addFormFieldToDocument(radioButtonField)
                        } else {
                            radioButtonField.addOption(radioElement, rectRadio, selected)
                        }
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
         * Select a RadioButton element
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param groupName Radio Group
         * @param value Radio Element Value
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun updateRadioButton(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            groupName: String,
            value: String,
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
                        val radioButtonField =
                            pdfSdkEngine.getFormField(groupName) as? RadioButtonField
                        if (radioButtonField != null) {
                            radioButtonField.selectValue(value)
                            pdfSdkEngine.closePage()
                            pdfSdkEngine.saveDocument()
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(ctx, "Radio Button not found", Toast.LENGTH_SHORT)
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
