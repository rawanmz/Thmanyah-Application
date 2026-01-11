package com.example.thmanyahapplication.ui.theme.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.model.TestTags
import com.example.thmanyahapplication.data.model.UIState

@Composable
fun SearchRoute(
    modifier: Modifier = Modifier,
    query: String,
    state: UIState<List<HomeSection>>,
    onQueryChange: (String) -> Unit
) {
    Column(modifier = modifier.padding(16.dp)) {

        SearchBar(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = {
                onQueryChange(query)
            }
        )
        when (state) {
            is UIState.Loading -> Box(Modifier.testTag(TestTags.Search.LOADING)) {
                FullScreenLoading()
            }

            is UIState.Error -> Box(Modifier.testTag(TestTags.Search.ERROR)) {
                FullScreenError(
                    message = state.error,
                    onRetry = { onQueryChange(query) }
                )
            }

            is UIState.Empty -> Text(
                text = state.message ?: "No results",
                modifier = Modifier.testTag(TestTags.Search.EMPTY)
            )

            is UIState.Success -> {
                val sections = state.data ?: emptyList()
                LazyColumn(modifier = Modifier.testTag(TestTags.Search.RESULTS)) {
                    items(sections) { item ->
                        SectionBlock(section = item)
                    }
                }
            }
        }
    }
}


@Composable
private fun SearchBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit, // what happens when user presses IME Search
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth().testTag(TestTags.Search.FIELD),
        singleLine = true,
        label = { Text("Search") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                }
            }
        },
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search,
            capitalization = KeyboardCapitalization.None,
            autoCorrect = true
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                // close keyboard
                focusManager.clearFocus()
                onSearch()
            }
        )
    )
}
