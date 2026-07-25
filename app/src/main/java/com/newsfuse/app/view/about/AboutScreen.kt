package com.newsfuse.app.view.about

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.newsfuse.app.R
import com.newsfuse.app.core.ui.theme.LocalAppDimensions

@Composable
fun AboutScreen(paddingValues: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(LocalAppDimensions.dimen16),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.about_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(LocalAppDimensions.dimen32))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(LocalAppDimensions.dimen16),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.developer_name),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(LocalAppDimensions.dimen8))
                Text(
                    text = stringResource(R.string.contact_email),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(LocalAppDimensions.dimen8))
                Text(
                    text = stringResource(R.string.website_url),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(LocalAppDimensions.dimen16))

        Text(
            text = stringResource(R.string.news_aggregator_note),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
