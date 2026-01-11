package com.example.thmanyahapplication.ui.theme.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.example.thmanyahapplication.data.model.ContentItem
import com.example.thmanyahapplication.data.model.ContentKind
import com.example.thmanyahapplication.data.model.HomeSection
import com.example.thmanyahapplication.data.model.SectionLayoutType
import com.example.thmanyahapplication.data.model.contentKind
import com.example.thmanyahapplication.data.model.layoutType
import kotlinx.coroutines.flow.Flow

@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    sectionsFlow: Flow<PagingData<HomeSection>>,
) {
    val sections = sectionsFlow.collectAsLazyPagingItems()

    HomeScreen(
        modifier = modifier,
        sections = sections,
    )
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    sections: LazyPagingItems<HomeSection>,
) {
    LazyColumn(modifier = modifier.padding(16.dp)) {
        items(
            count = sections.itemCount,
        ) { index ->
            val section = sections[index] ?: return@items
            SectionBlock(
                section = section,
            )
        }
        item {
            when (val append = sections.loadState.append) {
                is LoadState.Loading -> {
                    LoadingRow()
                }

                is LoadState.Error -> {
                    ErrorRow(
                        message = append.error.message ?: "Something went wrong",
                        onRetry = { sections.retry() }
                    )
                }

                else -> Unit
            }
        }
    }

    when (val refresh = sections.loadState.refresh) {
        is LoadState.Loading -> FullScreenLoading()
        is LoadState.Error -> FullScreenError(
            message = refresh.error.message ?: "Failed to load",
            onRetry = { sections.retry() }
        )

        else -> Unit
    }
}

@Composable
fun SectionBlock(
    section: HomeSection,
) {
    val layout = section.layoutType()
    val kind = section.contentKind()
    Column {
        SectionHeader(title = section.name.orEmpty())

        when (layout) {
            SectionLayoutType.SQUARE -> {
                SquareSectionRow(
                    section = section,
                    kind = kind
                )
            }

            SectionLayoutType.BIG_SQUARE -> {
                BigSquareSectionRow(
                    section = section,
                    kind = kind,
                )
            }

            SectionLayoutType.TWO_LINES_GRID -> {
                TwoLinesGridSection(
                    section = section,
                    kind = kind
                )
            }

            SectionLayoutType.QUEUE -> {
                QueueSection(
                    section = section,
                    kind = kind
                )
            }

            SectionLayoutType.UNKNOWN -> {
                SquareSectionRow(
                    section = section,
                    kind = kind
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    modifier: Modifier = Modifier,
    title: String,
    actionText: String? = null, //view all not used now we don't have detail screen
    onActionClick: (() -> Unit)? = null,
) {
    if (title.isBlank() && actionText.isNullOrBlank()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (!actionText.isNullOrBlank() && onActionClick != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onActionClick)
            )
        }
    }
}

@Composable
private fun SquareSectionRow(
    section: HomeSection,
    kind: ContentKind,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(
            items = section.content,
        ) { item ->
            when (kind) {
                ContentKind.PODCAST -> PodcastSquareCard(item)
                ContentKind.EPISODE -> EpisodeSquareCard(item)
                ContentKind.AUDIO_BOOK -> AudioBookSquareCard(item)
                ContentKind.AUDIO_ARTICLE -> AudioArticleSquareCard(item)
                else -> GenericSquareCard(item)
            }
        }
    }
}

@Composable
private fun BigSquareSectionRow(
    section: HomeSection,
    kind: ContentKind
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(
            section.content,
        ) { item ->
            when (kind) {
                ContentKind.EPISODE -> EpisodeBigCard(item)
                ContentKind.PODCAST -> PodcastBigCard(item)
                else -> GenericBigCard(item)
            }
        }
    }
}

@Composable
private fun TwoLinesGridSection(
    section: HomeSection,
    kind: ContentKind
) {
    LazyHorizontalGrid(
        rows = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            count = section.content.size,
        ) { index ->
            val item = section.content[index]
            when (kind) {
                ContentKind.EPISODE -> EpisodeTwoLineCard(item = item)
                ContentKind.PODCAST -> PodcastTwoLineCard(item = item)
                else -> GenericTwoLineCard(item = item)
            }
        }
    }
}

@Composable
private fun QueueSection(
    section: HomeSection,
    kind: ContentKind
) {
    Card(
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            section.content.forEach { item ->
                when (kind) {
                    ContentKind.EPISODE -> EpisodeQueueRow(item)
                    ContentKind.PODCAST -> PodcastQueueRow(item)
                    else -> GenericQueueRow(item)
                }
            }
        }
    }
}

@Composable
private fun PodcastSquareCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(140.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                AsyncImage(
                    model = item.avatarUrl,
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${item.episodeCount ?: 0} podcasts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EpisodeTwoLineCard(
    modifier: Modifier = Modifier,
    item: ContentItem,
) {
    TwoLineMediaCard(
        title = item.name,
        subtitle = item.authorName ?: item.podcastName ?: "",
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun FullScreenLoading(
    modifier: Modifier = Modifier,
    message: String = "Loading..."
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FullScreenError(
    modifier: Modifier = Modifier,
    message: String,
    onRetry: () -> Unit,
    title: String = "Something went wrong",
    retryText: String = "Retry"
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text(retryText)
            }
        }
    }
}


@Composable
fun LoadingRow(
    modifier: Modifier = Modifier,
    message: String = "Loading more..."
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun ErrorRow(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryText: String = "Retry"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(12.dp))
        OutlinedButton(onClick = onRetry) {
            Text(retryText)
        }
    }
}


private val SquareCardWidth = 140.dp
private val SquareCardImageSize = 140.dp
private val CardCorner = 16.dp

@Composable
fun EpisodeSquareCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    SquareMediaCard(
        title = item.name,
        subtitle = item.podcastName.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun AudioBookSquareCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    SquareMediaCard(
        title = item.name,
        subtitle = item.authorName.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun AudioArticleSquareCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    SquareMediaCard(
        title = item.name,
        subtitle = item.authorName.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun GenericSquareCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    SquareMediaCard(
        title = item.name,
        subtitle = item.description.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}


@Composable
private fun SquareMediaCard(
    title: String,
    subtitle: String,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    val cardModifier = modifier
        .width(SquareCardWidth)
        .padding(end = 12.dp)

    Column(
        modifier = cardModifier
    ) {
        Surface(
            tonalElevation = 1.dp,
            shape = RoundedCornerShape(CardCorner)
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier
                    .size(SquareCardImageSize)
                    .clip(RoundedCornerShape(CardCorner))
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val BigCardWidth = 220.dp
private val BigCardImageSize = 220.dp
private val BigCardCorner = 18.dp

@Composable
fun EpisodeBigCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    BigMediaCard(
        title = item.name,
        subtitle = item.podcastName.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun PodcastBigCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    val subtitle = item.episodeCount?.let { "$it episodes" }.orEmpty()
    BigMediaCard(
        title = item.name,
        subtitle = subtitle,
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun GenericBigCard(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    BigMediaCard(
        title = item.name,
        subtitle = item.description.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
private fun BigMediaCard(
    title: String,
    subtitle: String,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .requiredWidth(BigCardWidth)
            .padding(horizontal = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .requiredSize(BigCardImageSize)
                .clip(RoundedCornerShape(BigCardCorner))
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val TwoLineCardHeight = 84.dp
private val TwoLineThumbSize = 64.dp
private val TwoLineCorner = 14.dp

@Composable
fun PodcastTwoLineCard(
    modifier: Modifier = Modifier,
    item: ContentItem,
) {
    TwoLineMediaCard(
        title = item.name,
        subtitle = item.episodeCount?.let { "$it episodes" }.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
fun GenericTwoLineCard(
    modifier: Modifier = Modifier,
    item: ContentItem,
) {
    TwoLineMediaCard(
        title = item.name,
        subtitle = item.authorName ?: item.podcastName ?: "",
        imageUrl = item.avatarUrl,
        modifier = modifier,
    )
}

@Composable
private fun TwoLineMediaCard(
    title: String,
    subtitle: String,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    val baseModifier = modifier
        .height(TwoLineCardHeight)
        .widthIn(min = 260.dp)

    Surface(
        shape = RoundedCornerShape(TwoLineCorner),
        tonalElevation = 1.dp,
        modifier = baseModifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier
                    .size(TwoLineThumbSize)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private val QueueThumb = 44.dp

@Composable
fun EpisodeQueueRow(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    QueueRow(
        title = item.name,
        subtitle = item.podcastName.orEmpty(),
        imageUrl = item.avatarUrl,
        modifier = modifier
    )
}

@Composable
fun PodcastQueueRow(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    val subtitle = item.episodeCount?.let { "$it episodes" }.orEmpty()

    QueueRow(
        title = item.name,
        subtitle = subtitle,
        imageUrl = item.avatarUrl,
        modifier = modifier
    )
}

@Composable
fun GenericQueueRow(
    item: ContentItem,
    modifier: Modifier = Modifier
) {
    QueueRow(
        title = item.name,
        subtitle = item.authorName ?: item.podcastName ?: "",
        imageUrl = item.avatarUrl,
        modifier = modifier
    )
}

@Composable
private fun QueueRow(
    title: String,
    subtitle: String,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier
                    .size(QueueThumb)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
