package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.forms.DateField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date

class PDFDateField {
    companion object {
        /**
         * Add A Datefield to the Pdf
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param rectDtField rectangle area where create
         * @param dateName DateField Name
         * @param dateFormat Date Format to use
         * @param dtValue Data Text that doesn't respect data format
         * @param timestamp Data Text that respect data format
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun addDateField(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            rectDtField: RectF,
            dateName: String,
            dateFormat: String,
            dtValue: String?,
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
                        val dateField = DateField()
                        dateField.name = dateName
                        dateField.dateFormat = dateFormat
                        if (dtValue != null) {
                            dateField.text = dtValue // It doesn't take in account date format
                        } else {
                            dateField.setDate(Date()) // Take in account data format
                        }
                        dateField.setRect(
                            rectDtField.left,
                            rectDtField.bottom,
                            rectDtField.right,
                            rectDtField.top
                        )
                        pdfSdkEngine.addFormFieldToDocument(dateField)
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
         * Update the DateField Value
         *
         * @param ctx context
         * @param uri pdf uri
         * @param password pdf open password
         * @param numPage page number
         * @param dateName DateField Name to be updated
         * @param dateFormat Date Format to use
         * @param dtValue Data Text that doesn't respect data format
         * @param timestamp Data Text that respect data format
         * @param licenseContent license content
         * @return pdf updated byte array
         */
        suspend fun updateDateField(
            ctx: Context,
            uri: Uri,
            password: String,
            numPage: Int,
            dateName: String,
            dateFormat: String,
            dtValue: String?,
            timestamp: Long,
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
                        val dateField = pdfSdkEngine.getFormField(dateName) as? DateField
                        if (dateField != null) {
                            dateField.let {
                                it.setDateFormat(dateFormat)
                                if (dtValue != null) {
                                    it.text = dtValue // It doesn't take in account date format
                                } else {
                                    it.setDate(Date(timestamp)) // Take in account data format
                                }
                            }
                            pdfSdkEngine.closePage()
                            pdfSdkEngine.saveDocument()
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(ctx, "Date Field not found", Toast.LENGTH_SHORT)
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
