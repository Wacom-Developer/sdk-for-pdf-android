package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Environment
import android.util.Size
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.R
import com.wacom.pdfsample.pdfhelpers.PDFAnnotation
import com.wacom.pdfsample.pdfhelpers.PDFDocumentPersistence
import com.wacom.pdfsample.pdfhelpers.PointAnnot
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.launch

object AnnotationScreen : DetailsScreen("annotation") {
    override var title: String = "Annotation"
    private val addedStickyNoteFileName = "_AddStickyNote.pdf"
    private val removedAnnotationFileName = "_RemoveAnnotation.pdf"
    private val addInkAnnotationFileName = "_AddInkAnnot.pdf"
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {
        var loaded by remember { mutableStateOf(true) }
        val scope = rememberCoroutineScope()

        val annotationOptions = listOf("Ink annotation 10", "Ink annotation 20", "Ink annotation 30")
        val colorOptions = listOf("Blue", "Red", "Yellow")
        var expandedAnnotation by remember { mutableStateOf(false) }
        var expandedColors by remember { mutableStateOf(false) }
        var selectedAnnotationOption by remember { mutableStateOf(annotationOptions[0]) }
        var selectedColorOption by remember { mutableStateOf(colorOptions[0]) }
        var showDialog by remember { mutableStateOf(false) }
        var lastDialogDetails by remember { mutableStateOf("") }

        var annotationNameField by remember { mutableStateOf("") }
        var annotationPageField by remember { mutableStateOf("") }
        var annotationXPosField by remember { mutableStateOf("") }
        var annotationYPosField by remember { mutableStateOf("") }


        ShowInformativeDialog(showDialog, lastDialogDetails, {
            showDialog = false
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
            // --- Adding fields/signatures ---
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                SectionTitle("Manage Annotations")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                loaded = false
                                lastDialogDetails = getAllAnnotations(
                                    navController.context,
                                    activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                                    activityViewModel.pdfPassword.value ?: "",
                                    activityViewModel.license.value.toString()
                                )
                                loaded = true
                                showDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Get All Annotations") }
                    Button(
                        onClick = {
                            scope.launch {
                                loaded = false
                                lastDialogDetails = getInkAnnotations(
                                    navController.context,
                                    activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                                    activityViewModel.pdfPassword.value ?: "",
                                    activityViewModel.license.value.toString()
                                )
                                loaded = true
                                showDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Get Ink Annotations") }
                    Button(
                        onClick = {
                            scope.launch {
                                loaded = false
                                lastDialogDetails = getStickyNotes(
                                    navController.context,
                                    activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                                    activityViewModel.pdfPassword.value ?: "",
                                    activityViewModel.license.value.toString()
                                )
                                loaded = true
                                showDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Get Sticky Notes") }
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.3f
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = annotationNameField,
                                onValueChange = {annotationNameField = it},
                                label = { Text("Name") },
                                modifier = Modifier.weight(1f)
                            )
                            CoordinateInput("Page", annotationPageField, { annotationPageField = it}, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CoordinateInput("X", annotationXPosField, {annotationXPosField = it}, Modifier.weight(1f))
                            CoordinateInput("Y", annotationYPosField, {annotationYPosField = it},Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expandedAnnotation,
                                onExpandedChange = { expandedAnnotation = !expandedAnnotation }
                            ) {

                                TextField(
                                    value = selectedAnnotationOption,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Select Annotation") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAnnotation)
                                    },
                                    modifier = Modifier.menuAnchor()
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedAnnotation,
                                    onDismissRequest = { expandedAnnotation = false }
                                ) {
                                    annotationOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedAnnotationOption = option
                                                expandedAnnotation = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expandedColors,
                                onExpandedChange = { expandedColors = !expandedColors }
                            ) {

                                TextField(
                                    value = selectedColorOption,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Select Color") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedColors)
                                    },
                                    modifier = Modifier.menuAnchor()
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedColors,
                                    onDismissRequest = { expandedColors = false }
                                ) {
                                    colorOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedColorOption = option
                                                expandedColors = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        val resourcesInk = when (selectedAnnotationOption) {
                                            "Ink annotation 10" -> R.raw.ink_annot_10
                                            "Ink annotation 20" -> R.raw.ink_annot_20
                                            "Ink annotation 30" -> R.raw.ink_annot_30
                                            else -> R.raw.ink_annot_10
                                        }

                                        val color = when (selectedColorOption) {
                                            "Blue" -> Color.BLUE
                                            "Red" -> Color.RED
                                            "Yellow" -> Color.YELLOW
                                            else -> Color.BLUE
                                        }

                                        val listPoints = getListPoint(
                                            navController.context,
                                            resourcesInk,
                                            annotationXPosField.toIntOrNull() ?: 0,
                                            annotationYPosField.toIntOrNull() ?: 0
                                        )
                                        val annotationSize = getPointAnnotSize(listPoints)

                                        addInkAnnotation(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            listPoints,
                                            annotationPageField.toIntOrNull() ?: 1,
                                            annotationNameField,
                                            annotationXPosField.toFloatOrNull() ?: 0f,
                                            annotationYPosField.toFloatOrNull() ?: 0f,
                                            annotationSize.width.toFloat(),
                                            annotationSize.height.toFloat(),
                                            color,
                                            activityViewModel.license.value.toString()
                                        )?.let {
                                            val savedFileLocation = savePDFToDownloads(
                                                navController.context,
                                                it,
                                                addInkAnnotationFileName
                                            )
                                            Toast.makeText(
                                                navController.context,
                                                savedFileLocation,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        loaded = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Add Ink Annotation") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        addStickyNote(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            annotationNameField,
                                            "Sticky Note Sample",
                                            annotationPageField.toIntOrNull() ?: 1,
                                            annotationXPosField.toFloatOrNull() ?: 0f,
                                            annotationYPosField.toFloatOrNull() ?: 0f,
                                            activityViewModel.license.value.toString()
                                        )?.let {
                                            val savedFileLocation = savePDFToDownloads(
                                                navController.context,
                                                it,
                                                addedStickyNoteFileName
                                            )
                                            Toast.makeText(
                                                navController.context,
                                                savedFileLocation,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        loaded = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Add Sticky Note") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        removeAnnotation(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            annotationNameField,
                                            activityViewModel.license.value.toString()
                                        )?.let {
                                            val savedFileLocation = savePDFToDownloads(
                                                navController.context,
                                                it,
                                                removedAnnotationFileName
                                            )
                                            Toast.makeText(
                                                navController.context,
                                                savedFileLocation,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        loaded = true
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Remove Annotation") }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun CoordinateInput(label: String, value: String, onChange : (String) -> Unit, modifier: Modifier = Modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {onChange(it)},
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = modifier
        )
    }

    @Composable
    fun ShowInformativeDialog(showDialog : Boolean, contentText : String, onDismiss: () -> Unit){
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text(title)
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp) // important!
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(contentText)
                    }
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
    fun savePDFToDownloads(ctx: Context, updatedPdf : ByteArray, fileName : String) : String{
        PDFDocumentPersistence.saveToDownloads(ctx, updatedPdf,fileName)
        return Environment.DIRECTORY_DOWNLOADS + "/" + fileName
    }

    private fun getPointAnnotSize(lPointAnnot: List<PointAnnot>): Size {
        var minX = 999999999f
        var minY = 999999999f
        var maxX = 0f
        var maxY = 0f
        for (p in lPointAnnot) {
            if (p.x < minX) minX = p.x
            if (p.y < minY) minY = p.y
            if (p.x > maxX) maxX = p.x
            if (p.y > maxY) maxY = p.y
        }
        val width = ((maxX - minX) + 2).toInt()
        val height = ((maxY - minY) + 2).toInt()
        return Size(width, height)
    }

    fun getListPoint(context: Context, resourceId: Int, x: Int, y: Int): List<PointAnnot> {
        val pointAnnotList = mutableListOf<PointAnnot>()
        try {
            context.resources.openRawResource(resourceId).bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val parts = line.split(',')
                    if (parts.size == 3) {
                        val point = PointAnnot(
                            stroke = parts[0].toInt(),
                            x = parts[1].toFloat() + x,
                            y = parts[2].toFloat() + y
                        )
                        pointAnnotList.add(point)
                    }
                }
            }
            context.resources.openRawResource(resourceId).bufferedReader().close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return pointAnnotList
    }

    suspend fun addInkAnnotation(
        context: Context,
        uri: Uri,
        password: String,
        lPointAnnot: List<PointAnnot>,
        numPage: Int,
        name: String,
        xPdfPos: Float,
        yPdfPos: Float,
        annotationWidth: Float,
        annotationHeight: Float,
        color: Int,
        licenseContent: String
    ): ByteArray? {
        return PDFAnnotation.addFreeHand(context, uri, password, lPointAnnot, numPage, name, xPdfPos, yPdfPos, annotationWidth, annotationHeight, color, licenseContent)
    }

    suspend fun addStickyNote(
        context: Context,
        uri: Uri,
        password: String,
        name: String,
        text: String,
        numPage: Int,
        xPdfPos: Float,
        yPdfPos: Float,
        licenseContent: String) : ByteArray? {
        return PDFAnnotation.addStickyNotes(context, uri, password, name, text, numPage, xPdfPos, yPdfPos, licenseContent)
    }

    suspend fun removeAnnotation(context: Context, uri: Uri, password: String, annotationName: String, licenseContent: String) : ByteArray? {
        return PDFAnnotation.removeAnnotation(context, uri, password, annotationName, licenseContent)
    }
    suspend fun getInkAnnotations(context: Context, uri: Uri, password: String, licenseContent: String) : String{
        return PDFAnnotation.getFreeHand(context, uri, password, licenseContent).toString()
    }

    suspend fun getStickyNotes(context: Context, uri: Uri, password: String, licenseContent: String) : String{
        return PDFAnnotation.getStickyNotes(context, uri, password, licenseContent).toString()
    }

    suspend fun getAllAnnotations(context: Context, uri: Uri, password: String, licenseContent: String) : String{
        return PDFAnnotation.getAllAnnotation(context, uri, password, licenseContent).toString()
    }

}
