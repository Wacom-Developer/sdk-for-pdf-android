package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.annotations.Annotation
import com.wacom.pdf.sdk.annotations.FormField
import com.wacom.pdf.sdk.forms.CheckBoxField
import com.wacom.pdf.sdk.forms.DateField
import com.wacom.pdf.sdk.forms.RadioButtonField
import com.wacom.pdf.sdk.forms.TextField
import com.wacom.pdf.sdk.signature.Signature
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.StringBuilder
import java.util.Arrays

class PDFFormFields {
    companion object {
        /**
         * Explain how to retrieve all type of FormFields
         */
        suspend fun getAllFormFields(context: Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
                try {
                    val file = File(uri.path)
                    val pf = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )

                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }

                    pdfSdkEngine.setLicense(licenseContent)
                    try {
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            sb.append("Page : $i\n")
                            val annotations = pdfSdkEngine.annotations
                            sb.append("Annotations : ${annotations.size}\n")
                            for (annotation in annotations) {
                                val annType = annotation.annotationType
                                sb.append("AnnotationType : $annType\n")

                                if (annType == Annotation.AnnotationType.FORM_FIELD) {
                                    sb.append("Annotation Name : ${annotation.name}\n")
                                    val formField = annotation as FormField
                                    sb.append("Form Field : ${formField.formType}\n")
                                    when (formField.formType) {
                                        FormField.FormType.TEXTFIELD -> {
                                            val textField = formField as TextField
                                            sb.append("\n")
                                            sb.append("textField Field Name : ${textField.name}\n")
                                            sb.append("textField Field Value : ${textField.value}\n")
                                        }

                                        FormField.FormType.CHECKBOX -> {
                                            val chkBox = formField as CheckBoxField
                                            sb.append("\n")
                                            sb.append("chkBox  Name : ${chkBox.name}\n")
                                            sb.append("chkBox  Value : ${chkBox.value}\n")
                                            sb.append("chkBox  Checked : ${chkBox.isChecked}\n")
                                        }

                                        FormField.FormType.RADIOBUTTON -> {
                                            val radioButton = formField as RadioButtonField
                                            sb.append("\n")
                                            sb.append("Radio  Group : ${radioButton.name}\n")
                                            sb.append("Values : ${Arrays.toString(radioButton.optionsValue)}\n")
                                            sb.append("Selected Value : ${radioButton.selectedValue()}\n")
                                        }

                                        FormField.FormType.SIGNATURE -> {
                                            val signature = formField as Signature
                                            sb.append("\n")
                                            sb.append("Signature  Name : ${signature.name}\n")
                                            sb.append("Signature  Status : ${signature.signingStatus}\n")
                                        }

                                        FormField.FormType.DATE_FIELD -> {
                                            val dateField = formField as DateField
                                            sb.append("\n")
                                            sb.append("Date Name : ${dateField.name}\n")
                                            sb.append("Date  Value  : ${dateField.text}\n")
                                            sb.append("Date  Value  : ${dateField.value}\n")
                                        }

                                        else -> {
                                            sb.append("Form Field Name : ${formField.name}\n")
                                            sb.append("Form Field Value : ${formField.value}\n")
                                        }
                                    }
                                    sb.append("Mandatory : ${formField.isRequired}\n")
                                    sb.append("Annotation Rect : \n")
                                    sb.append("Top : ${annotation.rect.top}\n")
                                    sb.append("Left : ${annotation.rect.left}\n")
                                    sb.append("Right : ${annotation.rect.right}\n")
                                    sb.append("Bottom : ${annotation.rect.bottom}\n")
                                    sb.append("------------------\n")
                                }
                            }
                            pdfSdkEngine.closePage()
                            sb.append("===================================\n")
                        }
                    } catch (e: Exception) {
                        sb.clear()
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid : ").append(e.message).append("\n")
                        } else {
                            e.printStackTrace()
                        }
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }

                } catch (e: Exception) {
                    sb.clear()
                    e.printStackTrace()
                }
                return@withContext sb
            }
        }

        /**
         * Method for find a FormField in the document
         */
        suspend fun getFormField(context: Context, uri: Uri, password: String, licenseContent: String, formFieldName: String): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
                try {
                    val file = File(uri.path)
                    val pf = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )

                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }

                    pdfSdkEngine.setLicense(licenseContent)
                    try {
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            val formField = pdfSdkEngine.getFormField(formFieldName)
                            if (formField != null) {
                                sb.append("Found Form Field :")
                                sb.append(formField.name)
                                sb.append("\n")
                                sb.append("-----------\n")
                                //cast to your field type if you are looking for Signature field or TextBox etc...
                                // Es :
                                //val textField = formField as TextField
                                break
                            }
                            pdfSdkEngine.closePage()
                        }
                    } catch (e: Exception) {
                        sb.clear()
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid : ").append(e.message).append("\n")
                        } else {
                            e.printStackTrace()
                        }
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }

                } catch (e: Exception) {
                    sb.clear()
                    e.printStackTrace()
                }
                return@withContext sb
            }
        }

        /**
         * Method for remove a FormField in the document
         */
        suspend fun removeFormField(context: Context, uri: Uri, password: String, licenseContent: String, formFieldName: String): ByteArray? {
            return withContext(Dispatchers.IO) {
                var data: ByteArray? = null
                try {
                    val file = File(uri.path)
                    val pf = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY
                    )
                    val pdfSdkEngine = PDFEngine.loadDocument(context, pf, password)
                    pdfSdkEngine.setLicense(licenseContent)
                    try {
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            val formField = pdfSdkEngine.getFormField(formFieldName)
                            if (formField != null) {
                                formField.remove(password)
                                break
                            }
                            pdfSdkEngine.closePage()
                        }
                        data = pdfSdkEngine.saveDocument()
                    } catch (e: Exception) {
                        data = null
                        e.printStackTrace()
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }

                } catch (e: Exception) {
                    data = null
                    e.printStackTrace()
                }
                return@withContext data
            }
        }
    }
}
