package com.gravesapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gravesapp.ui.grave.PersonFormState

@Composable
fun PersonCard(
    index: Int,
    person: PersonFormState,
    onUpdate: (updater: (PersonFormState) -> PersonFormState) -> Unit,
    onRemove: (() -> Unit)?
) {
    val birthYearFocus = remember { FocusRequester() }
    val deathYearFocus = remember { FocusRequester() }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (person.fullName.isNotBlank()) "Person ${index + 1}: ${person.fullName}"
                    else "Person ${index + 1}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = {
                        onUpdate { it.copy(isExpanded = !it.isExpanded) }
                    }) {
                        Icon(
                            if (person.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (person.isExpanded) "Collapse" else "Expand"
                        )
                    }
                    if (onRemove != null) {
                        IconButton(onClick = onRemove) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = person.isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = person.fullName,
                        onValueChange = { v -> onUpdate { it.copy(fullName = v) } },
                        label = { Text("Full name *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { birthYearFocus.requestFocus() }),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = person.birthYear,
                            onValueChange = { v -> onUpdate { it.copy(birthYear = v) } },
                            label = { Text("Birth year") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            keyboardActions = KeyboardActions(onNext = { deathYearFocus.requestFocus() }),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(birthYearFocus)
                        )
                        OutlinedTextField(
                            value = person.deathYear,
                            onValueChange = { v -> onUpdate { it.copy(deathYear = v) } },
                            label = { Text("Death year") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(deathYearFocus)
                        )
                    }

                    TextButton(onClick = {
                        onUpdate { it.copy(showDetails = !it.showDetails) }
                    }) {
                        Text(if (person.showDetails) "Hide details" else "More details")
                    }

                    AnimatedVisibility(visible = person.showDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = person.birthDateText,
                                onValueChange = { v -> onUpdate { it.copy(birthDateText = v) } },
                                label = { Text("Birth date (from inscription)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = person.deathDateText,
                                onValueChange = { v -> onUpdate { it.copy(deathDateText = v) } },
                                label = { Text("Death date (from inscription)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = person.ageText,
                                onValueChange = { v -> onUpdate { it.copy(ageText = v) } },
                                label = { Text("Age at death") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = person.relationshipText,
                                onValueChange = { v -> onUpdate { it.copy(relationshipText = v) } },
                                label = { Text("Relationship (e.g. 'beloved wife of...')") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
