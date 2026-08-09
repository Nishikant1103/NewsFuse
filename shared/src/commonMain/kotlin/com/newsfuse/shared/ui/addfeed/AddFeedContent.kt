package com.newsfuse.shared.ui.addfeed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.newsfuse.app.core.ui.theme.LocalAppDimensions

data class AddFeedStrings(
    val help: String,
    val nameLabel: String,
    val urlLabel: String,
    val invalidUrl: String,
    val addButton: String,
)

@Composable
fun AddFeedContent(
    paddingValues: PaddingValues,
    strings: AddFeedStrings,
    loading: Boolean,
    onSubmit: (name: String, url: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    val validUrl = remember(url) { isValidFeedUrl(url) }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val brush = remember(primary, secondary, tertiary) {
        Brush.linearGradient(listOf(primary, secondary, tertiary))
    }

    Column(modifier = Modifier.padding(paddingValues)) {
        Text(
            text = strings.help,
            modifier = Modifier.padding(LocalAppDimensions.dimen8),
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(strings.nameLabel) },
            textStyle = TextStyle(brush = brush),
            modifier = Modifier.padding(LocalAppDimensions.dimen8),
            enabled = !loading,
        )
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text(strings.urlLabel) },
            textStyle = TextStyle(brush = brush),
            modifier = Modifier.padding(LocalAppDimensions.dimen8),
            enabled = !loading,
            isError = url.isNotEmpty() && !validUrl,
            supportingText = {
                if (url.isNotEmpty() && !validUrl) Text(strings.invalidUrl)
            },
        )
        ElevatedButton(
            modifier = Modifier.padding(LocalAppDimensions.dimen8),
            enabled = name.isNotBlank() && validUrl && !loading,
            onClick = { onSubmit(name.trim(), url.trim()) },
        ) {
            Text(strings.addButton)
        }
    }

    if (loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(enabled = false) {}
                .wrapContentSize(Alignment.Center),
        ) {
            CircularProgressIndicator()
        }
    }
}

fun isValidFeedUrl(value: String): Boolean {
    val url = value.trim()
    if (url.any(Char::isWhitespace)) return false
    val remainder = when {
        url.startsWith("https://", ignoreCase = true) -> url.drop(8)
        url.startsWith("http://", ignoreCase = true) -> url.drop(7)
        else -> return false
    }
    val host = remainder.substringBefore('/').substringBefore('?').substringBefore('#')
    return host.contains('.') && !host.startsWith('.') && !host.endsWith('.')
}
