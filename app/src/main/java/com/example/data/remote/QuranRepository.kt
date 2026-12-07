package com.example.data.remote

import android.content.Context
import com.example.data.content.QuranCatalog
import com.example.data.content.RuqyahCatalog
import com.example.data.content.RuqyahEntry
import com.example.domain.model.QuranAyah
import com.example.domain.model.QuranOfflineStats
import com.example.domain.model.QuranReciter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class OfflineNotAvailableException(message: String) : IllegalStateException(message)

@JsonClass(generateAdapter = true)
data class AlQuranSurahEditionsResponse(
    val code: Int = 200,
    val status: String = "",
    val data: List<AlQuranEditionBlock> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranJuzResponse(
    val code: Int = 200,
    val status: String = "",
    val data: AlQuranEditionBlock? = null
)

@JsonClass(generateAdapter = true)
data class AlQuranFullResponse(
    val code: Int = 200,
    val status: String = "",
    val data: AlQuranFullData? = null
)

@JsonClass(generateAdapter = true)
data class AlQuranFullData(
    val surahs: List<AlQuranEditionBlock> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionBlock(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    val ayahs: List<AlQuranAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int = 0,
    val text: String = "",
    val surah: AlQuranSurahRefDto? = null,
    val numberInSurah: Int = 0,
    val juz: Int = 0,
    val page: Int = 0
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahRefDto(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = ""
)

@JsonClass(generateAdapter = true)
data class CachedQuranAyah(
    val globalNumber: Int,
    val numberInSurah: Int,
    val surahNumber: Int,
    val surahArabicName: String,
    val surahLatinName: String,
    val juz: Int,
    val page: Int,
    val arabicText: String,
    val translationText: String,
    val transliterationText: String
)

interface AlQuranApiService {
    @GET("surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String
    ): AlQuranSurahEditionsResponse

    @GET("juz/{juzNumber}/{edition}")
    suspend fun getJuzEdition(
        @Path("juzNumber") juzNumber: Int,
        @Path("edition") edition: String
    ): AlQuranJuzResponse

    @GET("quran/{edition}")
    suspend fun getFullQuranEdition(
        @Path("edition") edition: String
    ): AlQuranFullResponse
}

class QuranRepository(private val context: Context) {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.NONE
        })
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val cachedListType = Types.newParameterizedType(List::class.java, CachedQuranAyah::class.java)
    private val cachedListAdapter = moshi.adapter<List<CachedQuranAyah>>(cachedListType)

    private val api: AlQuranApiService = Retrofit.Builder()
        .baseUrl("https://api.alquran.cloud/v1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AlQuranApiService::class.java)

    private val cacheDir: File by lazy {
        File(context.filesDir, "quran_cache").apply {
            if (!exists()) mkdirs()
        }
    }

    private val audioRootDir: File by lazy {
        File(context.filesDir, "quran_audio").apply {
            if (!exists()) mkdirs()
        }
    }

    private fun audioDirFor(reciter: QuranReciter): File {
        return File(audioRootDir, reciter.editionId).apply {
            if (!exists()) mkdirs()
        }
    }

    fun translationEditionForLanguage(langTag: String): String {
        return when (langTag.lowercase()) {
            "in", "id" -> "id.indonesian"
            "ms" -> "ms.basmeih"
            "zh" -> "zh.jian"
            "ja" -> "ja.japanese"
            "ru" -> "ru.kuliev"
            "ko" -> "ko.korean"
            "vi" -> "vi.vietnamese"
            "th" -> "th.thai"
            else -> "en.sahih"
        }
    }

    fun editionDisplayLabel(langTag: String): String {
        return when (langTag.lowercase()) {
            "in", "id" -> "Kemenag RI (id.indonesian)"
            "ms" -> "Basmeih (ms.basmeih)"
            "zh" -> "Ma Jian (zh.jian)"
            "ja" -> "Japanese (ja.japanese)"
            "ru" -> "Kuliev (ru.kuliev)"
            "ko" -> "Korean (ko.korean)"
            "vi" -> "Vietnamese (vi.vietnamese)"
            "th" -> "Thai (th.thai)"
            else -> "Saheeh International (en.sahih)"
        }
    }

    fun getCachedAudioFile(reciter: QuranReciter, globalAyahNumber: Int): File? {
        val file = File(audioDirFor(reciter), "$globalAyahNumber.mp3")
        return if (file.exists() && file.length() > 100L) file else null
    }

    suspend fun getOfflineStats(langTag: String, reciter: QuranReciter): QuranOfflineStats =
        withContext(Dispatchers.IO) {
            val edition = translationEditionForLanguage(langTag)
            val cacheNames = cacheDir.list().orEmpty().toHashSet()
            val textSurahs = buildSet {
                for (s in 1..114) {
                    if ("surah_${s}_${edition}.json" in cacheNames ||
                        QuranCatalog.getOfflineFallbackSurah(s, langTag) != null
                    ) {
                        add(s)
                    }
                }
            }
            var juzCount = 0
            for (j in 1..30) {
                if ("juz_${j}_${edition}.json" in cacheNames) {
                    juzCount++
                }
            }

            val reciterAudioNames = audioDirFor(reciter).listFiles()
                ?.asSequence()
                ?.filter { it.isFile && it.length() > 100L && it.name.endsWith(".mp3") }
                ?.mapNotNull { it.name.removeSuffix(".mp3").toIntOrNull() }
                ?.toHashSet()
                .orEmpty()

            val audioSurahs = buildSet {
                for (surah in QuranCatalog.allSurahs) {
                    val range = QuranCatalog.getGlobalAyahRangeForSurah(surah.number)
                    if (range.all { it in reciterAudioNames }) {
                        add(surah.number)
                    }
                }
            }

            QuranOfflineStats(
                cachedTextSurahsCount = textSurahs.size,
                cachedTextJuzCount = juzCount,
                cachedAudioSurahsCount = audioSurahs.size,
                cachedAudioSurahNumbers = audioSurahs,
                cachedTextSurahNumbers = textSurahs
            )
        }

    suspend fun getSurahAyahs(
        surahNumber: Int,
        langTag: String,
        offlineOnly: Boolean = false
    ): Result<List<QuranAyah>> =
        withContext(Dispatchers.IO) {
            val edition = translationEditionForLanguage(langTag)
            val cacheFile = File(cacheDir, "surah_${surahNumber}_${edition}.json")

            readCache(cacheFile)?.let { cached ->
                return@withContext Result.success(cached)
            }

            if (offlineOnly) {
                QuranCatalog.getOfflineFallbackSurah(surahNumber, langTag)?.let {
                    return@withContext Result.success(it)
                }
                return@withContext Result.failure(
                    OfflineNotAvailableException("Surah $surahNumber offline cache not available")
                )
            }

            try {
                val blocks = try {
                    api.getSurahEditions(surahNumber, "quran-uthmani,$edition,en.transliteration").data
                } catch (_: Throwable) {
                    // Fallback to 2-edition query if transliteration fails on this request
                    api.getSurahEditions(surahNumber, "quran-uthmani,$edition").data
                }

                if (blocks.size >= 2) {
                    val arabicBlock = blocks[0]
                    val transBlock = blocks[1]
                    val translitBlock = blocks.getOrNull(2)
                    val surahMeta = QuranCatalog.getSurah(surahNumber)

                    val ayahs = arabicBlock.ayahs.mapIndexed { idx, ar ->
                        val tr = transBlock.ayahs.getOrNull(idx)
                        val tl = translitBlock?.ayahs?.getOrNull(idx)
                        QuranAyah(
                            globalNumber = ar.number,
                            numberInSurah = ar.numberInSurah,
                            surahNumber = surahNumber,
                            surahArabicName = surahMeta.arabicName,
                            surahLatinName = surahMeta.latinName,
                            juz = ar.juz,
                            page = ar.page,
                            arabicText = ar.text,
                            translationText = tr?.text ?: "",
                            transliterationText = tl?.text ?: ""
                        )
                    }
                    if (ayahs.isNotEmpty()) {
                        writeCache(cacheFile, ayahs)
                        return@withContext Result.success(ayahs)
                    }
                }

                QuranCatalog.getOfflineFallbackSurah(surahNumber, langTag)?.let {
                    return@withContext Result.success(it)
                }
                Result.failure(IllegalStateException("Empty Quran response for Surah $surahNumber"))
            } catch (t: Throwable) {
                QuranCatalog.getOfflineFallbackSurah(surahNumber, langTag)?.let {
                    return@withContext Result.success(it)
                }
                Result.failure(t)
            }
        }

    suspend fun getJuzAyahs(
        juzNumber: Int,
        langTag: String,
        offlineOnly: Boolean = false
    ): Result<List<QuranAyah>> =
        withContext(Dispatchers.IO) {
            val edition = translationEditionForLanguage(langTag)
            val cacheFile = File(cacheDir, "juz_${juzNumber}_${edition}.json")

            readCache(cacheFile)?.let { cached ->
                return@withContext Result.success(cached)
            }

            if (offlineOnly) {
                return@withContext Result.failure(
                    OfflineNotAvailableException("Juz $juzNumber offline cache not available")
                )
            }

            try {
                val ayahs = coroutineScope {
                    val arabicDef = async { api.getJuzEdition(juzNumber, "quran-uthmani") }
                    val transDef = async { api.getJuzEdition(juzNumber, edition) }
                    val translitDef = async {
                        runCatching { api.getJuzEdition(juzNumber, "en.transliteration") }.getOrNull()
                    }

                    val arabicAyahs = arabicDef.await().data?.ayahs.orEmpty()
                    val transByGlobal = transDef.await().data?.ayahs.orEmpty().associateBy { it.number }
                    val translitByGlobal = translitDef.await()?.data?.ayahs.orEmpty().associateBy { it.number }

                    arabicAyahs.map { ar ->
                        val sNum = ar.surah?.number ?: 1
                        val meta = QuranCatalog.getSurah(sNum)
                        QuranAyah(
                            globalNumber = ar.number,
                            numberInSurah = ar.numberInSurah,
                            surahNumber = sNum,
                            surahArabicName = meta.arabicName,
                            surahLatinName = meta.latinName,
                            juz = if (ar.juz > 0) ar.juz else juzNumber,
                            page = ar.page,
                            arabicText = ar.text,
                            translationText = transByGlobal[ar.number]?.text ?: "",
                            transliterationText = translitByGlobal[ar.number]?.text ?: ""
                        )
                    }
                }

                if (ayahs.isNotEmpty()) {
                    writeCache(cacheFile, ayahs)
                    Result.success(ayahs)
                } else {
                    Result.failure(IllegalStateException("Empty Quran response for Juz $juzNumber"))
                }
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }

    /**
     * Downloads the entire 30-Juz (114 Surahs) Arabic Uthmani text, translation for [langTag],
     * and Latin transliteration in 3 parallel bulk API requests, persisting all 114 Surah caches
     * and all 30 Juz caches to local storage for 100% offline reading.
     */
    suspend fun downloadFullQuranOffline(
        langTag: String,
        onProgress: (completed: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val edition = translationEditionForLanguage(langTag)
            onProgress(0, 114)

            val (arabicSurahs, transSurahs, translitSurahs) = coroutineScope {
                val arDef = async { api.getFullQuranEdition("quran-uthmani") }
                val trDef = async { api.getFullQuranEdition(edition) }
                val tlDef = async {
                    runCatching { api.getFullQuranEdition("en.transliteration") }.getOrNull()
                }
                Triple(
                    arDef.await().data?.surahs.orEmpty(),
                    trDef.await().data?.surahs.orEmpty(),
                    tlDef.await()?.data?.surahs.orEmpty()
                )
            }

            if (arabicSurahs.size < 114 || transSurahs.size < 114) {
                return@withContext Result.failure(
                    IllegalStateException("Incomplete full Quran download (${arabicSurahs.size} surahs)")
                )
            }

            val transBySurah = transSurahs.associateBy { it.number }
            val translitBySurah = translitSurahs.associateBy { it.number }
            val juzBuckets = (1..30).associateWith { mutableListOf<QuranAyah>() }

            var savedSurahs = 0
            for (arSurah in arabicSurahs) {
                currentCoroutineContext().ensureActive()
                val sNum = arSurah.number
                val meta = QuranCatalog.getSurah(sNum)
                val trAyahs = transBySurah[sNum]?.ayahs.orEmpty().associateBy { it.numberInSurah }
                val tlAyahs = translitBySurah[sNum]?.ayahs.orEmpty().associateBy { it.numberInSurah }

                val ayahs = arSurah.ayahs.map { ar ->
                    val ayah = QuranAyah(
                        globalNumber = ar.number,
                        numberInSurah = ar.numberInSurah,
                        surahNumber = sNum,
                        surahArabicName = meta.arabicName,
                        surahLatinName = meta.latinName,
                        juz = ar.juz,
                        page = ar.page,
                        arabicText = ar.text,
                        translationText = trAyahs[ar.numberInSurah]?.text ?: "",
                        transliterationText = tlAyahs[ar.numberInSurah]?.text ?: ""
                    )
                    juzBuckets[ar.juz]?.add(ayah)
                    ayah
                }

                if (ayahs.isNotEmpty()) {
                    writeCache(File(cacheDir, "surah_${sNum}_${edition}.json"), ayahs)
                    savedSurahs++
                    onProgress(savedSurahs, 114)
                }
            }

            for ((juzNum, ayahs) in juzBuckets) {
                currentCoroutineContext().ensureActive()
                if (ayahs.isNotEmpty()) {
                    val sorted = ayahs.sortedBy { it.globalNumber }
                    writeCache(File(cacheDir, "juz_${juzNum}_${edition}.json"), sorted)
                }
            }

            Result.success(savedSurahs)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun downloadSingleAyahAudio(
        reciter: QuranReciter,
        globalAyahNumber: Int
    ): File? = withContext(Dispatchers.IO) {
        getCachedAudioFile(reciter, globalAyahNumber)?.let { return@withContext it }

        val targetDir = audioDirFor(reciter)
        val outFile = File(targetDir, "$globalAyahNumber.mp3")
        val tempFile = File(targetDir, "$globalAyahNumber.mp3.tmp")

        for (url in ayahAudioCandidateUrls(reciter, globalAyahNumber)) {
            currentCoroutineContext().ensureActive()
            val ok = runCatching {
                val request = Request.Builder().url(url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use false
                    val body = response.body ?: return@use false
                    val bytes = body.bytes()
                    if (bytes.size <= 100) return@use false
                    tempFile.writeBytes(bytes)
                    if (outFile.exists()) outFile.delete()
                    tempFile.renameTo(outFile)
                }
            }.getOrDefault(false)

            if (ok && outFile.exists() && outFile.length() > 100L) {
                return@withContext outFile
            }
            if (tempFile.exists()) tempFile.delete()
        }
        null
    }

    suspend fun downloadSurahAudio(
        surahNumber: Int,
        reciter: QuranReciter,
        onProgress: (completed: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val range = QuranCatalog.getGlobalAyahRangeForSurah(surahNumber)
            val total = range.count()
            val done = AtomicInteger(0)
            onProgress(0, total)

            val semaphore = Semaphore(4)
            coroutineScope {
                range.map { globalAyah ->
                    async {
                        semaphore.withPermit {
                            currentCoroutineContext().ensureActive()
                            val file = downloadSingleAyahAudio(reciter, globalAyah)
                            if (file == null) {
                                throw IllegalStateException("Audio unavailable for ayah $globalAyah")
                            }
                            onProgress(done.incrementAndGet(), total)
                        }
                    }
                }.awaitAll()
            }
            Result.success(total)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun downloadFullQuranAudio(
        reciter: QuranReciter,
        onProgress: (completed: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val total = 6236
            val done = AtomicInteger(0)
            onProgress(0, total)

            val semaphore = Semaphore(4)
            // Process in chunks of 100 ayahs so coroutine overhead stays tiny and cancellation is immediate
            for (chunkStart in 1..total step 100) {
                currentCoroutineContext().ensureActive()
                val chunkEnd = (chunkStart + 99).coerceAtMost(total)
                coroutineScope {
                    (chunkStart..chunkEnd).map { globalAyah ->
                        async {
                            semaphore.withPermit {
                                currentCoroutineContext().ensureActive()
                                val file = downloadSingleAyahAudio(reciter, globalAyah)
                                if (file == null) {
                                    throw IllegalStateException("Audio unavailable for ayah $globalAyah")
                                }
                                onProgress(done.incrementAndGet(), total)
                            }
                        }
                    }.awaitAll()
                }
            }
            Result.success(total)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun getRuqyahVersesMap(
        entries: List<RuqyahEntry>,
        langTag: String,
        offlineOnly: Boolean = false
    ): Map<String, List<QuranAyah>> = withContext(Dispatchers.IO) {
        val distinctSurahs = entries.map { it.surahNumber }.distinct()
        val semaphore = Semaphore(4)
        val surahAyahsMap = coroutineScope {
            distinctSurahs.map { sNum ->
                async {
                    semaphore.withPermit {
                        sNum to getSurahAyahs(sNum, langTag, offlineOnly).getOrNull().orEmpty()
                    }
                }
            }.awaitAll().toMap()
        }

        entries.associate { entry ->
            val targetSet = entry.ayahNumbersInSurah.toHashSet()
            val fullSurah = surahAyahsMap[entry.surahNumber].orEmpty()
            val filtered = fullSurah.filter { it.numberInSurah in targetSet }
            entry.id to filtered
        }
    }

    suspend fun downloadAllRuqyahOffline(
        langTag: String,
        reciter: QuranReciter,
        onProgress: (completed: Int, total: Int) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val surahs = RuqyahCatalog.distinctSurahNumbers
            val globalAyahs = RuqyahCatalog.allGlobalAyahNumbers.distinct()
            val total = surahs.size + globalAyahs.size
            val done = AtomicInteger(0)
            onProgress(0, total)

            val semaphore = Semaphore(4)
            coroutineScope {
                surahs.map { sNum ->
                    async {
                        semaphore.withPermit {
                            currentCoroutineContext().ensureActive()
                            getSurahAyahs(sNum, langTag, offlineOnly = false)
                            onProgress(done.incrementAndGet(), total)
                        }
                    }
                }.awaitAll()

                globalAyahs.map { globalAyah ->
                    async {
                        semaphore.withPermit {
                            currentCoroutineContext().ensureActive()
                            val file = downloadSingleAyahAudio(reciter, globalAyah)
                            if (file == null) {
                                throw IllegalStateException("Audio unavailable for ayah $globalAyah")
                            }
                            onProgress(done.incrementAndGet(), total)
                        }
                    }
                }.awaitAll()
            }
            Result.success(globalAyahs.size)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun countCachedRuqyahAudio(reciter: QuranReciter): Pair<Int, Int> {
        val uniqueAyahs = RuqyahCatalog.allGlobalAyahNumbers.distinct()
        val cached = uniqueAyahs.count { getCachedAudioFile(reciter, it) != null }
        return cached to uniqueAyahs.size
    }

    private fun readCache(file: File): List<QuranAyah>? {
        if (!file.exists()) return null
        return runCatching {
            val raw = file.readText()
            cachedListAdapter.fromJson(raw)?.map {
                QuranAyah(
                    globalNumber = it.globalNumber,
                    numberInSurah = it.numberInSurah,
                    surahNumber = it.surahNumber,
                    surahArabicName = it.surahArabicName,
                    surahLatinName = it.surahLatinName,
                    juz = it.juz,
                    page = it.page,
                    arabicText = it.arabicText,
                    translationText = it.translationText,
                    transliterationText = it.transliterationText
                )
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun writeCache(file: File, ayahs: List<QuranAyah>) {
        runCatching {
            val dto = ayahs.map {
                CachedQuranAyah(
                    globalNumber = it.globalNumber,
                    numberInSurah = it.numberInSurah,
                    surahNumber = it.surahNumber,
                    surahArabicName = it.surahArabicName,
                    surahLatinName = it.surahLatinName,
                    juz = it.juz,
                    page = it.page,
                    arabicText = it.arabicText,
                    translationText = it.translationText,
                    transliterationText = it.transliterationText
                )
            }
            file.writeText(cachedListAdapter.toJson(dto))
        }
    }

    companion object {
        fun ayahAudioUrl(
            globalAyahNumber: Int,
            reciter: QuranReciter = QuranReciter.HANI_AR_RIFAI,
            bitrate: Int = 128
        ): String =
            "https://cdn.islamic.network/quran/audio/$bitrate/${reciter.editionId}/$globalAyahNumber.mp3"

        fun ayahAudioCandidateUrls(
            reciter: QuranReciter,
            globalAyahNumber: Int
        ): List<String> = listOf(
            ayahAudioUrl(globalAyahNumber, reciter, 128),
            ayahAudioUrl(globalAyahNumber, reciter, 64),
            ayahAudioUrl(globalAyahNumber, reciter, 192)
        )
    }
}
