package com.example.newsfuse.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.newsfuse.R
import com.example.newsfuse.core.ui.theme.NewsFuseTheme

/**
 * This Composable is designed to be rendered at 1024x500 for the Play Store Feature Graphic.
 */
@Composable
fun FeatureGraphic() {
    Box(
        modifier = Modifier
            .size(width = 1024.dp, height = 500.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3F51B5), // Deep Blue
                        Color(0xFF303F9F)  // Slightly darker
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo Icon
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_rss_feeds_logo),
                    contentDescription = null,
                    modifier = Modifier.size(90.dp),
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App Name
            Text(
                text = "News Fuse",
                color = Color.White,
                fontSize = 84.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            // Tagline
            Text(
                text = "Ignite Your Daily News Discovery",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 32.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}

@Preview(widthDp = 1024, heightDp = 500)
@Composable
fun PreviewFeatureGraphic() {
    NewsFuseTheme {
        FeatureGraphic()
    }
}
