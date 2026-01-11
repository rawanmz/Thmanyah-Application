package com.example.thmanyahapplication.domain

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.remote.ThmanyahApi
import com.example.thmanyahapplication.data.paging.HomeSectionsPagingSource
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@ViewModelScoped
class GetHomeSectionsUseCase @Inject constructor(
    private val thmanyahApi: ThmanyahApi
) {
     operator fun invoke(): Flow<PagingData<HomeSection>> {
        return Pager(
            config = PagingConfig(pageSize = 20, prefetchDistance = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                HomeSectionsPagingSource(
                    thmanyahApi,
                )
            }
        ).flow
    }
}

