package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.annotations.Annotation
import com.wacom.pdf.sdk.annotations.StickyNoteAnnotation
import com.wacom.pdf.sdk.annotations.freeink.FreeInkAnnotation
import com.wacom.pdf.sdk.annotations.freeink.FreeInkPath
import com.wacom.pdf.sdk.annotations.link.ActionType
import com.wacom.pdf.sdk.annotations.link.LinkActionGoTo
import com.wacom.pdf.sdk.annotations.link.LinkActionLaunch
import com.wacom.pdf.sdk.annotations.link.LinkActionNamed
import com.wacom.pdf.sdk.annotations.link.LinkActionRemoteGoTo
import com.wacom.pdf.sdk.annotations.link.LinkActionUri
import com.wacom.pdf.sdk.annotations.link.LinkAnnotation
import com.wacom.pdf.sdk.destination.Destination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.StringBuilder

data class PointAnnot(val x: Float, val y: Float, val stroke: Int)

class PDFAnnotation {
    companion object {
        /**
         * Provide all Annotation type present in the pdf
         */
        suspend fun getAllAnnotation(context: Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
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
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            sb.append("Page : $i\n")
                            val annotations = pdfSdkEngine.annotations
                            sb.append("Annotations : ${annotations.size}\n")
                            for (annotation in annotations) {
                                val annType = annotation.annotationType
                                when (annType) {
                                    Annotation.AnnotationType.UNKNOWN,
                                    Annotation.AnnotationType.TEXT_MARKUP,
                                    Annotation.AnnotationType.FREEHAND -> {
                                        sb.append("AnnotationType : $annType\n")
                                        sb.append("Annotation Name : ${annotation.name}\n")
                                        val rect = annotation.rect
                                        sb.append("Top : ${rect.top}\n")
                                        sb.append("Left : ${rect.left}\n")
                                        sb.append("Right : ${rect.right}\n")
                                        sb.append("Bottom : ${rect.bottom}\n")
                                    }

                                    Annotation.AnnotationType.STICKY_NOTE -> {
                                        val stickyNote = annotation as StickyNoteAnnotation
                                        sb.append("Annotation Name : ${stickyNote.name}\n")
                                        sb.append("AnnotationType : $annType\n\n")
                                        val rect = stickyNote.rect
                                        sb.append("Top : ${rect.top}\n")
                                        sb.append("Left : ${rect.left}\n")
                                        sb.append("Right : ${rect.right}\n")
                                        sb.append("Bottom : ${rect.bottom}\n")
                                    }

                                    Annotation.AnnotationType.FORM_FIELD -> {
                                        // Handled in PDFFormFields
                                    }

                                    Annotation.AnnotationType.LINK -> {
                                        val linkAnnotation = annotation as LinkAnnotation
                                        sb.append("Annotation Name : ${linkAnnotation.name}\n")
                                        sb.append("AnnotationType : $annType\n\n")

                                        // Link can have Action or a Destination
                                        // If Action is null it means that it is a Destination
                                        // First check Action if it is null and after get Destination
                                        // Destination contain the Page and locationInPage
                                        val action = linkAnnotation?.action
                                        if (action == null) {
                                            linkAnnotation?.destination?.let {
                                                sb.append("Page number : ${linkAnnotation.destination.pageNum}\n")
                                                sb.append("X Location in page : ${linkAnnotation.destination.locationInPage.x}\n")
                                                sb.append("Y Location in page : ${linkAnnotation.destination.locationInPage.y}\n")
                                                sb.append("Zoom in page : ${linkAnnotation.destination.locationInPage.zoom}\n")
                                            }
                                        }
                                        linkAnnotation?.action?.let {
                                            sb.append("Action : ${linkAnnotation.action.type}\n")
                                            when (linkAnnotation.action.type) {
                                                ActionType.GO_TO -> {
                                                    val linkActionGoTo =
                                                        linkAnnotation.action as LinkActionGoTo
                                                    sb.append("Page number : ${linkActionGoTo.dest.pageNum}\n")
                                                    sb.append("X Location in page : ${linkActionGoTo.dest.locationInPage.x}\n")
                                                    sb.append("Y Location in page : ${linkActionGoTo.dest.locationInPage.y}\n")
                                                    sb.append("Zoom in page : ${linkActionGoTo.dest.locationInPage.zoom}\n")
                                                }

                                                ActionType.REMOTE_GO_TO -> {
                                                    val linkRemoteGoTo =
                                                        linkAnnotation.action as LinkActionRemoteGoTo
                                                    sb.append("Remote link page number : ${linkRemoteGoTo.dest.pageNum}\n")
                                                    sb.append("Remote link Location in page : ${linkRemoteGoTo.dest.locationInPage}\n")
                                                }

                                                ActionType.URI -> {
                                                    val linkUri =
                                                        linkAnnotation.action as LinkActionUri
                                                    sb.append("Link type : ${linkUri.type}\n")
                                                    sb.append("Uri path : ${linkUri.uriPath}\n")
                                                }

                                                ActionType.LAUNCH -> {
                                                    val linkLaunch =
                                                        linkAnnotation.action as LinkActionLaunch
                                                    sb.append("Launch type : ${linkLaunch.type}\n")
                                                    sb.append("File path : ${linkLaunch.filePath}\n")
                                                }

                                                ActionType.NAMED -> {
                                                    val linkNamed =
                                                        linkAnnotation.action as LinkActionNamed
                                                    sb.append("Name : ${linkNamed.name}\n")
                                                }

                                                ActionType.UNSUPPORTED -> {
                                                    sb.append("Unsupported link action type")
                                                }
                                            }
                                        }
                                        val rect = linkAnnotation.rect
                                        sb.append("Top : ${rect.top}\n")
                                        sb.append("Left : ${rect.left}\n")
                                        sb.append("Right : ${rect.right}\n")
                                        sb.append("Bottom : ${rect.bottom}\n")
                                    }

                                    else -> {}
                                }
                                sb.append("------------------\n")
                            }
                            pdfSdkEngine.closePage()
                            sb.append("===================================\n")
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
         * Retrieve all Free Hand (ink annotation)
         */
        suspend fun getFreeHand(context: Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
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
                        val pdfNumberOfPages = pdfSdkEngine.pageCount
                        for (i in 1..pdfNumberOfPages) {
                            pdfSdkEngine.openPage(i)
                            sb.append("Page : $i\n")
                            val annotations = pdfSdkEngine.annotations
                            sb.append("Annotations : ${annotations.size}\n")
                            for (annotation in annotations) {
                                if (annotation.annotationType == Annotation.AnnotationType.FREEHAND) {
                                    sb.append("Free Hand Name : ${annotation.name}\n")
                                    sb.append("AnnotationType : ${annotation.annotationType}\n\n")
                                    val rect = annotation.rect
                                    sb.append("Top : ${rect.top}\n")
                                    sb.append("Left : ${rect.left}\n")
                                    sb.append("Right : ${rect.right}\n")
                                    sb.append("Bottom : ${rect.bottom}\n")
                                    sb.append("------------------\n")
                                }
                            }
                            pdfSdkEngine.closePage()
                            sb.append("===================================\n")
                        }
                    } catch (e: Exception) {
                        sb.setLength(0)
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
         * Add Free Hand Annotation to the pdf (ink Annotation)
         */
        suspend fun addFreeHand(
            context: Context,
            uri: Uri,
            password: String,
            lPointAnnot: List<PointAnnot>,
            numPage: Int,
            name: String,
            xPdfPos: Float,
            yPdfPos: Float,
            width: Float,
            height: Float,
            color: Int,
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
                        pdfSdkEngine.openPage(numPage)
                        val freeInkPath = prepareAnnotation(lPointAnnot, color)
                        val freeInkAnnotation = FreeInkAnnotation(freeInkPath)
                        freeInkAnnotation.name = name
                        // In Android SDK, we set the rect on the annotation object.
                        freeInkAnnotation.setRect(
                            xPdfPos,
                            yPdfPos,
                            xPdfPos + width,
                            yPdfPos + height
                        )
                        pdfSdkEngine.addAnnotation(freeInkAnnotation)
                        pdfSdkEngine.closePage()
                        pdfSdkEngine.saveDocument()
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
         * Retrieve all Sticky Notes
         */
        suspend fun getStickyNotes(context: Context, uri: Uri, password: String, licenseContent: String): StringBuilder {
            return withContext(Dispatchers.IO) {
                val sb = StringBuilder()
                try {
                    val file = File(uri.path ?: "")
                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }
                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        for (i in 1..pdfSdkEngine.pageCount) {
                            pdfSdkEngine.openPage(i)
                            sb.append("Page : $i\n")
                            val annotations = pdfSdkEngine.annotations
                            for (annotation in annotations) {
                                if (annotation.annotationType == Annotation.AnnotationType.STICKY_NOTE) {
                                    val stickyNote = annotation as StickyNoteAnnotation
                                    sb.append("Sticky Note Name : ${stickyNote.name}\n")
                                    sb.append("AnnotationType : ${annotation.annotationType}\n\n")
                                    val rect = stickyNote.rect
                                    sb.append("Top : ${rect.top}\n")
                                    sb.append("Left : ${rect.left}\n")
                                    sb.append("Right : ${rect.right}\n")
                                    sb.append("Bottom : ${rect.bottom}\n")
                                    sb.append("------------------\n")
                                }
                            }
                            pdfSdkEngine.closePage()
                            sb.append("===================================\n")
                        }
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                    return@withContext sb
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                    sb.setLength(0)
                    return@withContext sb
                }
            }
        }

        /**
         * Add Sticky Notes
         */
        suspend fun addStickyNotes(
            context: Context,
            uri: Uri,
            password: String,
            name: String,
            text: String,
            numPage: Int,
            xPdfPos: Float,
            yPdfPos: Float,
            licenseContent: String
        ): ByteArray? {
            return withContext(Dispatchers.IO) {
                return@withContext try {
                    val file = File(uri.path)
                    val pf = ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_WRITE
                    )
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }

                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        pdfSdkEngine.openPage(numPage)
                        val annotation = StickyNoteAnnotation(text)
                        annotation.name = name
                        annotation.setRect(xPdfPos, yPdfPos, xPdfPos + 5f, yPdfPos + 5f)
                        pdfSdkEngine.addAnnotation(annotation)
                        pdfSdkEngine.closePage()
                        pdfSdkEngine.saveDocument()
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
         * Remove Annotation by name
         */
        suspend fun removeAnnotation(context: Context, uri: Uri, password: String, name: String, licenseContent: String): ByteArray? {
            return withContext(Dispatchers.IO) {
                try {
                    val file = File(uri.path ?: "")
                    val pf = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
                    val pdfSdkEngine = if (password.isEmpty()) {
                        PDFEngine.loadDocument(context, pf)
                    } else {
                        PDFEngine.loadDocument(context, pf, password)
                    }
                    pdfSdkEngine.setLicense(licenseContent)

                    try {
                        var found = false
                        for (i in 1..pdfSdkEngine.pageCount) {
                            pdfSdkEngine.openPage(i)
                            val annotations = pdfSdkEngine.annotations
                            for (annotation in annotations) {
                                if (annotation.name == name) {
                                    annotation.remove(password)
                                    found = true
                                    break
                                }
                            }
                            pdfSdkEngine.closePage()
                            if (found) break
                        }
                        return@withContext if (found) pdfSdkEngine.saveDocument() else null
                    } finally {
                        pdfSdkEngine.closeDocument()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                    }
                    return@withContext null
                }
            }
        }


        fun colorToUInt(color: Int): UInt {
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)
            val a = Color.alpha(color)

            return ((r shl 24) or (g shl 16) or (b shl 8) or a).toUInt()
        }
        private fun prepareAnnotation(lPointAnnot: List<PointAnnot>, color: Int): FreeInkPath {
            val freeInkPath = FreeInkPath()
            var currentStroke = -1
            for (pointAnnot in lPointAnnot) {
                if (pointAnnot.stroke > currentStroke) {
                    freeInkPath.createNewStroke(colorToUInt(color).toInt(), 1f)
                    freeInkPath.moveTo(pointAnnot.x, pointAnnot.y)
                    currentStroke = pointAnnot.stroke
                } else {
                    freeInkPath.lineTo(pointAnnot.x, pointAnnot.y)
                }
            }
            return freeInkPath
        }
    }
}
