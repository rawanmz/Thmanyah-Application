package com.example.thmanyahapplication.domain

import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.model.UIState
import com.example.thmanyahapplication.data.remote.ThmanyahApi
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Inject

@ViewModelScoped
class SearchUseCase @Inject constructor(
    private val thmanyahApi: ThmanyahApi
) {
    suspend operator fun invoke(query: String): UIState<List<HomeSection>> {
        return try {
            val response = thmanyahApi.search(query = query)
            if (response.isSuccessful && response.body()?.sections?.isNotEmpty() == true) {
                UIState.Success(response.body()?.sections)
            } else {
                UIState.Empty(message = response.message().toString())
            }
        } catch (e: Exception) {
            UIState.Error(e.message.toString())
        }
    }
}