package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.pdfhelpers.PDFDateField
import com.wacom.pdfsample.pdfhelpers.PDFDocumentPersistence
import com.wacom.pdfsample.pdfhelpers.PDFFormFields
import com.wacom.pdfsample.pdfhelpers.PDFSignatures
import com.wacom.pdfsample.pdfhelpers.PDFTextField
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.screens.viewmodel.FormFieldViewModel
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormFieldsScreen : DetailsScreen("formFields") {
    override var title: String = "FormFields"

    private val addTextFieldFileName = "_AddedText.pdf"
    private val updateTextFieldFileName = "_UpdatedText.pdf"
    private val _removedFormFieldFileName = "_RemovedFormField.pdf"
    private val _addedSignatureFileName = "_AddedSignature.pdf"
    private val _addedDateFileName = "_AddedDate.pdf"
    private val _updatedDateFileName = "_UpdatedDate.pdf"
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {
        if(screenViewModel != null && screenViewModel is FormFieldViewModel) {
            var loaded by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            val formFieldsState by screenViewModel.formFields.observeAsState()

            var showAllFormFieldsDialog by remember { mutableStateOf(false) }
            ShowTextDialog(showAllFormFieldsDialog, formFieldsState ?: "","FormFields", {
                showAllFormFieldsDialog = false
            })

            val signaturesState by screenViewModel.allSignatures.observeAsState()

            LaunchedEffect(Unit) {
                loadAllFormFields(
                    navController.context,
                    activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                    activityViewModel.pdfPassword.value ?: "",
                    activityViewModel.license.value.toString(),
                    screenViewModel
                )
                loadAllSignatures(
                    navController.context,
                    activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                    activityViewModel.pdfPassword.value ?: "",
                    activityViewModel.license.value.toString(),
                    screenViewModel
                )
                loaded = true
            }

            var showSignaturesDialog by remember { mutableStateOf(false) }
            ShowTextDialog(showSignaturesDialog, signaturesState ?: "", "Signatures", {
                showSignaturesDialog = false
            })

            var textFieldLeft by remember { mutableStateOf(0) }
            var textFieldTop by remember { mutableStateOf(0) }
            var textFieldRight by remember { mutableStateOf(0) }
            var textFieldBottom by remember { mutableStateOf(0) }
            var textFieldPage by remember { mutableStateOf(1) }
            var textFieldName by remember { mutableStateOf("") }
            var textFieldValue by remember { mutableStateOf("") }


            var dateFieldName by remember { mutableStateOf("") }
            var dateFieldLeft by remember { mutableStateOf(0) }
            var dateFieldTop by remember { mutableStateOf(0) }
            var dateFieldRight by remember { mutableStateOf(0) }
            var dateFieldBottom by remember { mutableStateOf(0) }
            var dateFieldPage by remember { mutableStateOf(1) }
            var showDatePicker by remember { mutableStateOf(false) }
            val dateState = rememberDatePickerState()
            var formattedDate by remember { mutableStateOf("01/01/2026") }
            var useDateTimestamp by remember { mutableStateOf(false) }

            val dateFormats = listOf("mm/dd/yyyy", "dd/mm/yyyy", "dd.mm.yyyy",
                "yyyy-mm-dd", "mmm dd, yyyy", "dd mmmm yyyy", "h:MM tt, mmm dd, yyyy")

            var dateFormat by remember { mutableStateOf(dateFormats[1]) }

            ShowDatePicker(showDatePicker, dateState, { showDatePicker = false }, {
                dateState.selectedDateMillis?.let { millis ->
                    // Format: 2026/Feb/20
                    val sdf = SimpleDateFormat(dateFormat, Locale.ENGLISH)
                    formattedDate = sdf.format(Date(millis))
                    showDatePicker = false
                }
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
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // --- Adding fields/signatures ---
                    SectionTitle("Manage field/signatures")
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
                                CoordinateInput("Top", "$textFieldTop", { textFieldTop = it.toIntOrNull() ?: 0}, Modifier.weight(1f))
                                CoordinateInput("Left", "$textFieldLeft", { textFieldLeft = it.toIntOrNull() ?: 0}, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CoordinateInput("Bottom", "$textFieldBottom", { textFieldBottom = it.toIntOrNull() ?: 0}, Modifier.weight(1f))
                                CoordinateInput("Right", "$textFieldRight", { textFieldRight = it.toIntOrNull() ?: 0},Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = "$textFieldPage",
                                    onValueChange = {textFieldPage = it.toIntOrNull() ?: 0},
                                    label = { Text("Page number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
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
                            OutlinedTextField(
                                value = "$textFieldName",
                                onValueChange = {textFieldName = it},
                                label = { Text("Field Name") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = "$textFieldValue",
                                onValueChange = {textFieldValue = it},
                                label = { Text("Field Value") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    loaded = false
                                    val pdfByteArray = addSignature(
                                        navController.context,
                                        activityViewModel.selectedPdfURI.value?.toUri()
                                            ?: "".toUri(),
                                        activityViewModel.pdfPassword.value ?: "",
                                        textFieldPage,
                                        RectF(
                                            textFieldLeft.toFloat(),
                                            textFieldTop.toFloat(),
                                            textFieldRight.toFloat(),
                                            textFieldBottom.toFloat()
                                        ),
                                        textFieldName,
                                        activityViewModel.license.value.toString()
                                    )

                                    loaded = true

                                    if (!pdfByteArray.isEmpty()) {
                                        val savedFileLocation = savePDFToDownloads(
                                            navController.context,
                                            pdfByteArray,
                                            _addedSignatureFileName
                                        )
                                        Toast.makeText(
                                            navController.context,
                                            savedFileLocation,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Add new signature") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    loaded = false
                                    val pdfByteArray = addNewPDFTextField(
                                        navController.context,
                                        activityViewModel.selectedPdfURI.value?.toUri()
                                            ?: "".toUri(),
                                        activityViewModel.pdfPassword.value ?: "",
                                        textFieldPage,
                                        RectF(
                                            textFieldLeft.toFloat(),
                                            textFieldTop.toFloat(),
                                            textFieldRight.toFloat(),
                                            textFieldBottom.toFloat()
                                        ),
                                        textFieldName,
                                        textFieldValue,
                                        activityViewModel.license.value.toString()
                                    )

                                    loaded = true
                                    if (!pdfByteArray.isEmpty()) {
                                        val savedFileLocation = savePDFToDownloads(
                                            navController.context,
                                            pdfByteArray,
                                            addTextFieldFileName
                                        )
                                        Toast.makeText(
                                            navController.context,
                                            savedFileLocation,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },

                            modifier = Modifier.weight(1f)
                        ) { Text("Add TextField") }
                        Button(
                            onClick = {
                                scope.launch {
                                    loaded = false
                                    val pdfByteArray = updatePDFTextField(
                                        navController.context,
                                        activityViewModel.selectedPdfURI.value?.toUri()
                                            ?: "".toUri(),
                                        activityViewModel.pdfPassword.value ?: "",
                                        textFieldPage,
                                        textFieldName,
                                        textFieldValue,
                                        activityViewModel.license.value.toString()
                                    )

                                    loaded = true
                                    if (!pdfByteArray.isEmpty()) {
                                        val savedFileLocation = savePDFToDownloads(
                                            navController.context,
                                            pdfByteArray,
                                            updateTextFieldFileName
                                        )
                                        Toast.makeText(
                                            navController.context,
                                            savedFileLocation,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Update TextField") }
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                loaded = false
                                val pdfByteArray = removeFormField(
                                    navController.context,
                                    activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                                    activityViewModel.pdfPassword.value ?: "",
                                    activityViewModel.license.value.toString(),
                                    textFieldName
                                )

                                loaded = true
                                if (!pdfByteArray.isEmpty()) {
                                    val savedFileLocation = savePDFToDownloads(
                                        navController.context,
                                        pdfByteArray,
                                        _removedFormFieldFileName
                                    )
                                    Toast.makeText(
                                        navController.context,
                                        savedFileLocation,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Remove TextField") }

                    HorizontalDivider()

                    SectionTitle("Date Fields")
                    // --- Date Fields Section ---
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
                                CoordinateInput("Top", "$dateFieldTop", { dateFieldTop = it.toIntOrNull() ?: 0}, Modifier.weight(1f))
                                CoordinateInput("Left", "$dateFieldLeft", { dateFieldLeft = it.toIntOrNull() ?: 0}, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CoordinateInput("Bottom", "$dateFieldBottom",{ dateFieldBottom = it.toIntOrNull() ?: 0},  Modifier.weight(1f))
                                CoordinateInput("Right", "$dateFieldRight", { dateFieldRight = it.toIntOrNull() ?: 0},Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = "$dateFieldPage",
                                    onValueChange = {dateFieldPage = it.toIntOrNull() ?: 0},
                                    label = { Text("Page number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = "$dateFieldName",
                        onValueChange = {dateFieldName = it},
                        label = { Text("Date Field name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = "$formattedDate",
                        onValueChange = {},
                        trailingIcon = {
                            IconButton(onClick = {
                                showDatePicker = true
                            }) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null
                                )
                            }

                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = useDateTimestamp, onCheckedChange = {useDateTimestamp = it})
                        Text("Use current time", style = MaterialTheme.typography.bodyMedium)
                    }

                    DateFormatSpinner(dateFormats,
                        preselected=dateFormats[1],
                        onSelectionChanged = { selected -> dateFormat = selected })

                    /*OutlinedTextField(
                        value = "yyyy-mm-dd",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date Format") },
                        modifier = Modifier.fillMaxWidth()
                    )*/

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    loaded = false
                                    val pdfByteArray = addNewPDFDate(
                                        navController.context,
                                        activityViewModel.selectedPdfURI.value?.toUri()
                                            ?: "".toUri(),
                                        activityViewModel.pdfPassword.value ?: "",
                                        textFieldPage,
                                        RectF(
                                            dateFieldLeft.toFloat(),
                                            dateFieldTop.toFloat(),
                                            dateFieldRight.toFloat(),
                                            dateFieldBottom.toFloat()
                                        ),
                                        dateFieldName,
                                        dateFormat,
                                        if (!useDateTimestamp) formattedDate else null,
                                        activityViewModel.license.value.toString()
                                    )

                                    loaded = true
                                    if (!pdfByteArray.isEmpty()) {
                                        val savedFileLocation = savePDFToDownloads(
                                            navController.context,
                                            pdfByteArray,
                                            _addedDateFileName
                                        )
                                        Toast.makeText(
                                            navController.context,
                                            savedFileLocation,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("New Date Field") }
                        FilledTonalButton(
                            onClick = {
                                scope.launch {
                                    loaded = false
                                    val timestamp = Date().time
                                    Log.d("div", "$timestamp")
                                    val pdfByteArray = updatePDFDateField(
                                        navController.context,
                                        activityViewModel.selectedPdfURI.value?.toUri()
                                            ?: "".toUri(),
                                        activityViewModel.pdfPassword.value ?: "",
                                        textFieldPage,
                                        dateFieldName,
                                        dateFormat,
                                        if (!useDateTimestamp) formattedDate else null,
                                        timestamp,
                                        activityViewModel.license.value.toString()
                                    )

                                    if (!pdfByteArray.isEmpty()) {
                                        val savedFileLocation = savePDFToDownloads(
                                            navController.context,
                                            pdfByteArray,
                                            _updatedDateFileName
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
                        ) { Text("Update Date Field") }
                    }

                    HorizontalDivider()

                    // --- Date Fields Section ---
                    SectionTitle("FormFields/Signatures")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {showAllFormFieldsDialog = true},
                            modifier = Modifier.weight(1f)
                        ) { Text("Get FormFields") }
                        FilledTonalButton(
                            onClick = {showSignaturesDialog = true},
                            modifier = Modifier.weight(1f)
                        ) { Text("Get Signatures") }
                    }
                }
            }
        }
    }

    suspend fun loadAllFormFields(ctx : Context, uri: Uri, password : String, licenseContent: String, screenViewModel : FormFieldViewModel){
        val allFormFields = PDFFormFields.getAllFormFields( ctx, uri, password, licenseContent)
        screenViewModel.setFormField(allFormFields.toString())
    }

    suspend fun loadAllSignatures(ctx : Context, uri: Uri, password : String, licenseContent: String, screenViewModel : FormFieldViewModel){
        val allSignatures = PDFSignatures.getSignatures( ctx, uri, password, licenseContent)
        screenViewModel.setAllSignatures(allSignatures.toString())
    }

    suspend fun removeFormField(ctx : Context, uri: Uri, password : String, licenseContent: String, formFieldName : String) : ByteArray{
        return PDFFormFields.removeFormField(ctx, uri, password,licenseContent, formFieldName) ?: ByteArray(0)
    }
    suspend private fun addSignature(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        rectTextField: RectF,
        signatureName: String,
        licenseContent: String) : ByteArray {
        return PDFSignatures.addNewSignatures(ctx, uri, password, numPage, rectTextField, signatureName, licenseContent) ?: ByteArray(0)
    }
    suspend private fun addNewPDFTextField(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        rectTextField: RectF,
        fieldName: String,
        fieldValue: String,
        licenseContent: String) : ByteArray {
            return PDFTextField.addTextField(ctx, uri, password, numPage, rectTextField, fieldName, fieldValue, licenseContent) ?: ByteArray(0)
    }
    suspend private fun updatePDFTextField(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        fieldName: String,
        fieldValue: String,
        licenseContent: String) : ByteArray {
            return PDFTextField.updateTextField(ctx, uri, password, numPage, fieldName, fieldValue, licenseContent) ?: ByteArray(0)
    }

    suspend private fun addNewPDFDate(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        rectDtField: RectF,
        dateName: String,
        dateFormat: String,
        dtValue: String?,
        licenseContent: String) : ByteArray{
        return PDFDateField.addDateField(ctx, uri, password, numPage, rectDtField, dateName, dateFormat, dtValue, licenseContent) ?: ByteArray(0)
    }

    suspend private fun updatePDFDateField(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        dateName: String,
        dateFormat: String,
        dtValue: String?,
        timestamp: Long,
        licenseContent: String
    ) : ByteArray{
        return PDFDateField.updateDateField(ctx, uri, password, numPage, dateName, dateFormat, dtValue, timestamp, licenseContent) ?: ByteArray(0)
    }

    fun savePDFToDownloads(ctx: Context, updatedPdf : ByteArray, fileName : String) : String{
        PDFDocumentPersistence.saveToDownloads(ctx, updatedPdf,fileName)
        return Environment.DIRECTORY_DOWNLOADS + "/" + fileName
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ShowDatePicker(showDatePicker : Boolean, dateState : DatePickerState, onDismiss: () -> Unit, onConfirm: () -> Unit){
        if(showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { onDismiss() },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onConfirm()
                        }
                    ) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { onDismiss }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = dateState)
            }
        }
    }

    @Composable
    fun ShowTextDialog(showDialog : Boolean,
                       formFields : String,
                       title : String,
                       onDismiss: () -> Unit){
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text("$title")
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp) // important!
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(formFields)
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
    fun DateFormatSpinner(
        list: List<String>,
        preselected: String,
        onSelectionChanged: (selection: String) -> Unit
    ) {

        var selected by remember { mutableStateOf(preselected) }
        var expanded by remember { mutableStateOf(false) } // initial value

        Box {
            Column {
                OutlinedTextField(
                    value = selected,
                    onValueChange = { },
                    label = { Text(text = "Date Format") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, null) },
                    readOnly = true
                )
                DropdownMenu(
                    modifier = Modifier.fillMaxWidth(),
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    list.forEach { entry ->

                        DropdownMenuItem(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selected = entry
                                expanded = false
                                onSelectionChanged(selected)
                            },
                            text = {
                                Text(
                                    text = (entry),
                                    modifier = Modifier.wrapContentWidth().align(Alignment.Start))
                            }
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Transparent)
                    .padding(10.dp)
                    .clickable(
                        onClick = { expanded = !expanded }
                    )
            )
        }
    }

}