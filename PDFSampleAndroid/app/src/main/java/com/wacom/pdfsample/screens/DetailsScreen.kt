package com.wacom.pdfsample.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.wacom.pdfsample.viewmodel.ActivityViewModel

abstract class DetailsScreen(pageId: String) : Screen("details/$pageId") {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    abstract fun openDetailsScreen(navController: NavHostController, activityViewModel: ActivityViewModel, screenViewModel : ViewModel?) : Unit
    fun getRoute() = "details/$pageId"

    @Composable
    fun SectionTitle(title: String) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
    }
}