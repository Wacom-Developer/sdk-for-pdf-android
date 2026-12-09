package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.Toast
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.page.PageFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFPageManager {
    companion object{

        suspend fun getPageOrientation(ctx : Context, uri: Uri,password: String, pageNum : Int, licenseContent: String) : String?{
            return withContext(Dispatchers.IO) {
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
                    pdfSdkEngine.openPage(pageNum)
                    return@withContext pdfSdkEngine.pageRotation.name

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        e.printStackTrace()
                        Toast.makeText(ctx, e.message, Toast.LENGTH_SHORT).show()
                    }
                    return@withContext null
                }
            }
        }
        suspend fun addNewPage(ctx : Context, uri: Uri,password: String, pageNum : Int, licenseContent: String) : ByteArray?{
            return withContext(Dispatchers.IO) {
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
                    pdfSdkEngine.addPage(pageNum, PageFormat.A4)
                    return@withContext pdfSdkEngine.saveDocument()

                } catch (e: Exception) {
                    e.printStackTrace()
                    return@withContext null
                }
            }
        }
        suspend fun movePage(ctx : Context, uri: Uri,password: String, pageNum : Int, pageDestNum: Int, licenseContent: String) : ByteArray?{
            return withContext(Dispatchers.IO) {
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
                    pdfSdkEngine.movePage(pageNum, pageDestNum)
                    return@withContext pdfSdkEngine.saveDocument()

                } catch (e: Exception) {
                    e.printStackTrace()
                    return@withContext null
                }
            }
        }
        suspend fun removePage(ctx : Context, uri: Uri,password: String, pageNum : Int, licenseContent: String) : ByteArray?{
            return withContext(Dispatchers.IO) {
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
                    pdfSdkEngine.removePage(pageNum)
                    return@withContext pdfSdkEngine.saveDocument()
                } catch (e: Exception) {
                    e.printStackTrace()
                    return@withContext null
                }
            }
        }
    }
}