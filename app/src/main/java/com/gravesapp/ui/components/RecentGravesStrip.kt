package com.gravesapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gravesapp.ui.grave.RecentGraveEntry

@Composable
fun RecentGravesStrip(
    recentGraves: List<RecentGraveEntry>,
    modifier: Modifier = Modifier
) {
    if (recentGraves.isEmpty()) return

    Column(modifier = modifier) {
        Text(
            text = "Recently saved",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(recentGraves) { entry ->
                SuggestionChip(
                    onClick = {},
                    label = {
                        Text(
                            text = buildString {
                                if (entry.label.isNotBlank()) append("${entry.label}: ")
                                append(entry.personName)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp)
                        )
                    }
                )
            }
        }
    }
}
