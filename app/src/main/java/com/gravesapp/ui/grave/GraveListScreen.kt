package com.gravesapp.ui.grave

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gravesapp.data.db.entities.GraveEntity
import com.gravesapp.data.db.relations.GraveWithPersonsAndMedia

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraveListScreen(
    cemeteryId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToGraveDetail: (Long) -> Unit,
    viewModel: GraveListViewModel = hiltViewModel()
) {
    val graves by viewModel.getGraves(cemeteryId).collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf<GraveEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recorded graves") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (graves.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No graves recorded yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(graves, key = { it.grave.id }) { item ->
                    GraveListItem(
                        item = item,
                        onClick = { onNavigateToGraveDetail(item.grave.id) },
                        onDelete = { showDeleteDialog = item.grave }
                    )
                }
            }
        }
    }

    showDeleteDialog?.let { grave ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete grave?") },
            text = { Text("This grave and all its data will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGrave(grave)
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GraveListItem(
    item: GraveWithPersonsAndMedia,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.grave.graveLabel ?: "(no label)",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val firstPerson = item.persons.firstOrNull()
                if (firstPerson != null) {
                    val extra = if (item.persons.size > 1) " +${item.persons.size - 1} more" else ""
                    Text(
                        text = firstPerson.fullName + extra,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "(no persons)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (item.grave.gpsLat != null) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = "Has GPS",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
