package ru.gorinih.pickin.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ClearAll
import androidx.compose.material.icons.outlined.Downloading
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.gorinih.pickin.R
import ru.gorinih.pickin.ui.models.StatusJob

/**
 * Created by Igor Abdulganeev on 21.10.2026
 */

@Composable
fun EnterUrlScreen(
    modifier: Modifier = Modifier,
    url: () -> String,
    job: () -> StatusJob,
    onChangeUrl: (String) -> Unit,
    onDownloadUrl: () -> Unit,
    onClear: () -> Unit,
) {
    val currentJob = job()
    val currentUrl = url()
    Column(modifier = modifier) {
        OutlinedTextField(
            value = currentUrl,
            enabled = currentJob == StatusJob.WAITING_JOB,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            onValueChange = onChangeUrl,
            label = { Text(text = stringResource(R.string.edit_text_label)) },
            shape = RoundedCornerShape(size = 10.dp),
            maxLines = 2,
            textStyle = MaterialTheme.typography.bodyMedium,
            trailingIcon = {
                if (currentUrl.isNotBlank()) {
                    Row {
                        IconButton(
                            enabled = currentJob == StatusJob.WAITING_JOB,
                            onClick = onClear
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ClearAll,
                                contentDescription = null
                            )
                        }
                        IconButton(
                            enabled = currentJob == StatusJob.WAITING_JOB,
                            onClick = onDownloadUrl
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Downloading,
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        )
    }
}