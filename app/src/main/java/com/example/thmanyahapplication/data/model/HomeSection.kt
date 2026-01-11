package com.example.thmanyahapplication.data.model

import com.google.gson.annotations.SerializedName


data class ThmanyahResponse(
    val sections: List<HomeSection>? = emptyList(),
    val pagination: Pagination
)

data class SearchResponse(
    val sections: List<HomeSection>? = emptyList()
)

data class Pagination(
    @SerializedName("next_page")
    val nextPage: String,
    @SerializedName("total_pages")
    val totalPages: Int
)

data class HomeSection(
    val name: String?,
    val type: String?,
    @SerializedName("content_type")
    val contentType: String?,
    val order: String,
    val content: List<ContentItem>
)

data class ContentItem(
    @SerializedName("podcast_id")
    val podcastId: String? = null,
    @SerializedName("episode_count")
    val episodeCount: Int? = null,
    @SerializedName("episode_id")
    val episodeId: String? = null,
    @SerializedName("episode_type")
    val episodeType: String? = null,
    @SerializedName("podcast_name")
    val podcastName: String? = null,
    @SerializedName("audio_url")
    val audioUrl: String? = null,
    @SerializedName("separated_audio_url")
    val separatedAudioUrl: String? = null,
    @SerializedName("release_date")
    val releaseDate: String? = null,
    @SerializedName("audiobook_id")
    val audiobookId: String? = null,
    @SerializedName("article_id")
    val articleId: String? = null,
    @SerializedName("author_name")
    val authorName: String? = null,
    val name: String,
    val description: String? = null,
    @SerializedName("avatar_url")
    val avatarUrl: String? = null,
    val duration: Int? = null,
    val language: String? = null,
)

enum class SectionLayoutType {
    SQUARE,
    BIG_SQUARE,
    TWO_LINES_GRID,
    QUEUE,
    UNKNOWN
}

enum class ContentKind {
    PODCAST,
    EPISODE,
    AUDIO_BOOK,
    AUDIO_ARTICLE,
    UNKNOWN
}

fun HomeSection.layoutType(): SectionLayoutType = when (type?.lowercase()) {
    "square" -> SectionLayoutType.SQUARE
    "big_square", "big square" -> SectionLayoutType.BIG_SQUARE
    "2_lines_grid", "2-lines-grid", "2linesgrid" -> SectionLayoutType.TWO_LINES_GRID
    "queue" -> SectionLayoutType.QUEUE
    else -> SectionLayoutType.UNKNOWN
}

fun HomeSection.contentKind(): ContentKind = when (contentType?.lowercase()) {
    "podcast" -> ContentKind.PODCAST
    "episode" -> ContentKind.EPISODE
    "audio_book", "audiobook" -> ContentKind.AUDIO_BOOK
    "audio_article" -> ContentKind.AUDIO_ARTICLE
    else -> ContentKind.UNKNOWN
}
