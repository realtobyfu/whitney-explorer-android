package com.tobiasfu.whiteneyexplorer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tobiasfu.whiteneyexplorer.data.model.Artwork

@Composable
fun ArtworkGridItem(artwork: Artwork) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val imageUrl = artwork.attributes.images?.firstOrNull()?.url

        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = artwork.attributes.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 260.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 200.dp)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NO IMAGE",
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = Color.Gray
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            artwork.attributes.displayArtistText?.let { artist ->
                Text(
                    text = artist,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = artwork.attributes.title,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            artwork.attributes.displayDate?.let { date ->
                Text(
                    text = date,
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
