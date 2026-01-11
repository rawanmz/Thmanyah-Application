package com.example.thmanyahapplication.ui.theme.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.paging.PagingData
import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.model.TestTags
import com.example.thmanyahapplication.data.model.ThmanyahTab
import com.example.thmanyahapplication.data.model.UIState
import kotlinx.coroutines.flow.Flow

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    homeSectionsFlow: Flow<PagingData<HomeSection>>,
    query: String,
    searchState: UIState<List<HomeSection>>,
    onQueryChange: (String) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(ThmanyahTab.HOME) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    modifier = Modifier.testTag(TestTags.Tabs.HOME),
                    selected = selectedTab == ThmanyahTab.HOME,
                    onClick = { selectedTab = ThmanyahTab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    modifier = Modifier.testTag(TestTags.Tabs.SEARCH),
                    selected = selectedTab == ThmanyahTab.SEARCH,
                    onClick = { selectedTab = ThmanyahTab.SEARCH },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") }
                )
                NavigationBarItem(
                    modifier = Modifier.testTag(TestTags.Tabs.ACCOUNT),
                    selected = selectedTab == ThmanyahTab.ACCOUNT,
                    onClick = { selectedTab = ThmanyahTab.ACCOUNT },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Account") },
                    label = { Text("Account") }
                )
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            when (selectedTab) {
                ThmanyahTab.HOME -> HomeRoute(
                    modifier = Modifier.fillMaxSize().testTag(TestTags.Screens.HOME),
                    sectionsFlow = homeSectionsFlow
                )

                ThmanyahTab.SEARCH -> SearchRoute(
                    modifier = Modifier.fillMaxSize().testTag(TestTags.Screens.SEARCH),
                    query = query,                 // ✅ uses passed query
                    state = searchState,
                    onQueryChange = onQueryChange  // ✅ uses passed callback
                )

                ThmanyahTab.ACCOUNT -> AccountRoute(
                    modifier = Modifier.fillMaxSize().testTag(TestTags.Screens.ACCOUNT)
                )
            }
        }
    }
}

