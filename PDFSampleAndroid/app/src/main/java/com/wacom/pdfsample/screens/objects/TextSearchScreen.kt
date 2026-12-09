package com.wacom.pdfsample.screens.objects

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.pdfhelpers.PDFSearchText
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.viewmodel.ActivityViewModel
import kotlinx.coroutines.launch

object TextSearchScreen : DetailsScreen("textSearch") {
    override var title: String = "Text Search"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {
        var loaded by remember { mutableStateOf(true) }
        val scope = rememberCoroutineScope()

        var searchTextFieldState by remember { mutableStateOf("Search Text") }
        var caseSensitive by remember { mutableStateOf(false) } // TODO case sensitive doesn't work.
        var wholeWord by remember { mutableStateOf(false) }
        var showResultsDialog by remember { mutableStateOf(false) }
        var lastSearchResult by remember { mutableStateOf("") }

        ShowInformativeDialog(showResultsDialog, lastSearchResult, {
            showResultsDialog = false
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

            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // --- Adding fields/signatures ---
                SectionTitle("Text Search")
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.3f
                        )
                    )
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoordinateInput(
                            "Search",
                            searchTextFieldState,
                            { searchTextFieldState = it },
                            Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp),verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = caseSensitive,
                                onCheckedChange = {caseSensitive = it},
                                modifier = Modifier.weight(0.2f)
                            )
                            Text("Case Sensitive", style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(0.8f))
                        }

                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = wholeWord,
                                onCheckedChange = {wholeWord = it},
                                modifier = Modifier.weight(0.2f)
                            )
                            Text("Whole Word", style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(0.8f))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    loaded = false
                                    val searchResult = findTextInPDF(
                                        navController.context,
                                        activityViewModel.selectedPdfURI.value?.toUri()
                                            ?: "".toUri(),
                                        activityViewModel.pdfPassword.value ?: "",
                                        searchTextFieldState,
                                        caseSensitive,
                                        wholeWord,
                                        false,
                                        activityViewModel.license.value.toString()
                                    )
                                    loaded = true
                                    if (!searchResult.isEmpty()) {
                                        lastSearchResult = searchResult
                                    } else {
                                        lastSearchResult = "No results found"
                                    }
                                    showResultsDialog = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Search Text") }
                    }
                }
            }
        }
    }

    suspend private fun findTextInPDF(
        context: Context,
        uri: Uri,
        password: String,
        textToFind: String,
        caseSensitive: Boolean,
        wholeWord: Boolean,
        onlyFirst: Boolean,
        licenseContent: String) : String {
        return PDFSearchText.getTextArea(context, uri, password, textToFind, caseSensitive, wholeWord, onlyFirst, licenseContent).toString()
    }

    @Composable
    fun ShowInformativeDialog(showDialog : Boolean, contentText : String, onDismiss: () -> Unit){
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { onDismiss() },
                title = {
                    Text("Text Search")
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

    @Composable
    fun CoordinateInput(label: String, value: String, onChange : (String) -> Unit, modifier: Modifier = Modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {onChange(it)},
            modifier = modifier
        )
    }
}