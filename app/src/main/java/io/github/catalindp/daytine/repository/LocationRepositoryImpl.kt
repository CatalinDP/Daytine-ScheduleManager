package io.github.catalindp.daytine.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import timber.log.Timber
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException

class LocationRepositoryImpl(private val context: Context): LocationRepository {
    private val client = LocationServices.getFusedLocationProviderClient(context)
    @SuppressLint("MissingPermission")
    // Low power returns null without Wi-Fi/cell positioning, so use balanced and fall back to the last fix
    // Without any fix the request can wait a long time, hence the timeout
    override suspend fun currentLocation(): Location? = try {
        withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
        } ?: client.lastLocation.await()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.w(e, "Location failed")
        null
    }

}

private const val LOCATION_TIMEOUT_MS = 15_000L
