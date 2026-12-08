package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.RatibHaddadCatalog
import com.example.data.content.RatibHaddadItem
import com.example.ui.theme.LpmqIsepMisbahFamily
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Composable
fun DzikirRatibScreen(
    onOpenRatib: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(stringResource(R.string.dzikir_ratib_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.dzikir_ratib_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    onClick = onOpenRatib,
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Spa, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.ratib_haddad_title), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Text(stringResource(R.string.ratib_haddad_subtitle), style = MaterialTheme.typography.bodySmall)
                            Text(stringResource(R.string.ratib_haddad_count, RatibHaddadCatalog.items.size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Icon(Icons.Filled.MenuBook, contentDescription = null)
                    }
                }
            }
            item {
                Text(stringResource(R.string.dzikir_ratib_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun RatibHaddadScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val languageTag = remember(context) {
        context.resources.configuration.locales[0]?.language?.lowercase() ?: "en"
    }
    val translatedMeanings = remember { mutableStateListOf<String>() }
    var translationFailed by remember { mutableStateOf(false) }

    LaunchedEffect(languageTag) {
        translatedMeanings.clear()
        translationFailed = false
        val targetLanguage = when (languageTag) {
            "in", "id" -> "id"
            "ms" -> "ms"
            "zh" -> "zh"
            "ja" -> "ja"
            "ru" -> "ru"
            "ko" -> "ko"
            "vi" -> "vi"
            "th" -> "th"
            else -> "en"
        }
        if (targetLanguage != "id") {
            val translator = Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage("id")
                    .setTargetLanguage(targetLanguage)
                    .build()
            )
            try {
                translator.downloadModelIfNeeded().awaitResult()
                RatibHaddadCatalog.items.forEach { item ->
                    translatedMeanings.add(translator.translate(item.translation).awaitResult())
                }
            } catch (_: Exception) {
                translationFailed = true
            } finally {
                translator.close()
            }
        }
    }
    Column(modifier = modifier.fillMaxSize()) {
        Surface(tonalElevation = 2.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.ratib_haddad_title), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.ratib_haddad_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Text(
                        stringResource(R.string.ratib_haddad_intro),
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            itemsIndexed(RatibHaddadCatalog.items) { index, item ->
                RatibItemCard(
                    index + 1,
                    item,
                    if (languageTag == "in" || languageTag == "id") item.translation
                    else translatedMeanings.getOrNull(index) ?: stringResource(
                        if (translationFailed) R.string.ratib_translation_unavailable
                        else R.string.ratib_translation_loading
                    )
                )
            }
            item {
                Text(
                    stringResource(R.string.ratib_haddad_source_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun RatibItemCard(number: Int, item: RatibHaddadItem, localizedTranslation: String) {
    var completedCount by remember(item.title) { mutableIntStateOf(0) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$number.", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(item.title, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    item.arabic,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = LpmqIsepMisbahFamily, fontSize = 27.sp, lineHeight = 48.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider()
            if (item.transliteration.isNotBlank()) {
                Text(stringResource(R.string.ratib_transliteration_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(item.transliteration, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp)
            }
            Text(stringResource(R.string.ratib_translation_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(localizedTranslation, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp)
            if (item.repetitions > 1) {
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.ratib_repeat_count, item.repetitions), style = MaterialTheme.typography.labelMedium)
                        Text(stringResource(R.string.ratib_repeat_progress, completedCount, item.repetitions), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { completedCount = (completedCount + 1).coerceAtMost(item.repetitions) }) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (completedCount >= item.repetitions) stringResource(R.string.ratib_repeat_done) else stringResource(R.string.ratib_repeat_tap))
                    }
                    TextButton(onClick = { completedCount = 0 }) {
                        Text(stringResource(R.string.ratib_repeat_reset))
                    }
                }
            }
        }
    }
}


private suspend fun <T> Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { value ->
            if (continuation.isActive) continuation.resume(value)
        }
        addOnFailureListener { error ->
            if (continuation.isActive) continuation.resumeWithException(error)
        }
        addOnCanceledListener {
            continuation.cancel()
        }
    }
