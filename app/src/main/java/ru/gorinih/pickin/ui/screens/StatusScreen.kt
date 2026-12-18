package ru.gorinih.pickin.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.gorinih.pickin.ui.models.ResultMessage
import ru.gorinih.pickin.ui.models.TypeResult

/**
 * Created by Igor Abdulganeev on 17.12.2026
 */

@Composable
fun StatusScreen(
    result: () -> ResultMessage,
    modifier: Modifier = Modifier
) {
    val currentMessage = result()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            .border(
                1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(size = 20.dp)
            )
    ) {
        Text(
            text = stringResource(id = currentMessage.message, formatArgs = currentMessage.params),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            color = when (currentMessage.type) {
                TypeResult.DONE -> MaterialTheme.colorScheme.onSurface
                TypeResult.WORK -> MaterialTheme.colorScheme.tertiary
                TypeResult.ERROR -> MaterialTheme.colorScheme.error
            }
        )
    }

}