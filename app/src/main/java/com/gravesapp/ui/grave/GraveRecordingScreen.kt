package com.gravesapp.ui.grave

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gravesapp.ui.components.GpsStatusChip
import com.gravesapp.ui.components.PersonCard
import com.gravesapp.ui.components.PhotoStrip
import com.gravesapp.ui.components.RecentGravesStrip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GraveRecordingScreen(
    cemeteryId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToGraveList: (Long) -> Unit,
    onNavigateToCamera: (Long) -> Unit,
    viewModel: GraveRecordingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(cemeteryId) {
        viewModel.initialize(cemeteryId)
    }

    if (state.showNoPersonDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissNoPersonDialog,
            title = { Text("No person recorded") },
            text = { Text("No person name has been entered. Save this grave anyway?") },
            confirmButton = {
                TextButton(onClick = { viewModel.saveGraveAndNext(forceWithoutPerson = true) }) {
                    Text("Save anyway")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissNoPersonDialog) {
                    Text("Go back")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Record grave", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${state.cemeteryName} — ${state.graveCount} recorded",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToGraveList(cemeteryId) }) {
                        Icon(Icons.Default.List, contentDescription = "View graves")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.saveGraveAndDuplicate() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !state.isSaving
                    ) {
                        Text("Save & duplicate")
                    }
                    Button(
                        onClick = { viewModel.saveGraveAndNext() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !state.isSaving
                    ) {
                        Text("Save & next")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Recent graves strip
            RecentGravesStrip(recentGraves = state.recentGraves)

            // Grave label with auto-increment
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.graveLabel,
                    onValueChange = viewModel::updateGraveLabel,
                    label = { Text("Row / plot (e.g. B-12)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(
                    onClick = viewModel::incrementLabel,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increment label")
                }
            }

            // Person fields (primary person inline, additional in cards)
            Text("People on this grave", style = MaterialTheme.typography.titleSmall)

            state.persons.forEachIndexed { index, person ->
                PersonCard(
                    index = index,
                    person = person,
                    onUpdate = { updater -> viewModel.updatePerson(index, updater) },
                    onRemove = if (state.persons.size > 1) {
                        { viewModel.removePerson(index) }
                    } else null
                )
            }

            OutlinedButton(
                onClick = viewModel::addPerson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add another person")
            }

            // Photos (moved up — key field for bulk entry)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onNavigateToCamera(cemeteryId) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Take photo")
                }
            }

            if (state.photos.isNotEmpty()) {
                PhotoStrip(
                    photos = state.photos,
                    onRemove = viewModel::removePhoto
                )
            }

            // GPS status (informational, auto-captures on save)
            GpsStatusChip(
                locationResult = state.locationResult,
                onRefresh = viewModel::refreshLocation
            )

            // Collapsible: Inscription, Notes, extra details
            FilledTonalButton(
                onClick = viewModel::toggleMoreDetails,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    if (state.showMoreDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (state.showMoreDetails) "Hide extra fields" else "Inscription, notes & more")
            }

            AnimatedVisibility(visible = state.showMoreDetails) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.inscription,
                        onValueChange = viewModel::updateInscription,
                        label = { Text("Inscription text") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = viewModel::updateNotes,
                        label = { Text("Notes (condition, symbols, etc.)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Extra padding for bottom bar
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
