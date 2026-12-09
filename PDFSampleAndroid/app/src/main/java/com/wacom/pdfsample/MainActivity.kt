package com.wacom.pdfsample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wacom.pdfsample.screens.objects.AnnotationScreen
import com.wacom.pdfsample.screens.objects.BookmarkScreen
import com.wacom.pdfsample.screens.objects.CheckBoxRadioButtonsScreen
import com.wacom.pdfsample.screens.objects.DocumentScreen
import com.wacom.pdfsample.screens.objects.FormFieldsScreen
import com.wacom.pdfsample.screens.objects.HomeScreen
import com.wacom.pdfsample.screens.objects.SigningScreen
import com.wacom.pdfsample.screens.objects.TextSearchScreen
import com.wacom.pdfsample.screens.viewmodel.AnnotationViewModel
import com.wacom.pdfsample.screens.viewmodel.BookmarkViewModel
import com.wacom.pdfsample.screens.viewmodel.CheckBoxAndRadioButtonsViewModel
import com.wacom.pdfsample.screens.viewmodel.DocumentPageViewModel
import com.wacom.pdfsample.screens.viewmodel.FormFieldViewModel
import com.wacom.pdfsample.screens.viewmodel.SigningViewModel
import com.wacom.pdfsample.screens.viewmodel.TextSearchViewModel
import com.wacom.pdfsample.theme.MyApplicationTheme
import com.wacom.pdfsample.viewmodel.ActivityViewModel

class MainActivity : ComponentActivity() {
    private val activityViewModel: ActivityViewModel by viewModels()
    private val documentPageViewModel: DocumentPageViewModel by viewModels()
    private val annotationViewModel: AnnotationViewModel by viewModels()
    private val checkBoxAndRadioButtonsViewModel: CheckBoxAndRadioButtonsViewModel by viewModels()
    private val formFieldViewModel: FormFieldViewModel by viewModels()
    private val signingViewModel: SigningViewModel by viewModels()
    private val textSearchViewModel: TextSearchViewModel by viewModels()
    private val bookmarkViewModel: BookmarkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = HomeScreen.pageId
                ) {

                    composable(route = HomeScreen.pageId) {
                        HomeScreen.OpenHomeScreen(navController, activityViewModel)
                    }

                    composable(route = DocumentScreen.getRoute()) {
                        DocumentScreen.openDetailsScreen(navController = navController, activityViewModel, documentPageViewModel)
                    }

                    composable(route = FormFieldsScreen.getRoute()) {
                        FormFieldsScreen.openDetailsScreen(navController = navController, activityViewModel, formFieldViewModel)
                    }

                    composable(route = CheckBoxRadioButtonsScreen.getRoute()) {
                        CheckBoxRadioButtonsScreen.openDetailsScreen(navController = navController, activityViewModel, checkBoxAndRadioButtonsViewModel)
                    }

                    composable(route = SigningScreen.getRoute()) {
                        SigningScreen.openDetailsScreen(navController = navController, activityViewModel, signingViewModel)
                    }

                    composable(route = TextSearchScreen.getRoute()) {
                        TextSearchScreen.openDetailsScreen(navController = navController, activityViewModel, textSearchViewModel)
                    }

                    composable(route = AnnotationScreen.getRoute()) {
                        AnnotationScreen.openDetailsScreen(navController = navController, activityViewModel, annotationViewModel)
                    }

                    composable(route = BookmarkScreen.getRoute()) {
                        BookmarkScreen.openDetailsScreen(navController = navController, activityViewModel, bookmarkViewModel)
                    }
                }
            }
        }
    }
}