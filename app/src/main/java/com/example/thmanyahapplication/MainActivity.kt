package com.example.thmanyahapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.thmanyahapplication.ui.theme.ThmanyahApplicationTheme
import com.example.thmanyahapplication.ui.theme.presentation.HomeViewmodel
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.thmanyahapplication.ui.theme.presentation.MainScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewmodel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ThmanyahApplicationTheme {
                val query by viewModel.query.collectAsState()
                val searchState by viewModel.searchUiState.collectAsState()

                MainScreen(
                    homeSectionsFlow = viewModel.homeSectionsFlow,
                    query = query,
                    searchState = searchState,
                    onQueryChange = viewModel::onQueryChange
                )
            }
        }
    }
}
