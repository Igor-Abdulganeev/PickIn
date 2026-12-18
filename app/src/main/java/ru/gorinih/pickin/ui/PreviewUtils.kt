package ru.gorinih.pickin.ui

import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_NO
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Dark", uiMode = UI_MODE_NIGHT_YES, locale = "ru")
@Preview(name = "Light", uiMode = UI_MODE_NIGHT_NO, locale = "ru", showBackground = true)
annotation class PreviewTheme