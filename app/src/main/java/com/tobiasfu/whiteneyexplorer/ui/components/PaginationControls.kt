package com.tobiasfu.whiteneyexplorer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPageClick: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPrevious,
            enabled = hasPrevious
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous page",
                tint = if (hasPrevious) Color.Black else Color.LightGray
            )
        }

        val visiblePages = computeVisiblePages(currentPage, totalPages)
        visiblePages.forEach { page ->
            if (page == -1) {
                Text(
                    text = "–",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (page == currentPage) Color.Black else Color.Transparent)
                        .clickable { onPageClick(page) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$page",
                        fontSize = 14.sp,
                        fontWeight = if (page == currentPage) FontWeight.Bold else FontWeight.Normal,
                        color = if (page == currentPage) Color.White else Color.Black
                    )
                }
            }
        }

        IconButton(
            onClick = onNext,
            enabled = hasNext
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next page",
                tint = if (hasNext) Color.Black else Color.LightGray
            )
        }
    }
}

private fun computeVisiblePages(current: Int, total: Int): List<Int> {
    if (total <= 1) return listOf(1)

    val pages = mutableListOf<Int>()
    pages.add(1)

    if (current > 3) pages.add(-1)

    val rangeStart = maxOf(2, current - 1)
    val rangeEnd = minOf(total - 1, current + 1)
    for (p in rangeStart..rangeEnd) {
        if (p > 1 && p < total) pages.add(p)
    }

    if (current < total - 2) pages.add(-1)

    if (total > 1) pages.add(total)

    return pages
}
