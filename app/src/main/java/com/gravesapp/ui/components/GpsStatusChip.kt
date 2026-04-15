package com.gravesapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gravesapp.ui.theme.GpsAmber
import com.gravesapp.ui.theme.GpsGreen
import com.gravesapp.ui.theme.GpsRed
import com.gravesapp.util.LocationResult

@Composable
fun GpsStatusChip(
    locationResult: LocationResult,
    onRefresh: () -> Unit
) {
    val (icon, text, color) = when (locationResult) {
        is LocationResult.Success -> Triple(
            Icons.Default.LocationOn,
            "GPS locked (±${locationResult.accuracyMeters.toInt()}m)",
            GpsGreen
        )
        is LocationResult.Stale -> Triple(
            Icons.Default.LocationSearching,
            "Using last fix (±${locationResult.accuracyMeters.toInt()}m). Tap to refresh",
            GpsAmber
        )
        is LocationResult.Unavailable -> Triple(
            Icons.Default.LocationOff,
            "No GPS. Tap to retry",
            GpsRed
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRefresh),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, color = color, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
