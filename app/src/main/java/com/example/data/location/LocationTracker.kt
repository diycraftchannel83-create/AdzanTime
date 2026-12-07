package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import com.example.domain.engine.QiblaCalculator
import com.example.domain.model.GpsLocationState
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class LocationTracker(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasLocationPermission(): Boolean {
        return hasFineLocationPermission() || hasCoarseLocationPermission()
    }

    fun isDeviceLocationEnabled(): Boolean {
        val lm = locationManager ?: return false
        return runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(false)
    }

    private fun isValidLocation(loc: Location?): Boolean {
        if (loc == null) return false
        if (loc.latitude.isNaN() || loc.longitude.isNaN()) return false
        if (loc.latitude == 0.0 && loc.longitude == 0.0) return false
        if (loc.latitude !in -90.0..90.0 || loc.longitude !in -180.0..180.0) return false
        return true
    }

    private fun shouldAcceptNewLocation(currentBest: Location?, candidate: Location): Boolean {
        if (!isValidLocation(candidate)) return false
        if (currentBest == null) return true

        val timeDelta = candidate.time - currentBest.time
        val distanceMoved = QiblaCalculator.calculateDistanceMeters(
            currentBest.latitude,
            currentBest.longitude,
            candidate.latitude,
            candidate.longitude
        )
        val accuracyImproved = candidate.hasAccuracy() &&
            (!currentBest.hasAccuracy() || candidate.accuracy < currentBest.accuracy - 5f)
        val notTooDegraded = !candidate.hasAccuracy() ||
            !currentBest.hasAccuracy() ||
            candidate.accuracy <= (currentBest.accuracy * 2f).coerceAtLeast(80f)

        return accuracyImproved ||
            (distanceMoved >= 20.0 && notTooDegraded) ||
            (timeDelta > 15_000L && notTooDegraded)
    }

    @SuppressLint("MissingPermission")
    fun observeRealtimeLocation(
        fallbackLat: Double,
        fallbackLon: Double,
        fallbackName: String
    ): Flow<GpsLocationState> = callbackFlow {
        val permGranted = hasLocationPermission()
        val fineGranted = hasFineLocationPermission()
        val locationEnabled = isDeviceLocationEnabled()

        if (!permGranted) {
            trySend(
                GpsLocationState(
                    latitude = fallbackLat,
                    longitude = fallbackLon,
                    locationName = fallbackName,
                    isLiveGps = false,
                    isTracking = false,
                    permissionGranted = false,
                    finePermissionGranted = false,
                    isDeviceLocationEnabled = locationEnabled
                )
            )
            awaitClose {}
            return@callbackFlow
        }

        if (!locationEnabled) {
            trySend(
                GpsLocationState(
                    latitude = fallbackLat,
                    longitude = fallbackLon,
                    locationName = fallbackName,
                    isLiveGps = false,
                    isTracking = false,
                    permissionGranted = true,
                    finePermissionGranted = fineGranted,
                    isDeviceLocationEnabled = false
                )
            )
        }

        var bestLoc: Location? = null

        fun emitLocation(loc: Location) {
            if (!shouldAcceptNewLocation(bestLoc, loc)) return
            bestLoc = loc
            trySend(
                GpsLocationState(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    locationName = fallbackName,
                    accuracyMeters = if (loc.hasAccuracy()) loc.accuracy else null,
                    isLiveGps = true,
                    isTracking = true,
                    lastUpdatedEpochMs = System.currentTimeMillis(),
                    permissionGranted = true,
                    finePermissionGranted = hasFineLocationPermission(),
                    isDeviceLocationEnabled = isDeviceLocationEnabled()
                )
            )
        }

        // Only use Play Services lastLocation immediately if it is reasonably fresh (< 3 minutes)
        runCatching {
            fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                if (isValidLocation(lastLoc)) {
                    val ageMs = System.currentTimeMillis() - lastLoc.time
                    if (ageMs in 0..180_000L) {
                        emitLocation(lastLoc)
                    }
                }
            }
        }

        val fusedPriority = if (fineGranted) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val request = LocationRequest.Builder(fusedPriority, 8_000L)
            .setMinUpdateIntervalMillis(3_000L)
            .setMinUpdateDistanceMeters(10f)
            .setWaitForAccurateLocation(false)
            .build()

        val fusedCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { emitLocation(it) }
            }
        }

        if (locationEnabled) {
            runCatching {
                fusedClient.requestLocationUpdates(request, fusedCallback, Looper.getMainLooper())
            }
        }

        // Also listen to system LocationManager (helps indoors / on AOSP / emulators when Fused stalls)
        val lm = locationManager
        val nativeListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                emitLocation(location)
            }

            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }

        if (lm != null && locationEnabled) {
            runCatching {
                if (fineGranted && lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        8_000L,
                        10f,
                        nativeListener,
                        Looper.getMainLooper()
                    )
                }
                if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        10_000L,
                        25f,
                        nativeListener,
                        Looper.getMainLooper()
                    )
                }
            }
        }

        awaitClose {
            runCatching { fusedClient.removeLocationUpdates(fusedCallback) }
            if (lm != null) {
                runCatching { lm.removeUpdates(nativeListener) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): Location? {
        if (!hasLocationPermission() || !isDeviceLocationEnabled()) return null

        // 1. Fresh High Accuracy via FusedLocationProviderClient (maxAge = 0 forces real fix)
        val highAcc = fetchFusedCurrent(
            priority = if (hasFineLocationPermission()) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            maxAgeMs = 5_000L,
            timeoutMs = 7_500L
        )
        if (isValidLocation(highAcc)) return highAcc

        // 2. Fallback to Balanced Power (Wi-Fi / Cell tower triangulation) via FusedLocation
        val balanced = fetchFusedCurrent(
            priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            maxAgeMs = 15_000L,
            timeoutMs = 5_000L
        )
        if (isValidLocation(balanced)) return balanced

        // 3. Fallback to Android native LocationManagerCompat (GPS / Network)
        val lm = locationManager
        if (lm != null) {
            if (hasFineLocationPermission() && runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                val gpsLoc = fetchNativeCurrent(lm, LocationManager.GPS_PROVIDER, 4_500L)
                if (isValidLocation(gpsLoc)) return gpsLoc
            }
            if (runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                val netLoc = fetchNativeCurrent(lm, LocationManager.NETWORK_PROVIDER, 4_500L)
                if (isValidLocation(netLoc)) return netLoc
            }

            // 4. Last-resort freshest cached valid location across all providers
            val providers = listOfNotNull(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null,
                LocationManager.PASSIVE_PROVIDER
            )
            val bestCached = providers.mapNotNull { provider ->
                runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            }.filter { isValidLocation(it) }
                .maxByOrNull { it.time }

            if (bestCached != null) return bestCached
        }

        // 5. Last-resort Fused cached location
        val lastFused = withTimeoutOrNull(2_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                try {
                    fusedClient.lastLocation
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        return if (isValidLocation(lastFused)) lastFused else null
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchFusedCurrent(
        priority: Int,
        maxAgeMs: Long,
        timeoutMs: Long
    ): Location? {
        val cts = CancellationTokenSource()
        return try {
            withTimeoutOrNull(timeoutMs) {
                suspendCancellableCoroutine { cont ->
                    try {
                        val req = CurrentLocationRequest.Builder()
                            .setPriority(priority)
                            .setDurationMillis(timeoutMs)
                            .setMaxUpdateAgeMillis(maxAgeMs)
                            .build()
                        fusedClient.getCurrentLocation(req, cts.token)
                            .addOnSuccessListener { location ->
                                if (cont.isActive) cont.resume(location)
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(null)
                            }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                    cont.invokeOnCancellation { cts.cancel() }
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            cts.cancel()
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchNativeCurrent(
        lm: LocationManager,
        provider: String,
        timeoutMs: Long
    ): Location? {
        val signal = CancellationSignal()
        return try {
            withTimeoutOrNull(timeoutMs) {
                suspendCancellableCoroutine { cont ->
                    try {
                        LocationManagerCompat.getCurrentLocation(
                            lm,
                            provider,
                            signal,
                            ContextCompat.getMainExecutor(context)
                        ) { location ->
                            if (cont.isActive) cont.resume(location)
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                    cont.invokeOnCancellation { signal.cancel() }
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            signal.cancel()
        }
    }

    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
        languageTag: String = "in"
    ): String = withContext(Dispatchers.IO) {
        val localeTag = when (languageTag.lowercase(Locale.US)) {
            "in", "id" -> "id"
            else -> languageTag
        }
        if (Geocoder.isPresent()) {
            val locale = Locale.Builder().setLanguage(localeTag).build()
            val geocoder = Geocoder(context, locale)
            val androidLabel = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    withTimeoutOrNull(4_500L) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                                val label = formatAddressLabel(addresses.firstOrNull())
                                if (cont.isActive) cont.resume(label)
                            }
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                    formatAddressLabel(addresses?.firstOrNull())
                }
            } catch (_: Exception) {
                null
            }
            if (!androidLabel.isNullOrBlank()) return@withContext androidLabel
        }

        // Nominatim HTTP fallback when device Geocoder is unavailable or fails
        val nominatimLabel = fetchNominatimPlaceName(latitude, longitude, localeTag)
        if (!nominatimLabel.isNullOrBlank()) return@withContext nominatimLabel

        return@withContext "%.4f, %.4f".format(Locale.US, latitude, longitude)
    }

    private fun fetchNominatimPlaceName(lat: Double, lon: Double, lang: String): String? {
        return try {
            val url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=$lat&lon=$lon&zoom=14&addressdetails=1"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AdzanTimeAndroid/1.0")
                .header("Accept-Language", lang)
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string() ?: return null
                val json = JSONObject(body)
                val addr = json.optJSONObject("address")
                if (addr != null) {
                    val primary = listOf(
                        addr.optString("suburb"),
                        addr.optString("village"),
                        addr.optString("town"),
                        addr.optString("city_district")
                    ).firstOrNull { it.isNotBlank() }

                    val city = listOf(
                        addr.optString("city"),
                        addr.optString("county"),
                        addr.optString("state_district"),
                        addr.optString("state")
                    ).firstOrNull { it.isNotBlank() }

                    val country = addr.optString("country").takeIf { it.isNotBlank() }
                    val parts = listOfNotNull(primary, city, country).distinct()
                    if (parts.isNotEmpty()) return parts.take(2).joinToString(", ")
                }
                val display = json.optString("display_name")
                if (display.isNotBlank()) {
                    display.split(",").take(2).joinToString(",") { it.trim() }
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun formatAddressLabel(addr: Address?): String? {
        if (addr == null) return null
        val sub = listOfNotNull(addr.subLocality, addr.thoroughfare)
            .firstOrNull { it.isNotBlank() }
        val city = listOfNotNull(addr.locality, addr.subAdminArea, addr.adminArea)
            .firstOrNull { it.isNotBlank() }
        val country = addr.countryName?.takeIf { it.isNotBlank() }
        val parts = listOfNotNull(sub, city, country).distinct().filter { it.isNotBlank() }
        return if (parts.isNotEmpty()) parts.take(2).joinToString(", ") else null
    }
}
