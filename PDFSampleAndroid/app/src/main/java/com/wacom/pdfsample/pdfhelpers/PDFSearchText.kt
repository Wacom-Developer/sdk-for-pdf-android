package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.search.TextSearch
import com.wacom.pdf.sdk.search.TextSearchInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.StringBuilder

class PDFSearchText {
    companion object {
        /**
         * Find in the pdf text and provide the text bound
         *
         * @param context context
         * @param uri pdf uri
         * @param password pdf open password
         * @param textToFind text to search
         * @param caseSensitive boolean for taking into account case sensitivity
         * @param wholeWord find complete word
         * @param onlyFirst find only the first
         * @param licenseContent license content
         * @return StringBuilder with found text info
         */
        suspend fun getTextArea(
            context: Context,
            uri: Uri,
            password: String,
            textToFind: String,
            caseSensitive: Boolean,
            wholeWord: Boolean,
            onlyFirst: Boolean,
            licenseContent: String
        ): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
                try {
                    val file = File(uri.path ?: "")
                    if (!file.exists()) return@withContext sb

                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }

                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        val textSearch: TextSearch =
                            pdfSdkEngine.findText(textToFind, caseSensitive, wholeWord, onlyFirst)
                        var textSearchInfo: TextSearchInfo = textSearch.next
                        while (!textSearchInfo.isInvalid) {
                            var left = Float.MAX_VALUE
                            var right = 0f
                            var top = 0f
                            var bottom = Float.MAX_VALUE

                            val rects = textSearchInfo.textSearchRects
                            for (rect in rects) {
                                if (rect.left < left) left = rect.left
                                if (rect.right > right) right = rect.right
                                if (rect.bottom < bottom) bottom = rect.bottom
                                if (rect.top > top) top = rect.top
                            }

                            sb.append("Text Found at Page :${textSearchInfo.pageNum}\n")
                            sb.append("Text Occurrence :${textSearchInfo.occurence}\n")
                            sb.append("Text Rect :\n")
                            sb.append("top : $top\n")
                            sb.append("left : $left\n")
                            sb.append("right : $right\n")
                            sb.append("bottom : $bottom\n")
                            sb.append("-----------\n")

                            textSearchInfo = textSearch.next
                        }
                    } catch (e: Exception) {
                        sb.setLength(0)
                        if (e.message?.contains("License", ignoreCase = true) == true) {
                            sb.append("License Invalid :").append(e.message).append("\n")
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
