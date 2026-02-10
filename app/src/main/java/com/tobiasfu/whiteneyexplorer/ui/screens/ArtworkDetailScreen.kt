package com.tobiasfu.whiteneyexplorer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tobiasfu.whiteneyexplorer.data.repository.ArtworkStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtworkDetailScreen(artworkId: String, onBack: () -> Unit = {}) {
    val artwork = ArtworkStore.get(artworkId)

    if (artwork == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Artwork not found")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
    ) {
        artwork.attributes.images?.firstOrNull()?.url?.let { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = artwork.attributes.title,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            artwork.attributes.displayArtistText?.let { artist ->
                Text(
                    text = artist,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Text(
                text = artwork.attributes.title,
                fontSize = 18.sp,
                fontStyle = FontStyle.Italic
            )

            artwork.attributes.displayDate?.let { date ->
                Text(
                    text = date,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            artwork.attributes.medium?.let {
                MetadataRow(label = "MEDIUM", value = it)
            }
            artwork.attributes.dimensions?.let {
                MetadataRow(label = "DIMENSIONS", value = it)
            }
            artwork.attributes.classification?.let {
                MetadataRow(label = "CLASSIFICATION", value = it)
            }
            artwork.attributes.accessionNumber?.let {
                MetadataRow(label = "ACCESSION NUMBER", value = it)
            }
            artwork.attributes.creditLine?.let {
                MetadataRow(label = "CREDIT", value = it)
            }
            artwork.attributes.onView?.let { onView ->
                MetadataRow(label = "ON VIEW", value = if (onView) "Yes" else "No")
            }
        }

        val description = stripHtml(artwork.attributes.description)
        if (description != null) {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Text(
                text = description,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)
            )
        }

        val visualDesc = artwork.attributes.aiAltText ?: artwork.attributes.altText
        if (visualDesc != null) {
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "VISUAL DESCRIPTION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = Color.Gray
                )
                Text(text = visualDesc)
            }
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
    } // Scaffold
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 14.sp
        )
    }
}

private fun stripHtml(html: String?): String? {
    if (html.isNullOrBlank()) return null
    val stripped = html
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&nbsp;", " ")
        .trim()
    return stripped.ifEmpty { null }
}
