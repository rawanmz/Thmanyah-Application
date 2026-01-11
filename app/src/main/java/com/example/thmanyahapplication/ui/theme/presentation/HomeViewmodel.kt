package com.example.thmanyahapplication.ui.theme.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.model.UIState
import com.example.thmanyahapplication.domain.GetHomeSectionsUseCase
import com.example.thmanyahapplication.domain.SearchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewmodel @Inject constructor(
    private val getHomeSectionsUseCase: GetHomeSectionsUseCase,
    private val searchUseCase: SearchUseCase
) : ViewModel() {

    val homeSectionsFlow = getHomeSectionsUseCase.invoke().cachedIn(viewModelScope)

    private val queryFlow = MutableStateFlow("")
    val query: StateFlow<String> = queryFlow.asStateFlow()


    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchUiState: StateFlow<UIState<List<HomeSection>>> =
        queryFlow
            .map { it.trim() }
            .debounce(200)
            .distinctUntilChanged()
            .flatMapLatest { q ->
                flow {
                    if (q.isBlank()) {
                        emit(UIState.Empty())
                    } else {
                        emit(UIState.Loading())
                        emit(searchUseCase(q))
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UIState.Empty()
            )

    fun onQueryChange(value: String) {
        queryFlow.value = value
    }

}
