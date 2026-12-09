package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.graphics.RectF
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.pdfhelpers.PDFCheckBox
import com.wacom.pdfsample.pdfhelpers.PDFDocumentPersistence
import com.wacom.pdfsample.pdfhelpers.PDFRadioButton
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.launch

object CheckBoxRadioButtonsScreen : DetailsScreen("checkBoxRadioButtons") {
    override var title: String = "CheckBox & radio buttons"
    private val addCheckBoxFileName = "_AddedChkBox.pdf"
    private val updateCheckBoxFileName = "_UpdatedChkBox.pdf"
    private val addRadioBtnFileName = "_AddedRadio.pdf"
    private val updateRadioBtnFileName = "_UpdatedRadio.pdf"


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {
        var loaded by remember { mutableStateOf(true) }
        val scope = rememberCoroutineScope()

        var textFieldLeft by remember { mutableStateOf(0) }
        var textFieldTop by remember { mutableStateOf(0) }
        var textFieldRight by remember { mutableStateOf(0) }
        var textFieldBottom by remember { mutableStateOf(0) }
        var textFieldPage by remember { mutableStateOf(1) }

        var radioBoxFieldName by remember { mutableStateOf("Radio#1") }
        var radioBoxFieldValue by remember { mutableStateOf("-") }
        var isSelectedRadioButton by remember { mutableStateOf(false) }

        var checkBoxFieldName by remember { mutableStateOf("Checkbox#1") }
        var checkBoxFieldValue by remember { mutableStateOf("-") }
        var isSelectedCheckbox by remember { mutableStateOf(false) }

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
                SectionTitle("Manage radio buttons and checkboxes")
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
                            CoordinateInput(
                                "Top",
                                "$textFieldTop",
                                { textFieldTop = it.toIntOrNull() ?: 0 },
                                Modifier.weight(1f)
                            )
                            CoordinateInput(
                                "Left",
                                "$textFieldLeft",
                                { textFieldLeft = it.toIntOrNull() ?: 0 },
                                Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CoordinateInput(
                                "Bottom",
                                "$textFieldBottom",
                                { textFieldBottom = it.toIntOrNull() ?: 0 },
                                Modifier.weight(1f)
                            )
                            CoordinateInput(
                                "Right",
                                "$textFieldRight",
                                { textFieldRight = it.toIntOrNull() ?: 0 },
                                Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = "$textFieldPage",
                                onValueChange = { textFieldPage = it.toIntOrNull() ?: 0 },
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

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = "$radioBoxFieldName",
                                    onValueChange = { radioBoxFieldName = it },
                                    label = { Text("Radiobtn Group") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = "$radioBoxFieldValue",
                                    onValueChange = { radioBoxFieldValue = it },
                                    label = { Text("Radiobtn Option") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                //Radio buttons are selected indicating the value, not with a
                                //checkbox.
                                /*Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isSelectedRadioButton, onCheckedChange = {isSelectedRadioButton = it})
                                    Text("Selected", style = MaterialTheme.typography.bodyMedium)
                                }*/
                                Button(
                                    onClick = {
                                        scope.launch {
                                            loaded = false
                                            addPDFRadioButton(
                                                navController.context,
                                                activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                                                activityViewModel.pdfPassword.value ?: "",
                                                textFieldPage,
                                                RectF(textFieldLeft.toFloat(), textFieldTop.toFloat(), textFieldRight.toFloat(), textFieldBottom.toFloat()),
                                                radioBoxFieldName,
                                                radioBoxFieldValue,
                                                isSelectedRadioButton,
                                                activityViewModel.license.value.toString())?.let {
                                                val savedFileLocation = savePDFToDownloads(
                                                    navController.context,
                                                    it,
                                                    addRadioBtnFileName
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
                                    modifier = Modifier.fillMaxWidth().padding(top=55.dp)
                                ) { Text("New radioButton") }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            loaded = false
                                            updatePDFRadioButton(
                                                navController.context,
                                                activityViewModel.selectedPdfURI.value?.toUri()
                                                    ?: "".toUri(),
                                                activityViewModel.pdfPassword.value ?: "",
                                                textFieldPage,
                                                radioBoxFieldName,
                                                radioBoxFieldValue,
                                                activityViewModel.license.value.toString()
                                            )?.let {
                                                val savedFileLocation = savePDFToDownloads(
                                                    navController.context,
                                                    it,
                                                    updateRadioBtnFileName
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
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Update radioButton") }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = "$checkBoxFieldName",
                                    onValueChange = { checkBoxFieldName = it },
                                    label = { Text("Checkbox Name") },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = "$checkBoxFieldValue",
                                    onValueChange = { checkBoxFieldValue = it },
                                    label = { Text("Checkbox Value") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isSelectedCheckbox, onCheckedChange = {isSelectedCheckbox = it})
                                    Text("Selected", style = MaterialTheme.typography.bodyMedium)
                                }
                                Button(
                                    onClick = {
                                        scope.launch {
                                            loaded = false
                                            addPDFCheckbox(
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
                                                checkBoxFieldName,
                                                checkBoxFieldValue,
                                                isSelectedCheckbox,
                                                activityViewModel.license.value.toString()
                                            )?.let {
                                                val savedFileLocation = savePDFToDownloads(
                                                    navController.context,
                                                    it,
                                                    addCheckBoxFileName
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
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("New checkBox") }

                                Button(
                                    onClick = {
                                        scope.launch {
                                            loaded = false
                                            updatePDFCheckbox(
                                                navController.context,
                                                activityViewModel.selectedPdfURI.value?.toUri()
                                                    ?: "".toUri(),
                                                activityViewModel.pdfPassword.value ?: "",
                                                textFieldPage,
                                                checkBoxFieldName,
                                                isSelectedCheckbox,
                                                activityViewModel.license.value.toString()
                                            )?.let {
                                                val savedFileLocation = savePDFToDownloads(
                                                    navController.context,
                                                    it,
                                                    updateCheckBoxFileName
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
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Update checkBox") }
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

    suspend fun addPDFRadioButton(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        rectRadio: RectF,
        group: String,
        radioElement: String,
        selected: Boolean,
        licenseContent: String) : ByteArray?{
        return PDFRadioButton.addRadioButton(ctx, uri, password, numPage, rectRadio, group, radioElement, selected, licenseContent)
    }

    suspend fun updatePDFRadioButton(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        group: String,
        radioElement: String,
        licenseContent: String) : ByteArray?{
        return PDFRadioButton.updateRadioButton(ctx, uri, password, numPage, group, radioElement, licenseContent)
    }

    suspend fun addPDFCheckbox(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        rectChkBox: RectF,
        chkName: String,
        chkValue: String,
        selected: Boolean,
        licenseContent: String) : ByteArray? {
        return PDFCheckBox.addCheckBox(ctx, uri, password, numPage, rectChkBox, chkName, chkValue, selected, licenseContent)
    }

    suspend fun updatePDFCheckbox(
        ctx: Context,
        uri: Uri,
        password: String,
        numPage: Int,
        fieldName: String,
        selected: Boolean,
        licenseContent: String) : ByteArray? {
        return PDFCheckBox.updateCheckBox(ctx, uri, password, numPage, fieldName, selected, licenseContent)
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
}
