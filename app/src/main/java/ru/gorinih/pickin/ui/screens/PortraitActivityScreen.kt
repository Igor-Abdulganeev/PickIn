package ru.gorinih.pickin.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.toImmutableList
import ru.gorinih.pickin.R
import ru.gorinih.pickin.ui.PreviewTheme
import ru.gorinih.pickin.ui.models.EventImageCopy
import ru.gorinih.pickin.ui.models.MediaItem
import ru.gorinih.pickin.ui.models.ResultMessage
import ru.gorinih.pickin.ui.models.ScreenBlocks
import ru.gorinih.pickin.ui.models.TypeResult
import ru.gorinih.pickin.ui.models.UiState
import ru.gorinih.pickin.ui.theme.PickInTheme
import ru.gorinih.pickin.ui.views.ChipItem

/**
 * Created by Igor Abdulganeev on 06.11.2026
 */

@Composable
fun PortraitActivityScreen(
    imageCopyState: UiState,
    event: (EventImageCopy) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            ChipItem(
                text = {
                    Text(
                        text = stringResource(R.string.button_text_settings),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                index = 0,
                isSelected = imageCopyState.blocks[ScreenBlocks.SETTINGS] == true,
                leadIcon = null,
                onClick = {
                    if (
                        imageCopyState.blocks[ScreenBlocks.HELP] == true &&
                        imageCopyState.blocks[ScreenBlocks.SETTINGS] == false
                    ) event(EventImageCopy.RotateVisibilityHelp)
                    event(EventImageCopy.RotateVisibilitySettings)
                }
            )
            ChipItem(
                text = {
                    Text(
                        text = stringResource(R.string.button_text_help),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                index = 1,
                isSelected = imageCopyState.blocks[ScreenBlocks.HELP] == true,
                leadIcon = null,
                onClick = {
                    if (
                        imageCopyState.blocks[ScreenBlocks.SETTINGS] == true &&
                        imageCopyState.blocks[ScreenBlocks.HELP] == false
                    ) event(EventImageCopy.RotateVisibilitySettings)
                    event(EventImageCopy.RotateVisibilityHelp)
                }
            )
            ChipItem(
                text = {
                    Icon(imageVector = Icons.Outlined.EditNote, contentDescription = null)
                },
                index = 2,
                isSelected = imageCopyState.blocks[ScreenBlocks.INPUT] == true,
                leadIcon = null,
                onClick = {
                    event(EventImageCopy.RotateVisibilityInput)
                }
            )
        }
        StatusScreen(
            result = { imageCopyState.result },
        )

        AnimatedVisibility(
            visible = imageCopyState.blocks[ScreenBlocks.INPUT] == true
        ) {
            EnterUrlScreen(
                modifier = Modifier.padding(bottom = 8.dp),
                url = { imageCopyState.url },
                job = { imageCopyState.job },
                onChangeUrl = { newUrl ->
                    event(EventImageCopy.OnChangeUrl(newUrl = newUrl))
                },
                onDownloadUrl = {
                    if (imageCopyState.blocks[ScreenBlocks.SETTINGS] == true) event(EventImageCopy.RotateVisibilitySettings)
                    if (imageCopyState.blocks[ScreenBlocks.HELP] == true) event(EventImageCopy.RotateVisibilityHelp)
                    event(EventImageCopy.GetPostData)
                },
                onClear = { event(EventImageCopy.ClearData()) }
            )
        }
        AnimatedVisibility(
            visible = imageCopyState.blocks[ScreenBlocks.HELP] == true
        ) {
            HelpScreen()
        }
        AnimatedVisibility(
            visible = imageCopyState.blocks[ScreenBlocks.SETTINGS] == true
        ) {
            SettingsScreen(
                selectedDownloadType = { imageCopyState.selectedTypeDownload },
                selectedMediaType = { imageCopyState.selectedMediaDownload },
                selectedAutoComplete = { imageCopyState.selectedAutoComplete },
                onClickDownloadType = {
                    event(EventImageCopy.OnChangeTypeDownload(index = it))
                },
                onClickMediaType = {
                    event(EventImageCopy.OnChangeMediaDownload(index = it))
                },
                onClickAutoComplete = {
                    event(EventImageCopy.OnChangeAutoComplete(value = it))
                },
                onClickCache = {
                    event(EventImageCopy.ClearCache)
                }
            )
        }
        AnimatedVisibility(
            visible = imageCopyState.blocks[ScreenBlocks.PREVIEW] == true
        ) {
            PreviewScreen(
                job = { imageCopyState.job },
                listMedia = imageCopyState.listMedia.toImmutableList(),
                selectedList = { imageCopyState.selectedList },
                downloadedList = { imageCopyState.downloadedList },
                onStartDownload = {
                    event(EventImageCopy.GetSelectedData)
                },
                onClickMedia = {
                    event(EventImageCopy.SelectData(previewUrl = it))
                },
                onShareMedia = when (imageCopyState.isShare) {
                    true -> { url -> event(EventImageCopy.ShareMedia(url)) }
                    false -> null
                }
            )
        }
    }

}

@PreviewTheme
@Composable
fun PortraitActivityScreenPreview(
) {
    PickInTheme {
        PortraitActivityScreen(
            imageCopyState = UiState(
                url = "тестовый url",
                result = ResultMessage(R.string.result_message_start, TypeResult.DONE),
                selectedList = emptyList<String>().toImmutableList(),
                downloadedList = emptyList<String>().toImmutableList(),
                listMedia = listOf(
                    MediaItem(
                        isVideo = false,
                        previewUrl = "R.drawable.insta_top",
                        mediaUrl = "tmp"
                    ),
                    MediaItem(
                        isVideo = false,
                        previewUrl = "tmp",
                        mediaUrl = "tmp"
                    )
                )
            )
        ) {}
    }
}