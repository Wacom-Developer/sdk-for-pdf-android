package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.Screen
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.delay
import java.io.File

object HomeScreen : Screen("home") {
    override var title: String = "Home screen"
    val pageIds = listOf(
        DocumentScreen.pageId,
        FormFieldsScreen.pageId,
        CheckBoxRadioButtonsScreen.pageId,
        SigningScreen.pageId,
        TextSearchScreen.pageId,
        AnnotationScreen.pageId,
        BookmarkScreen.pageId
    )

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun OpenHomeScreen(navController: NavHostController, viewModel: ActivityViewModel) {
        val selectedPdfName by viewModel.selectedPdfName.observeAsState()
        val selectedPdfPass by viewModel.pdfPassword.observeAsState()
        val showPasswordState by viewModel.showPassword.observeAsState()
        val licenseStateVariable by viewModel.license.observeAsState()
        var showLicenseDialog by remember { mutableStateOf(false) }

        ShowInformativeDialog(showLicenseDialog, licenseStateVariable ?: "", {viewModel.setLicense(it)}, {
            showLicenseDialog = false
        })

        val focusRequester = remember { FocusRequester() }
        val context = LocalContext.current

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                val loadedFile = copyUriToCache(context, it)
                if (loadedFile != null){
                    viewModel.setPdfUri(
                        loadedFile.absolutePath,
                        loadedFile.name
                    )
                }
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("PDF Tools") },
                    actions = {
                        IconButton(onClick = {
                            showLicenseDialog = true
                        }) {
                            Icon(Icons.Filled.Key, "License")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {

                // File selector
                OutlinedTextField(
                    value = selectedPdfName ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Select PDF File") },
                    trailingIcon = {
                        IconButton(onClick = { launcher.launch("application/pdf") }) {
                            Icon(Icons.Default.Folder, contentDescription = null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password
                    OutlinedTextField(
                        value = selectedPdfPass ?: "",
                        onValueChange = { viewModel.setPdfPass(it) },
                        label = { Text("Password") },
                        visualTransformation = if (showPasswordState == true) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        singleLine = true,

                        trailingIcon = {
                            IconButton(
                                onClick = {},
                            ) {
                                Icon(
                                    Icons.Default.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(68.dp).pointerInput(Unit) {
                                        detectTapGestures(
                                            onPress = {
                                                viewModel.setShowPassword(true)
                                                tryAwaitRelease()
                                                // Only hide if actually released
                                                delay(80)
                                                viewModel.setShowPassword(false)
                                            }
                                        )
                                    }.padding(8.dp)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            autoCorrectEnabled = false
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            selectionColors = TextSelectionColors(
                                handleColor = Color.Transparent,
                                backgroundColor = Color.Transparent
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )


                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    color = Color.Red
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    items(pageIds) { screenId ->

                        Card(
                            onClick = { navController.navigate(getRoute(screenId)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            Text(
                                text = getDetailsScreenFromId(screenId).title,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }


    fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var name: String? = null
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
        return name
    }

    fun copyUriToCache(context: Context, uri: Uri): File? {
        return try {
            val fileName = getFileNameFromUri(context, uri) ?: "temp_file.pdf"
            val file = File(context.cacheDir, fileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getDetailsScreenFromId(screenId: String): DetailsScreen {
        return when (screenId) {
            DocumentScreen.pageId -> DocumentScreen
            FormFieldsScreen.pageId -> FormFieldsScreen
            CheckBoxRadioButtonsScreen.pageId -> CheckBoxRadioButtonsScreen
            SigningScreen.pageId -> SigningScreen
            TextSearchScreen.pageId -> TextSearchScreen
            AnnotationScreen.pageId -> AnnotationScreen
            BookmarkScreen.pageId -> BookmarkScreen
            else -> throw IllegalArgumentException("Invalid pageId: $screenId")
        }
    }

    fun getRoute(pageId: String): String {
        return when (pageId) {
            DocumentScreen.pageId -> DocumentScreen.getRoute()
            FormFieldsScreen.pageId -> FormFieldsScreen.getRoute()
            CheckBoxRadioButtonsScreen.pageId -> CheckBoxRadioButtonsScreen.getRoute()
            SigningScreen.pageId -> SigningScreen.getRoute()
            TextSearchScreen.pageId -> TextSearchScreen.getRoute()
            AnnotationScreen.pageId -> AnnotationScreen.getRoute()
            BookmarkScreen.pageId -> BookmarkScreen.getRoute()
            else -> throw IllegalArgumentException("Invalid pageId: $pageId")
        }
    }

    @Composable
    fun ShowInformativeDialog(showDialog : Boolean, value : String, onChanged: (txtFieldValue : String) -> Unit, onDismiss: () -> Unit){
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text("Set License")
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp) // important!
                            .verticalScroll(rememberScrollState())
                    ) {
                        OutlinedTextField(
                            value = value,
                            onValueChange = { onChanged(it)},
                            label = { Text("License Key") },
                            singleLine = true
                        )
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
}
