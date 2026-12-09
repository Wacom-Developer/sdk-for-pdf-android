package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.graphics.BitmapFactory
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
import com.wacom.pdfsample.R
import com.wacom.pdfsample.pdfhelpers.PDFDocumentPersistence
import com.wacom.pdfsample.pdfhelpers.PDFSignDoc
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.launch

object SigningScreen : DetailsScreen("signing") {
    override var title: String = "Signing"
    private val addCheckBoxFileName = "_NewSign.pdf"
    private val addSignAutoRenderingFileName = "_NewSignAutoRendering.pdf"
    private val addExistingSignFileName = "_SignExist.pdf"
    private val addExistingAutoRenderingFileName = "_SignExistAutoRendering.pdf"


    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {
        var loaded by remember { mutableStateOf(true) }
        val scope = rememberCoroutineScope()

        var signingInfoCheckedState by remember { mutableStateOf(false) }

        var textFieldName by remember { mutableStateOf("Signature Name") }
        var textFieldLeft by remember { mutableStateOf(0) }
        var textFieldTop by remember { mutableStateOf(0) }
        var textFieldRight by remember { mutableStateOf(0) }
        var textFieldBottom by remember { mutableStateOf(0) }
        var textFieldPage by remember { mutableStateOf(1) }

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = signingInfoCheckedState, onCheckedChange = {signingInfoCheckedState = it})
                    Text("Sign info", style = MaterialTheme.typography.bodyMedium)
                }

                // --- Adding fields/signatures ---
                SectionTitle("Manage signatures")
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
                            value = textFieldName,
                            onValueChange = {textFieldName = it},
                            label = { Text("Sign Name") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        signExisting(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            textFieldName,
                                            signingInfoCheckedState,
                                            false,
                                            activityViewModel.license.value.toString()
                                        )?.let {
                                            val savedFileLocation = savePDFToDownloads(
                                                navController.context,
                                                it,
                                                addExistingSignFileName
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
                            ) { Text("Sign Existing") }

                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        signExistingWithAutoRendering(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            textFieldName,
                                            signingInfoCheckedState,
                                            activityViewModel.license.value.toString()
                                        )?.let {
                                            val savedFileLocation = savePDFToDownloads(
                                                navController.context,
                                                it,
                                                addExistingAutoRenderingFileName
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
                            ) { Text("Sign Existing Auto Renderer") }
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        addNewSignature(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            textFieldPage,
                                            signingInfoCheckedState,
                                            RectF(
                                                textFieldLeft.toFloat(),
                                                textFieldTop.toFloat(),
                                                textFieldRight.toFloat(),
                                                textFieldBottom.toFloat()
                                            ),
                                            false,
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
                                modifier = Modifier.weight(1f)
                            ) { Text("New sign") }

                            Button(
                                onClick = {
                                    scope.launch {
                                        loaded = false
                                        addAutoRendererSignature(
                                            navController.context,
                                            activityViewModel.selectedPdfURI.value?.toUri()
                                                ?: "".toUri(),
                                            activityViewModel.pdfPassword.value ?: "",
                                            textFieldPage,
                                            signingInfoCheckedState,
                                            RectF(
                                                textFieldLeft.toFloat(),
                                                textFieldTop.toFloat(),
                                                textFieldRight.toFloat(),
                                                textFieldBottom.toFloat()
                                            ),
                                            false,
                                            activityViewModel.license.value.toString()
                                        )?.let {
                                            val savedFileLocation = savePDFToDownloads(
                                                navController.context,
                                                it,
                                                addSignAutoRenderingFileName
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
                            ) { Text("New sign Auto renderer") }
                            }
                        }
                    }
                }
            }
        }

    suspend fun signExistingWithAutoRendering(
        context: Context,
        uri: Uri,
        password: String,
        signatureName : String,
        signInfo: Boolean,
        licenseContent: String) : ByteArray? {

        val signatureInputStream = context.resources.openRawResource(R.raw.signature)
        var signatureMetaData = signatureInputStream.bufferedReader().use { it.readText() }
        signatureMetaData = signatureMetaData.replace("\r", "").replace("\n", "")
        signatureInputStream.close()

        val certInputStream = context.resources.openRawResource(R.raw.demo_sign_cert)
        val certificate = certInputStream.readBytes()
        certInputStream.close()
        val certPassword = "123456789"

        return PDFSignDoc.signExistingAutoRendering(context, uri, password, signatureMetaData, signatureName, signInfo, false, signatureMetaData, certificate, certPassword, licenseContent)
    }

    suspend fun signExisting(
        context: Context,
        uri: Uri,
        password: String,
        signatureName : String,
        signInfo: Boolean,
        keyStore: Boolean,
        licenseContent: String) : ByteArray? {

        val signatureInputStream = context.resources.openRawResource(R.raw.signature)
        var signatureMetaData = signatureInputStream.bufferedReader().use { it.readText() }
        signatureMetaData = signatureMetaData.replace("\r", "").replace("\n", "")
        signatureInputStream.close()

        val signatureBmp = BitmapFactory.decodeResource(context.resources, R.drawable.signature)

        val certInputStream = context.resources.openRawResource(R.raw.demo_sign_cert)
        val certificate = certInputStream.readBytes()
        certInputStream.close()
        val certPassword = "123456789"

        return PDFSignDoc.signExisting(context, uri, password, signatureMetaData, signatureName, signInfo, keyStore, signatureBmp, certificate, certPassword, licenseContent)
    }
    suspend fun addNewSignature(
        context: Context,
        uri: Uri,
        password: String,
        page: Int,
        signInfo: Boolean,
        signRect: RectF,
        keyStore: Boolean,
        licenseContent: String) : ByteArray? {

        val signatureInputStream = context.resources.openRawResource(R.raw.signature)
        var signatureMetaData = signatureInputStream.bufferedReader().use { it.readText() }
        signatureMetaData = signatureMetaData.replace("\r", "").replace("\n", "")
        signatureInputStream.close()

        val signatureBmp = BitmapFactory.decodeResource(context.resources, R.drawable.signature)

        val certInputStream = context.resources.openRawResource(R.raw.demo_sign_cert)
        val certificate = certInputStream.readBytes()
        certInputStream.close()
        val certPassword = "123456789"

        return PDFSignDoc.signNewField(context, uri, password, page, signInfo, signRect, keyStore, signatureMetaData, signatureBmp, certificate, certPassword, licenseContent)
    }

    suspend fun addAutoRendererSignature(
        context: Context,
        uri: Uri,
        password: String,
        page: Int,
        signInfo: Boolean,
        signRect: RectF,
        keyStore: Boolean,
        licenseContent: String) : ByteArray? {

        val signatureInputStream = context.resources.openRawResource(R.raw.signature)
        var signatureMetaData = signatureInputStream.bufferedReader().use { it.readText() }
        signatureMetaData = signatureMetaData.replace("\r", "").replace("\n", "")
        signatureInputStream.close()

        val certInputStream = context.resources.openRawResource(R.raw.demo_sign_cert)
        val certificate = certInputStream.readBytes()
        certInputStream.close()
        val certPassword = "123456789"

        return PDFSignDoc.signNewAutoRenderingField(context, uri, password, page, signInfo, signRect, keyStore, signatureMetaData, certificate, certPassword, licenseContent)
    }
    fun savePDFToDownloads(ctx: Context, updatedPdf : ByteArray, fileName : String) : String{
        PDFDocumentPersistence.saveToDownloads(ctx, updatedPdf,fileName)
        return Environment.DIRECTORY_DOWNLOADS + "/" + fileName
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
