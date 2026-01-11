package com.example.thmanyahapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.paging.PagingData
import com.example.thmanyahapplication.data.model.UIState
import com.example.thmanyahapplication.ui.theme.ThmanyahApplicationTheme
import com.example.thmanyahapplication.ui.theme.presentation.MainScreen
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test

class MainScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNav_switches_between_tabs() {
        composeRule.setContent {
            ThmanyahApplicationTheme {
                MainScreen(
                    homeSectionsFlow = flowOf(PagingData.empty()),
                    query = "",
                    searchState = UIState.Empty(message = "Type to search"),
                    onQueryChange = {}
                )
            }
        }

        val robot = MainRobot(composeRule)

        robot.assertHomeVisible()

        robot.goToSearch()
            .assertSearchVisible()

        robot.goToAccount()
            .assertAccountVisible()

        robot.goToHome()
            .assertHomeVisible()
    }

    @Test
    fun search_typing_updates_text_field() {
        composeRule.setContent {
            ThmanyahApplicationTheme {
                var query by remember { mutableStateOf("") }

                MainScreen(
                    homeSectionsFlow = flowOf(PagingData.empty()),
                    query = query,
                    searchState = UIState.Empty(),
                    onQueryChange = { query = it }
                )
            }
        }

        MainRobot(composeRule)
            .goToSearch()
            .assertSearchVisible()
            .typeSearch("w")
            .assertSearchFieldHas("w")
    }

}
