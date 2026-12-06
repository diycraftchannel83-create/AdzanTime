package com.example.data.remote

import com.example.domain.engine.QiblaCalculator
import com.example.domain.model.NearbyMosque
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OverpassResponse(
    val elements: List<OverpassElement> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OverpassElement(
    val id: Long,
    val type: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: OverpassCenter? = null,
    val tags: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class OverpassCenter(
    val lat: Double,
    val lon: Double
)

interface OverpassApiService {
    @FormUrlEncoded
    @POST
    suspend fun queryNearbyMosques(
        @Url url: String,
        @Field("data") query: String
    ): OverpassResponse
}

class MosqueRepository {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val api: OverpassApiService = Retrofit.Builder()
        .baseUrl("https://overpass-api.de/api/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OverpassApiService::class.java)

    private val endpoints = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    suspend fun findNearbyMosques(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int = 3000
    ): Result<List<NearbyMosque>> = withContext(Dispatchers.IO) {
        val query = """
            [out:json][timeout:12];
            (
              node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
              way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
            );
            out center 40;
        """.trimIndent()

        var lastError: Throwable? = null
        for (url in endpoints) {
            try {
                val response = api.queryNearbyMosques(url, query)
                val mosques = response.elements.mapNotNull { el ->
                    val mLat = el.lat ?: el.center?.lat ?: return@mapNotNull null
                    val mLon = el.lon ?: el.center?.lon ?: return@mapNotNull null
                    val tags = el.tags.orEmpty()
                    val name = tags["name"]
                        ?: tags["name:id"]
                        ?: tags["official_name"]
                        ?: "Masjid / Mushola"

                    val dist = QiblaCalculator.calculateDistanceMeters(latitude, longitude, mLat, mLon)
                    val bearing = QiblaCalculator.calculateBearing(latitude, longitude, mLat, mLon)
                    val cardinal = QiblaCalculator.bearingToCardinalIndo(bearing)

                    val addrParts = listOfNotNull(
                        tags["addr:street"],
                        tags["addr:suburb"] ?: tags["addr:village"],
                        tags["addr:city"]
                    ).filter { it.isNotBlank() }

                    val address = if (addrParts.isNotEmpty()) {
                        addrParts.joinToString(", ")
                    } else {
                        "Koordinat %.4f, %.4f".format(mLat, mLon)
                    }

                    val facilities = buildList {
                        if (tags["wheelchair"] == "yes") add("Akses Kursi Roda")
                        if (tags["air_conditioning"] == "yes") add("Ber-AC")
                        if (tags["toilets"] == "yes") add("Toilet & Wudhu")
                        if (tags["building"] == "mosque" || name.contains("Masjid", ignoreCase = true)) {
                            add("Sholat Jamaah")
                        } else if (name.contains("Mushola", ignoreCase = true) || name.contains("Musalla", ignoreCase = true)) {
                            add("Mushola")
                        }
                    }

                    NearbyMosque(
                        id = el.id,
                        name = name,
                        latitude = mLat,
                        longitude = mLon,
                        distanceMeters = dist,
                        bearingDegrees = bearing,
                        cardinalDirection = cardinal,
                        address = address,
                        facilities = facilities
                    )
                }.sortedBy { it.distanceMeters }

                return@withContext Result.success(mosques)
            } catch (t: Throwable) {
                lastError = t
            }
        }
        Result.failure(lastError ?: IllegalStateException("Gagal memuat data masjid terdekat."))
    }
}
