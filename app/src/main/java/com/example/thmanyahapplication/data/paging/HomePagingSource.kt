package com.example.thmanyahapplication.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.thmanyahapplication.data.remote.ThmanyahApi
import com.example.thmanyahapplication.data.model.HomeSection

class HomeSectionsPagingSource(
    private val thmanyahApi: ThmanyahApi,
) : PagingSource<Int, HomeSection>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, HomeSection> {
        return try {
            val currentPage = params.key ?: 1
            val homeSection =
                thmanyahApi.getHomeSections(
                    page = currentPage
                )
            LoadResult.Page(
                data = homeSection.body()?.sections.orEmpty(),
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (homeSection.body()?.sections?.isEmpty() == true ||
                    currentPage == homeSection.body()?.pagination?.totalPages
                ) null else currentPage + 1
            )

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, HomeSection>): Int? {
        return state.anchorPosition?.let { position ->
            val anchorPage = state.closestPageToPosition(position)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}