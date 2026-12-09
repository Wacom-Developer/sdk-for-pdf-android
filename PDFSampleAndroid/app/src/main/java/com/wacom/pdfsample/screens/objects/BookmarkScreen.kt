package com.wacom.pdfsample.screens.objects

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.pdfhelpers.PDFBookmark
import com.wacom.pdfsample.screens.DetailsScreen
import com.wacom.pdfsample.screens.LoadingScreen
import com.wacom.pdfsample.viewmodel.ActivityViewModel

object BookmarkScreen: DetailsScreen("bookmark") {
    override var title: String = "Bookmark"

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun openDetailsScreen(
        navController: NavHostController,
        activityViewModel: ActivityViewModel,
        screenViewModel: ViewModel?
    ) {

        var loaded by remember { mutableStateOf(false) }
        var allBookmarksDetails by remember { mutableStateOf("") }
        LaunchedEffect(Unit) {
            allBookmarksDetails = PDFBookmark.getAllBookmarks(
                navController.context,
                activityViewModel.selectedPdfURI.value?.toUri() ?: "".toUri(),
                activityViewModel.pdfPassword.value ?: "",
                activityViewModel.license.value.toString()
            ) ?: "FAIL GETTING BOOKMARKS"
            loaded = true
        }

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
                            Text("Pages sizes: ${allBookmarksDetails}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
