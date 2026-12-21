package ru.gorinih.pickin.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import ru.gorinih.pickin.R
import ru.gorinih.pickin.ui.PreviewTheme
import ru.gorinih.pickin.ui.models.MediaItem
import ru.gorinih.pickin.ui.models.StatusJob
import ru.gorinih.pickin.ui.theme.PickInTheme
import ru.gorinih.pickin.ui.views.DividerHorizontalTransparent
import ru.gorinih.pickin.ui.views.ElevateButton
import ru.gorinih.pickin.ui.views.ItemMediaCard

/**
 * Created by Igor Abdulganeev on 30.10.2026
 */

@Composable
fun PreviewScreen(
    listMedia: ImmutableList<MediaItem>,
    job: () -> StatusJob,
    selectedList: () -> ImmutableList<String>,
    downloadedList: () -> ImmutableList<String>,
    onStartDownload: () -> Unit,
    onClickMedia: (String) -> Unit,
    onShareMedia: ((String) -> Unit)?
) {
    val listPreviewState = rememberLazyGridState()
    val selectedMedia = selectedList()
    val downloadedMedia = downloadedList()

    if (listMedia.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(size = 20.dp)
                )
        ) {
            ElevateButton(
                text = {
                    Text(
                        text = stringResource(
                            R.string.button_text_selected_download,
                            selectedMedia.count { s -> !downloadedMedia.contains(s) }
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp, horizontal = 8.dp),
                enabled = selectedMedia.isNotEmpty() && job() == StatusJob.WAITING_JOB &&
                        !downloadedMedia.containsAll(selectedMedia),
                onSavedClick = onStartDownload
            )
            DividerHorizontalTransparent(modifier = Modifier.padding(vertical = 2.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                state = listPreviewState
            ) {
                items(listMedia, key = { it.previewUrl }) { item ->
                    ItemMediaCard(
                        media = item,
                        isSelected = selectedMedia.contains(item.previewUrl),
                        isDownload = downloadedMedia.contains(item.previewUrl),
                        onClick = { previewUrl ->
                            if (job() == StatusJob.WAITING_JOB)
                                onClickMedia(previewUrl)
                        },
                        onShare = if (onShareMedia == null) null
                        else { url ->
                            if (job() == StatusJob.WAITING_JOB) {
                                onShareMedia(url)
                            }
                        }
                    )
                }
            }
        }
    }
}

@PreviewTheme
@Composable
fun PreviewScreenPreview() {
    PickInTheme() {
        PreviewScreen(
            listMedia = listOf(
                MediaItem(
                    isVideo = false,
                    previewUrl = "preview1",
                    mediaUrl = "media1",
                    width = 120,
                    height = 120,
                    author = "Pre Author",
                    nickName = "@Nick",
                    sharedUrl = "shared1"
                ),
                MediaItem(
                    isVideo = true,
                    previewUrl = "preview2",
                    mediaUrl = "media2",
                    width = 120,
                    height = 120,
                    author = "Pre Author",
                    nickName = "@Nick",
                    sharedUrl = "shared2"
                ),
                MediaItem(
                    isVideo = false,
                    previewUrl = "preview3",
                    mediaUrl = "media3",
                    width = 120,
                    height = 120,
                    author = "Pre Author",
                    nickName = "@Nick",
                    sharedUrl = "shared3"
                ),
            ).toImmutableList(),
            job = { StatusJob.WAITING_JOB },
            selectedList = { listOf<String>("preview2").toImmutableList() },
            downloadedList = { emptyList<String>().toImmutableList() },
            onStartDownload = {},
            onClickMedia = {},
            onShareMedia = {}
        )
    }
}