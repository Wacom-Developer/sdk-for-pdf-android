package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.pdfhelpers.PDFDocumentInfo
import com.wacom.pdfsample.pdfhelpers.PDFDocumentPersistence
import com.wacom.pdfsample.pdfhelpers.PDFFilePermission
import com.wacom.pdfsample.pdfhelpers.PDFHashHalper
import com.wacom.pdfsample.pdfhelpers.PDFNumberOfPagesHelper
import com.wacom.pdfsample.pdfhelpers.PDFPageManager
import com.wacom.pdfsample.pdfhelpers.PDFPageSizeHelper
import com.wacom.pdfsample.pdfhelpers.PDFRenderPage
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.screens.viewmodel.DocumentPageViewModel
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.launch

object DocumentScreen : DetailsScreen("documentScreen") {
    override var title: String = "Document and Page"
    private val newPagePDFFileName = "_NewPage.pdf"
    private val movedPDFPageFileName = "_MovedPage.pdf"
    private val removedPDFPageFileName = "_RemovedPage.pdf"
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {

        if(screenViewModel != null && screenViewModel is DocumentPageViewModel) {
            var loaded by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            val allPagesSizesState by screenViewModel.pageSize.observeAsState()
            val allPagesCountState by screenViewModel.pagesCount.observeAsState()
            val pageHash by screenViewModel.pageHash.observeAsState()
            val pageInfo by screenViewModel.pageInfo.observeAsState()
            val filePermissions by screenViewModel.filePermissions.observeAsState()
            var showInfoDialog by remember { mutableStateOf(false) }
            var showOrientationDialog by remember { mutableStateOf(false) }

            var annotationCheckboxState by remember { mutableStateOf(false) }
            var widthField by remember { mutableStateOf("0") }
            var heightField by remember { mutableStateOf("0") }
            var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
            var orientation by remember { mutableStateOf<String?>(null) }
            var renderPageNumber by remember { mutableStateOf("1") }
            var newPageNumber by remember { mutableStateOf("1") }
            var pageNumberToMove by remember { mutableStateOf("1") }
            var pageDestinationNumber by remember { mutableStateOf("1") }
            var pageNumberToRemove by remember { mutableStateOf("1") }


            LaunchedEffect(Unit) {
                loadPDFPagesSizes(navController.context, activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(), activityViewModel.pdfPassword.value ?: "", activityViewModel.license.value.toString(), screenViewModel)
                loadPDFPagesCount(navController.context, activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(), activityViewModel.pdfPassword.value ?: "", activityViewModel.license.value.toString(), screenViewModel)
                loadPDFHash(navController.context, activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(), activityViewModel.pdfPassword.value ?: "",activityViewModel.license.value.toString(), screenViewModel)
                loadPDFInfo(navController.context, activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(), activityViewModel.pdfPassword.value ?: "", activityViewModel.license.value.toString(), screenViewModel)
                loadFilePermissions(navController.context, activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(), activityViewModel.pdfPassword.value ?: "", activityViewModel.license.value.toString(), screenViewModel)
                loaded = true
            }


            ShowDocInfoDialog(showInfoDialog, pageInfo ?: "", {
                showInfoDialog = false
            })

            ShowOrientationDialog(showOrientationDialog, orientation ?: "", {
                showOrientationDialog = false
            })


            ShowBitmapDialog(renderedBitmap, {
                renderedBitmap = null
            })


            LoadingScreen.LoadingOverlay(!loaded)

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(title) },
                        navigationIcon = {
                            IconButton(onClick = {
                                navController.popBackStack()
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    )
                }
            ) { padding ->
                Column(modifier = Modifier.padding(padding)
                    .verticalScroll(rememberScrollState())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Info Card
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Pages sizes: ${allPagesSizesState.toString()}", style = MaterialTheme.typography.bodyMedium)
                                Text("Num pages: ${allPagesCountState}", style = MaterialTheme.typography.bodyMedium)
                                Text("Hash: $pageHash",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "File permission: $filePermissions",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showInfoDialog = true},
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            Text("Document info")
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.3f
                            )
                        )
                    ) {

                        // Dimension Inputs
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = widthField,
                                onValueChange = { widthField = it },
                                label = { Text("Width") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = heightField,
                                onValueChange = { heightField = it },
                                label = { Text("Height") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Checkbox(
                                    checked = annotationCheckboxState,
                                    onCheckedChange = { annotationCheckboxState = it })
                                Text(
                                    "Annot. Rendering",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = renderPageNumber,
                                    onValueChange = { renderPageNumber = it },
                                    label = { Text("PageNum") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )

                                Button(
                                    onClick = {
                                        scope.launch {
                                            loaded = false
                                            renderedBitmap = renderPageBitmap(
                                                navController.context,
                                                activityViewModel.selectedPdfURI.value?.toUri()
                                                    ?: "".toUri(),
                                                activityViewModel.pdfPassword.value ?: "",
                                                activityViewModel.license.value.toString(),
                                                screenViewModel,
                                                renderPageNumber.toIntOrNull() ?: 1,
                                                annotationCheckboxState,
                                                widthField.toIntOrNull() ?: 0,
                                                heightField.toIntOrNull() ?: 0
                                            )
                                            loaded = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                ) {
                                    Text("Render page")
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.3f
                            )
                        )
                    ) {

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            OutlinedTextField(
                                value = newPageNumber,
                                onValueChange = { newPageNumber = it },
                                label = { Text("PageNum") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )

                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        orientation = PDFPageManager.getPageOrientation(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            newPageNumber.toIntOrNull() ?: 1,
                                            activityViewModel.license.value.toString()
                                        )
                                        orientation?.let {
                                            showOrientationDialog = true
                                        }
                                        loaded = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Text("Get Page Orientation")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.3f
                            )
                        )
                    ) {

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            OutlinedTextField(
                                value = newPageNumber,
                                onValueChange = { newPageNumber = it },
                                label = { Text("PageNum") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )

                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        val newPdf = PDFPageManager.addNewPage(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            newPageNumber.toIntOrNull() ?: 1,
                                            activityViewModel.license.value.toString()
                                        )
                                        newPdf?.let {
                                            savePDFToDownloads(
                                                navController.context,
                                                it,
                                                newPagePDFFileName
                                            )
                                        }
                                        Toast.makeText(
                                            navController.context,
                                            newPagePDFFileName,
                                            Toast.LENGTH_LONG
                                        ).show()
                                        loaded = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                            ) {
                                Text("Add page")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.3f
                            )
                        )
                    ) {

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            OutlinedTextField(
                                value = pageNumberToMove,
                                onValueChange = { pageNumberToMove = it },
                                label = { Text("PageNum") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = pageDestinationNumber,
                                onValueChange = { pageDestinationNumber = it },
                                label = { Text("PageDestNum") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        val newPdf = PDFPageManager.movePage(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            pageNumberToMove.toIntOrNull() ?: 1,
                                            pageDestinationNumber.toIntOrNull() ?: 1,
                                            activityViewModel.license.value.toString()
                                        )
                                        newPdf?.let {
                                            savePDFToDownloads(
                                                navController.context,
                                                it,
                                                movedPDFPageFileName
                                            )
                                        }
                                        Toast.makeText(
                                            navController.context,
                                            movedPDFPageFileName,
                                            Toast.LENGTH_LONG
                                        ).show()
                                        loaded = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                            ) {
                                Text("Move Page")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.3f
                            )
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            OutlinedTextField(
                                value = pageNumberToRemove,
                                onValueChange = { pageNumberToRemove = it },
                                label = { Text("PageNum") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 16.dp)
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        val newPdf = PDFPageManager.removePage(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            pageNumberToRemove.toIntOrNull() ?: 1,
                                            activityViewModel.license.value.toString()
                                        )
                                        newPdf?.let {
                                            savePDFToDownloads(
                                                navController.context,
                                                it,
                                                removedPDFPageFileName
                                            )
                                        }
                                        Toast.makeText(
                                            navController.context,
                                            removedPDFPageFileName,
                                            Toast.LENGTH_LONG
                                        ).show()
                                        loaded = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                            ) {
                                Text("Remove Page")
                            }
                        }
                    }
                }
            }
        }
    }

    fun savePDFToDownloads(ctx: Context, updatedPdf : ByteArray, fileName : String) : String{
        PDFDocumentPersistence.saveToDownloads(ctx, updatedPdf,fileName)
        return Environment.DIRECTORY_DOWNLOADS + "/" + fileName
    }

    suspend fun loadPDFPagesSizes(ctx : Context, uri: Uri, password: String, licenseContent: String, screenViewModel : DocumentPageViewModel){
        val allPagesSizes = PDFPageSizeHelper.getPagesSize(ctx, uri, password, licenseContent)
        screenViewModel.setPageSize(allPagesSizes)
    }

    suspend fun loadPDFPagesCount(ctx : Context, uri: Uri, password: String, licenseContent: String, screenViewModel : DocumentPageViewModel){
        val allPagesCount =
            PDFNumberOfPagesHelper.getNumPages(ctx, uri, password, licenseContent)
        screenViewModel.setPagesCount(allPagesCount)
    }

    suspend fun loadPDFHash(ctx : Context, uri: Uri, password: String, licenseContent: String, screenViewModel : DocumentPageViewModel){
        val pageHash = PDFHashHalper.getHash(ctx, uri, password, licenseContent)
        screenViewModel.setPageHash(pageHash.toString())
    }

    suspend fun loadPDFInfo(ctx : Context, uri: Uri, password: String, licenseContent: String, screenViewModel : DocumentPageViewModel){
        val pageInfo = PDFDocumentInfo.getDocumentInfo(ctx, uri, password, licenseContent)
        screenViewModel.setPageInfo(pageInfo.toString())
    }

    suspend fun loadFilePermissions(ctx : Context, uri: Uri, password: String, licenseContent: String, screenViewModel : DocumentPageViewModel){
        val pagePermissions =
            PDFFilePermission.determineFilePermissions(ctx, uri, password, licenseContent)
        screenViewModel.setFilePermissions(pagePermissions.toString())
    }

    suspend fun renderPageBitmap(ctx : Context, uri: Uri, password: String, licenseContent: String, screenViewModel : DocumentPageViewModel, pageNum : Int, annotationRendering : Boolean, imgWidth : Int, imgHeight : Int) : Bitmap? {
        val bitmap = PDFRenderPage.getPageImage( ctx, uri, password, pageNum, annotationRendering, imgWidth, imgHeight, licenseContent)
        screenViewModel.setRenderingBitmap(bitmap)
        return bitmap
    }

    @Composable
    fun ShowDocInfoDialog(showDialog : Boolean,
                          pageInfo : String,
                          onDismiss: () -> Unit){
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text("Document Info")
                },
                text = {
                    Text(pageInfo)
                },
                confirmButton = {
                    Button(
                        onClick = { onDismiss() }
                    ) {
                        Text("OK")
                    }
                }
            )
        }
    }

    @Composable
    fun ShowOrientationDialog(showDialog : Boolean,
                              orientation : String,
                              onDismiss: () -> Unit){
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text("Document Info")
                },
                text = {
                    Text(orientation)
                },
                confirmButton = {
                    Button(
                        onClick = { onDismiss() }
                    ) {
                        Text("OK")
                    }
                }
            )
        }
    }

    @Composable
    fun ShowBitmapDialog(renderedBitmap : Bitmap?,
                         onDismiss: () -> Unit){

        if (renderedBitmap != null) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text("RenderPage")
                },
                text = {
                    Image(
                        bitmap = renderedBitmap.asImageBitmap(),
                        contentDescription = "Rendered Page",
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { onDismiss() }
                    ) {
                        Text("OK")
                    }
                }
            )
        }
    }
}