package com.wacom.pdfsample.pdfhelpers

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.wacom.pdf.sdk.PDFEngine
import com.wacom.pdf.sdk.bookmark.Bookmark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PDFBookmark {
    companion object{
        var levelInTree = 1
        val sb = StringBuilder()
        val treeTraversingLevelSymbol = "[*]"

        suspend fun getAllBookmarks(ctx : Context, uri: Uri,password: String, licenseContent: String) : String? {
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
                    val allBookmarkDetails = traverseBookmark(pdfSdkEngine.firstBookmark)
                    levelInTree = 1
                    sb.clear()
                    return@withContext allBookmarkDetails
                } catch (e: Exception) {
                    e.printStackTrace()
                    return@withContext null
                }
            }
        }

        fun traverseBookmark(bookmark : Bookmark) : String{
            val hierarchyInTree = addHierarchyInTree(treeTraversingLevelSymbol, levelInTree)
            val type = if (bookmark.action == null) "NoType" else bookmark.action.type.toString()
            sb.append(hierarchyInTree + "Title: " + bookmark.title + "\n")
//            sb.append(hierarchyInTree + "ActionType " + bookmark.action.type.toString() + "\n") getActtion type
//            sb.append(hierarchyInTree + "X: " + bookmark.dest.locationInPage.x + " | Y: " + bookmark.dest.locationInPage.y + " | Zoom: " + bookmark.dest.locationInPage.zoom + "\n") get the location of the bookmark
            if(bookmark.firstChild != null) {
                levelInTree++
                traverseBookmark(bookmark.firstChild)
            }
            if(bookmark.nextSibling != null){
                traverseBookmark(bookmark.nextSibling)
            } else {
                levelInTree--
            }

            return sb.toString()
        }

        fun addHierarchyInTree(symbol : String, levelInTree : Int) : String{
            val sb = StringBuilder()
            for (i in 0 until levelInTree) {
                if(i == 0) continue
                sb.append(symbol)
            }
            return sb.toString()
        }
    }
}
