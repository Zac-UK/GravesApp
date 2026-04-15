package com.gravesapp.ui.components

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoStrip(
    photos: List<Uri>,
    onRemove: (Uri) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf<Uri?>(null) }
    var showPreview by remember { mutableStateOf<Uri?>(null) }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(photos) { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .combinedClickable(
                        onClick = { showPreview = uri },
                        onLongClick = { showDeleteDialog = uri }
                    )
            )
        }
    }

    showDeleteDialog?.let { uri ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete photo?") },
            confirmButton = {
                TextButton(onClick = {
                    onRemove(uri)
                    showDeleteDialog = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    showPreview?.let { uri ->
        AlertDialog(
            onDismissRequest = { showPreview = null },
            confirmButton = {
                TextButton(onClick = { showPreview = null }) {
                    Text("Close")
                }
            },
            text = {
                AsyncImage(
                    model = uri,
                    contentDescription = "Photo preview",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }
}
