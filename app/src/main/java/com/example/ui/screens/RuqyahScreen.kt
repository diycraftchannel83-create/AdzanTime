package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.QuranCatalog
import com.example.data.content.RuqyahCatalog
import com.example.data.content.RuqyahCategory
import com.example.data.content.RuqyahEntry
import com.example.domain.model.QuranAyah
import com.example.domain.model.QuranReciter
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.LocalQuranFontFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.viewmodel.MainUiState

@Composable
fun RuqyahScreen(
    state: MainUiState,
    onLoadVerses: () -> Unit,
    onSelectCategory: (RuqyahCategory?) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onPlayAll: () -> Unit,
    onPlayCategory: (RuqyahCategory) -> Unit,
    onPlayEntry: (RuqyahEntry) -> Unit,
    onPlayAyah: (RuqyahEntry, Int) -> Unit,
    onTogglePauseOrResume: () -> Unit,
    onPlayPrev: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleLoop: () -> Unit,
    onStopAudio: () -> Unit,
    onDownloadAllOffline: () -> Unit,
    onCancelDownload: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopAudio()
        onBack()
    }

    LaunchedEffect(Unit) {
        onLoadVerses()
    }

    val appColors = LocalAppColors.current
    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
    val selectedCategory = state.ruqyahSelectedCategory
    val displayedCategories = remember(selectedCategory) {
        if (selectedCategory != null) listOf(selectedCategory) else RuqyahCategory.entries
    }
    val hasActiveRuqyahAudio = state.ruqyahAudioQueue.isNotEmpty() && state.quranAudioState.activeGlobalAyah != null

    Column(modifier = modifier.fillMaxSize()) {
        // Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onStopAudio()
                            onBack()
                        },
                        modifier = Modifier.testTag("ruqyah_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ruqyah_title),
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(
                                R.string.ruqyah_header_subtitle_fmt,
                                RuqyahCatalog.allEntries.size,
                                RuqyahCatalog.allGlobalAyahNumbers.distinct().size
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = if (state.quranDownloadProgress.isDownloading) onCancelDownload else onDownloadAllOffline,
                        modifier = Modifier.testTag("ruqyah_download_offline_button")
                    ) {
                        Icon(
                            imageVector = if (state.ruqyahCachedAudioCount >= state.ruqyahTotalAudioCount) {
                                Icons.Filled.OfflinePin
                            } else {
                                Icons.Filled.Download
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${state.ruqyahCachedAudioCount}/${state.ruqyahTotalAudioCount}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                HorizontalDivider(color = appColors.subtleBorder)
            }
        }

        // Main Scrollable Content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Banner & Master Controls
            item(key = "ruqyah_hero") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        appColors.heroGradientStart,
                                        appColors.heroGradientEnd
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = appColors.goldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.ruqyah_hero_badge),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = appColors.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = stringResource(R.string.ruqyah_hero_title),
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = Color.White
                            )

                            Text(
                                text = stringResource(R.string.ruqyah_hero_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (hasActiveRuqyahAudio) onStopAudio() else onPlayAll()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = appColors.goldAccent,
                                        contentColor = Color(0xFF1F1600)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("ruqyah_play_all_button")
                                ) {
                                    Icon(
                                        imageVector = if (hasActiveRuqyahAudio) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(
                                            if (hasActiveRuqyahAudio) R.string.ruqyah_stop_audio else R.string.ruqyah_play_all
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (state.quranDownloadProgress.isDownloading) onCancelDownload()
                                        else onDownloadAllOffline()
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(
                                            if (state.quranDownloadProgress.isDownloading) R.string.btn_cancel
                                            else R.string.ruqyah_download_offline
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onToggleLoop,
                                colors = if (state.ruqyahIsLooping) {
                                    ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = appColors.heroGradientStart
                                    )
                                } else {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.12f),
                                        contentColor = Color.White
                                    )
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (state.ruqyahIsLooping) appColors.goldAccent else Color.White.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ruqyah_repeat_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Repeat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.ruqyah_repeat_all),
                                    fontWeight = if (state.ruqyahIsLooping) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }

                            if (state.quranDownloadProgress.isDownloading) {
                                val downloadFraction = if (state.quranDownloadProgress.total > 0) {
                                    (state.quranDownloadProgress.completed.toFloat() / state.quranDownloadProgress.total).coerceIn(0f, 1f)
                                } else 0f
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    LinearProgressIndicator(
                                        progress = { downloadFraction },
                                        color = appColors.goldAccent,
                                        trackColor = Color.White.copy(alpha = 0.25f),
                                        modifier = Modifier.fillMaxWidth().height(6.dp)
                                    )
                                    Text(
                                        text = "${state.quranDownloadProgress.taskLabel} (${state.quranDownloadProgress.completed}/${state.quranDownloadProgress.total})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reciter Selector & Category Filter Chips
            item(key = "ruqyah_filters") {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.quran_reciter_label),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        QuranReciter.entries.forEach { reciter ->
                            FilterChip(
                                selected = state.preferences.quranReciter == reciter,
                                onClick = { onSelectReciter(reciter) },
                                label = { Text(reciter.shortName) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text(stringResource(R.string.filter_all_fmt, RuqyahCatalog.allEntries.size)) },
                            modifier = Modifier.testTag("ruqyah_cat_all")
                        )
                        RuqyahCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(stringResource(cat.titleResId)) },
                                modifier = Modifier.testTag("ruqyah_cat_${cat.id}")
                            )
                        }
                    }
                }
            }

            if (state.ruqyahVersesLoading && state.ruqyahVersesMap.isEmpty()) {
                item(key = "ruqyah_loading_banner") {
                    Row(
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = stringResource(R.string.quran_loading),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Categories and Entries
            displayedCategories.forEachIndexed { catIdx, category ->
                val catEntries = RuqyahCatalog.entriesForCategory(category)
                item(key = "cat_header_${category.id}") {
                    RuqyahCategoryHeaderCard(
                        number = category.ordinal + 1,
                        category = category,
                        entryCount = catEntries.size,
                        onPlayCategory = { onPlayCategory(category) },
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }

                items(catEntries, key = { it.id }) { entry ->
                    val isEntryActive = state.ruqyahActiveEntryId == entry.id &&
                        state.quranAudioState.activeGlobalAyah != null
                    val isEntryPlaying = isEntryActive && state.quranAudioState.isPlaying
                    val isEntryBuffering = isEntryActive && state.quranAudioState.isBuffering
                    val expanded = expandedMap[entry.id] ?: isEntryActive

                    RuqyahEntryCard(
                        entry = entry,
                        verses = state.ruqyahVersesMap[entry.id].orEmpty(),
                        expanded = expanded,
                        isActiveEntry = isEntryActive,
                        isPlayingEntry = isEntryPlaying,
                        isBufferingEntry = isEntryBuffering,
                        activeGlobalAyah = state.quranAudioState.activeGlobalAyah,
                        isAudioPlaying = state.quranAudioState.isPlaying,
                        isAudioBuffering = state.quranAudioState.isBuffering,
                        arabicFontSizeSp = state.preferences.quranFontSizeSp,
                        showTransliteration = state.preferences.showQuranTransliteration,
                        showTranslation = state.preferences.showQuranTranslation,
                        onToggleExpand = { expandedMap[entry.id] = !expanded },
                        onPlayEntry = { onPlayEntry(entry) },
                        onPlayAyah = { globalAyah -> onPlayAyah(entry, globalAyah) },
                        modifier = Modifier.widthIn(max = 600.dp)
                    )
                }
            }
        }

        // Docked Ruqyah Audio Player Bar
        if (hasActiveRuqyahAudio) {
            val activeGlobal = state.quranAudioState.activeGlobalAyah!!
            val activeEntry = RuqyahCatalog.findEntryByGlobalAyah(activeGlobal)
            val activeAyahObj = activeEntry?.let { entry ->
                state.ruqyahVersesMap[entry.id]?.firstOrNull { it.globalNumber == activeGlobal }
            }
            val ayahLabel = if (activeAyahObj != null) {
                "${activeAyahObj.surahLatinName} : ${activeAyahObj.numberInSurah}"
            } else {
                activeEntry?.displayReference ?: "Ruqyah #$activeGlobal"
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = appColors.subtleBorder)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ayahLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.quranAudioState.reciter.shortName} · ${activeEntry?.displayReference ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(onClick = onPlayPrev) {
                            Icon(
                                imageVector = Icons.Filled.SkipPrevious,
                                contentDescription = stringResource(R.string.quran_prev)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(onClick = onTogglePauseOrResume) {
                                if (state.quranAudioState.isBuffering) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (state.quranAudioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = stringResource(R.string.quran_play_ayah),
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }

                        IconButton(onClick = onPlayNext) {
                            Icon(
                                imageVector = Icons.Filled.SkipNext,
                                contentDescription = stringResource(R.string.quran_next)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (state.ruqyahIsLooping) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                Color.Transparent
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            IconButton(
                                onClick = onToggleLoop,
                                modifier = Modifier.testTag("ruqyah_player_repeat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Repeat,
                                    contentDescription = stringResource(R.string.ruqyah_repeat_all),
                                    tint = if (state.ruqyahIsLooping) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(onClick = onStopAudio) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = stringResource(R.string.quran_stop_audio)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuqyahCategoryHeaderCard(
    number: Int,
    category: RuqyahCategory,
    entryCount: Int,
    onPlayCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, appColors.subtleBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = number.toString(),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(category.titleResId),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "${stringResource(category.subtitleResId)} · $entryCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = onPlayCategory,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("ruqyah_play_cat_${category.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.ruqyah_play_short),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun RuqyahEntryCard(
    entry: RuqyahEntry,
    verses: List<QuranAyah>,
    expanded: Boolean,
    isActiveEntry: Boolean,
    isPlayingEntry: Boolean,
    isBufferingEntry: Boolean,
    activeGlobalAyah: Int?,
    isAudioPlaying: Boolean,
    isAudioBuffering: Boolean,
    arabicFontSizeSp: Float,
    showTransliteration: Boolean,
    showTranslation: Boolean,
    onToggleExpand: () -> Unit,
    onPlayEntry: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val quranFont = LocalQuranFontFamily.current

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActiveEntry) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isActiveEntry) 1.5.dp else 1.dp,
            color = if (isActiveEntry) MaterialTheme.colorScheme.primary else appColors.subtleBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ruqyah_card_${entry.id}")
            .clickable { onToggleExpand() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = entry.displayReference,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = entry.surahInfo.arabicName,
                            fontFamily = quranFont,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(entry.benefitResId),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = CircleShape,
                    color = if (isActiveEntry) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onPlayEntry() }
                        .testTag("ruqyah_play_${entry.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isBufferingEntry) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = if (isActiveEntry) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlayingEntry) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = entry.displayReference,
                                tint = if (isActiveEntry) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.ruqyah_ayah_count_fmt, entry.globalAyahNumbers.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(
                            if (expanded) R.string.ruqyah_hide_verses else R.string.ruqyah_show_verses
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = appColors.subtleBorder)
                    if (verses.isEmpty()) {
                        Text(
                            text = stringResource(R.string.ruqyah_verses_offline_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        verses.forEach { ayah ->
                            val isThisAyahActive = activeGlobalAyah == ayah.globalNumber
                            val isThisAyahPlaying = isThisAyahActive && isAudioPlaying
                            val isThisAyahBuffering = isThisAyahActive && isAudioBuffering
                            val marker = " ﴿${QuranCatalog.toArabicIndicDigits(ayah.numberInSurah)}﴾"

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isThisAyahActive) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    appColors.arabicSurface
                                },
                                border = if (isThisAyahActive) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                } else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "${ayah.surahNumber}:${ayah.numberInSurah}",
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onPlayAyah(ayah.globalNumber) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            if (isThisAyahBuffering) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            } else {
                                                Icon(
                                                    imageVector = if (isThisAyahPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = stringResource(R.string.quran_play_ayah),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = ayah.arabicText + marker,
                                            fontFamily = quranFont,
                                            fontSize = arabicFontSizeSp.sp,
                                            lineHeight = (arabicFontSizeSp * 1.9f).sp,
                                            textAlign = TextAlign.Right,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (showTransliteration && ayah.transliterationText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = ayah.transliterationText,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (showTranslation && ayah.translationText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = ayah.translationText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
