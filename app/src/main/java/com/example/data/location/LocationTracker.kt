package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.domain.model.GpsLocationState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class LocationTracker(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun observeRealtimeLocation(
        fallbackLat: Double,
        fallbackLon: Double,
        fallbackName: String
    ): Flow<GpsLocationState> = callbackFlow {
        if (!hasLocationPermission()) {
            trySend(
                GpsLocationState(
                    latitude = fallbackLat,
                    longitude = fallbackLon,
                    locationName = fallbackName,
                    isLiveGps = false,
                    isTracking = false,
                    permissionGranted = false,
                    statusMessage = "Izin lokasi belum aktif. Izinkan GPS untuk pelacakan real-time."
                )
            )
            awaitClose {}
            return@callbackFlow
        }

        // Emit immediate last known location if available
        fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
            if (lastLoc != null) {
                trySend(
                    GpsLocationState(
                        latitude = lastLoc.latitude,
                        longitude = lastLoc.longitude,
                        locationName = fallbackName,
                        accuracyMeters = lastLoc.accuracy,
                        isLiveGps = true,
                        isTracking = true,
                        lastUpdatedEpochMs = System.currentTimeMillis(),
                        permissionGranted = true,
                        statusMessage = "GPS aktif · Memperbarui koordinat real-time..."
                    )
                )
            }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 15_000L)
            .setMinUpdateIntervalMillis(5_000L)
            .setMinUpdateDistanceMeters(25f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                trySend(
                    GpsLocationState(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        locationName = fallbackName,
                        accuracyMeters = loc.accuracy,
                        isLiveGps = true,
                        isTracking = true,
                        lastUpdatedEpochMs = System.currentTimeMillis(),
                        permissionGranted = true,
                        statusMessage = "GPS real-time aktif (±${loc.accuracy.toInt()} m)"
                    )
                )
            }
        }

        fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnFailureListener { e ->
                trySend(
                    GpsLocationState(
                        latitude = fallbackLat,
                        longitude = fallbackLon,
                        locationName = fallbackName,
                        isLiveGps = false,
                        isTracking = false,
                        permissionGranted = true,
                        statusMessage = "Menunggu sinyal GPS (${e.localizedMessage ?: "cek GPS perangkat"})"
                    )
                )
            }

        awaitClose {
            fusedClient.removeLocationUpdates(callback)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): Location? {
        if (!hasLocationPermission()) return null
        return suspendCancellableCoroutine { cont ->
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (cont.isActive) cont.resume(location)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): String = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) {
            return@withContext "%.4f, %.4f".format(Locale.US, latitude, longitude)
        }
        val geocoder = Geocoder(context, Locale.Builder().setLanguage("id").setRegion("ID").build())
        return@withContext try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        val addr = addresses.firstOrNull()
                        val label = formatAddressLabel(addr, latitude, longitude)
                        if (cont.isActive) cont.resume(label)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                formatAddressLabel(addresses?.firstOrNull(), latitude, longitude)
            }
        } catch (_: Exception) {
            "%.4f, %.4f".format(Locale.US, latitude, longitude)
        }
    }

    private fun formatAddressLabel(addr: android.location.Address?, lat: Double, lon: Double): String {
        if (addr == null) return "%.4f, %.4f".format(Locale.US, lat, lon)
        val district = addr.subLocality ?: addr.locality ?: addr.subAdminArea
        val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
        val country = addr.countryName
        val parts = listOfNotNull(district, city, country).distinct().filter { it.isNotBlank() }
        return if (parts.isNotEmpty()) parts.take(2).joinToString(", ") else "%.4f, %.4f".format(Locale.US, lat, lon)
    }
}
