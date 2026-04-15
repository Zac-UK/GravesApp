package com.gravesapp.util

import android.annotation.SuppressLint
import android.os.SystemClock
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

sealed class LocationResult {
    data class Success(val lat: Double, val lon: Double, val accuracyMeters: Float) : LocationResult()
    data class Stale(val lat: Double, val lon: Double, val accuracyMeters: Float, val ageSeconds: Long) : LocationResult()
    data object Unavailable : LocationResult()
}

@Singleton
class LocationHelper @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient
) {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult {
        return try {
            val cancellationTokenSource = CancellationTokenSource()
            val location = suspendCancellableCoroutine { cont ->
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token
                ).addOnSuccessListener { loc ->
                    cont.resume(loc)
                }.addOnFailureListener {
                    cont.resume(null)
                }
                cont.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }
            }

            if (location != null) {
                val ageMs = SystemClock.elapsedRealtime() - location.elapsedRealtimeNanos / 1_000_000
                val ageSeconds = ageMs / 1000
                if (ageSeconds < 30) {
                    LocationResult.Success(location.latitude, location.longitude, location.accuracy)
                } else {
                    LocationResult.Stale(location.latitude, location.longitude, location.accuracy, ageSeconds)
                }
            } else {
                getLastKnownLocation()
            }
        } catch (e: Exception) {
            LocationResult.Unavailable
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getLastKnownLocation(): LocationResult {
        return try {
            val location = suspendCancellableCoroutine { cont ->
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { loc -> cont.resume(loc) }
                    .addOnFailureListener { cont.resume(null) }
            }
            if (location != null) {
                val ageMs = SystemClock.elapsedRealtime() - location.elapsedRealtimeNanos / 1_000_000
                LocationResult.Stale(location.latitude, location.longitude, location.accuracy, ageMs / 1000)
            } else {
                LocationResult.Unavailable
            }
        } catch (e: Exception) {
            LocationResult.Unavailable
        }
    }
}
