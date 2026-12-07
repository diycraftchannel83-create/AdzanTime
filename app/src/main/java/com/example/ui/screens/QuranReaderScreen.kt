package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.QuranCatalog
import com.example.domain.model.QuranAyah
import com.example.domain.model.QuranFontOption
import com.example.domain.model.QuranReaderMode
import com.example.domain.model.QuranReciter
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.LocalQuranFontFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.QuranContentUiState

@Composable
fun QuranReaderScreen(
    state: MainUiState,
    onRetry: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenJuz: (Int) -> Unit,
    onToggleBookmark: (QuranAyah) -> Unit,
    onPlayOrToggleAyah: (QuranAyah) -> Unit,
    onPlayPrevAyah: () -> Unit,
    onPlayNextAyah: () -> Unit,
    onStopAudio: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectQuranFont: (QuranFontOption) -> Unit,
    onToggleTransliteration: (Boolean) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onToggleOfflineMode: (Boolean) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onDownloadAllTextOffline: () -> Unit,
    onDownloadSurahAudioOffline: (Int) -> Unit,
    onCancelDownload: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onStopAudio()
        onBack()
    }

    val appColors = LocalAppColors.current
    val clipboard = LocalClipboardManager.current
    var showDisplayOptions by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Column(modifier = modifier.fillMaxSize()) {
        // Top Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onStopAudio()
                            onBack()
                        },
                        modifier = Modifier.testTag("quran_reader_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }

                    val content = state.quranContentState as? QuranContentUiState.Success
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = content?.headerTitle ?: stringResource(R.string.quran_title),
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (content != null) {
                            Text(
                                text = content.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (content != null) {
                        Text(
                            text = content.headerArabic,
                            fontFamily = LocalQuranFontFamily.current,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = { showDisplayOptions = !showDisplayOptions },
                        modifier = Modifier.testTag("quran_display_options_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = stringResource(R.string.quran_font_size)
                        )
                    }
                }

                AnimatedVisibility(visible = showDisplayOptions) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        HorizontalDivider(color = appColors.subtleBorder)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${stringResource(R.string.quran_font_size)} (${state.preferences.quranFontSizeSp.toInt()}sp)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = state.preferences.quranFontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 20f..38f
                        )
                        Text(
                            text = stringResource(R.string.settings_quran_font),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuranFontOption.entries.forEach { fontOpt ->
                                FilterChip(
                                    selected = state.preferences.quranFontOption == fontOpt,
                                    onClick = { onSelectQuranFont(fontOpt) },
                                    label = {
                                        Text(
                                            text = stringResource(fontOpt.titleResId),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.quran_show_transliteration),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = state.preferences.showQuranTransliteration,
                                onCheckedChange = onToggleTransliteration
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.quran_show_translation),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = state.preferences.showQuranTranslation,
                                onCheckedChange = onToggleTranslation
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.quran_offline_mode),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = state.preferences.quranOfflineMode,
                                onCheckedChange = onToggleOfflineMode
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.quran_reciter_label),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuranReciter.entries.forEach { reciter ->
                                FilterChip(
                                    selected = state.preferences.quranReciter == reciter,
                                    onClick = { onSelectReciter(reciter) },
                                    label = {
                                        Text(
                                            text = reciter.shortName,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = appColors.subtleBorder)
            }
        }

        // Main Content
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (val content = state.quranContentState) {
                is QuranContentUiState.Idle, is QuranContentUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.quran_loading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is QuranContentUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, appColors.subtleBorder),
                            modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.quran_error_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = content.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                if (content.isOfflineMissing) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { onToggleOfflineMode(false) }) {
                                            Text(stringResource(R.string.btn_turn_off_offline))
                                        }
                                        Button(onClick = onDownloadAllTextOffline) {
                                            Text(stringResource(R.string.quran_download_30juz_text))
                                        }
                                    }
                                } else {
                                    Button(onClick = onRetry) {
                                        Text(stringResource(R.string.btn_retry))
                                    }
                                }
                            }
                        }
                    }
                }

                is QuranContentUiState.Success -> {
                    LaunchedEffect(content.scrollToAyahNumber, content.targetNumber, content.mode) {
                        val targetAyah = content.scrollToAyahNumber ?: return@LaunchedEffect
                        val idx = content.ayahs.indexOfFirst { it.numberInSurah == targetAyah }
                        if (idx >= 0) {
                            listState.animateScrollToItem(idx + 1)
                        }
                    }

                    val activeAudio = state.quranAudioState.activeGlobalAyah
                    LaunchedEffect(activeAudio) {
                        if (activeAudio != null) {
                            val idx = content.ayahs.indexOfFirst { it.globalNumber == activeAudio }
                            if (idx >= 0) {
                                listState.animateScrollToItem(idx + 1)
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Bismillah & Translation Attribution + Offline Surah Audio Bar
                        item(key = "header_bismillah") {
                            Column(
                                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (content.mode == QuranReaderMode.SURAH && content.targetNumber != 1 && content.targetNumber != 9) {
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                            fontFamily = LocalQuranFontFamily.current,
                                            fontSize = 27.sp,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 14.dp, horizontal = 16.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.quran_translation_edition_fmt,
                                            content.translationEditionLabel
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (content.mode == QuranReaderMode.SURAH) {
                                        val isAudioCached = content.targetNumber in state.quranOfflineStats.cachedAudioSurahNumbers
                                        if (isAudioCached) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.OfflinePin,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = stringResource(R.string.quran_offline_ready),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        } else if (!state.quranDownloadProgress.isDownloading) {
                                            OutlinedButton(
                                                onClick = { onDownloadSurahAudioOffline(content.targetNumber) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.testTag("download_surah_audio_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Download,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = stringResource(R.string.quran_download_surah_audio),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    }
                                }

                                val dl = state.quranDownloadProgress
                                if (dl.isDownloading) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        LinearProgressIndicator(
                                            progress = {
                                                if (dl.total > 0) dl.completed.toFloat() / dl.total.toFloat() else 0f
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${dl.completed}/${dl.total}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                        TextButton(onClick = onCancelDownload) {
                                            Text(stringResource(R.string.btn_cancel_download))
                                        }
                                    }
                                }
                            }
                        }

                        itemsIndexed(
                            items = content.ayahs,
                            key = { _, ayah -> ayah.globalNumber }
                        ) { idx, ayah ->
                            val prevSurah = content.ayahs.getOrNull(idx - 1)?.surahNumber
                            val showSurahDivider = content.mode == QuranReaderMode.JUZ && prevSurah != ayah.surahNumber

                            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                                if (showSurahDivider) {
                                    SurahInJuzHeaderCard(surahNumber = ayah.surahNumber)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                val isBookmarked = state.quranBookmarks.any {
                                    it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.numberInSurah
                                }
                                val isActiveAudio = state.quranAudioState.activeGlobalAyah == ayah.globalNumber
                                val isPlaying = isActiveAudio && state.quranAudioState.isPlaying
                                val isBuffering = isActiveAudio && state.quranAudioState.isBuffering

                                AyahCard(
                                    ayah = ayah,
                                    arabicFontSizeSp = state.preferences.quranFontSizeSp,
                                    showTransliteration = state.preferences.showQuranTransliteration,
                                    showTranslation = state.preferences.showQuranTranslation,
                                    isBookmarked = isBookmarked,
                                    isActiveAudio = isActiveAudio,
                                    isPlaying = isPlaying,
                                    isBuffering = isBuffering,
                                    onPlayOrToggle = { onPlayOrToggleAyah(ayah) },
                                    onToggleBookmark = { onToggleBookmark(ayah) },
                                    onCopy = {
                                        clipboard.setText(
                                            AnnotatedString(
                                                "${ayah.arabicText}\n\n${ayah.translationText}\n(${ayah.surahLatinName} ${ayah.surahNumber}:${ayah.numberInSurah})"
                                            )
                                        )
                                    }
                                )
                            }
                        }

                        // Previous / Next Navigation Footer
                        item(key = "footer_nav") {
                            val maxTarget = if (content.mode == QuranReaderMode.SURAH) 114 else 30
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    enabled = content.targetNumber > 1,
                                    onClick = {
                                        if (content.mode == QuranReaderMode.SURAH) {
                                            onOpenSurah(content.targetNumber - 1)
                                        } else {
                                            onOpenJuz(content.targetNumber - 1)
                                        }
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.quran_prev))
                                }

                                Button(
                                    enabled = content.targetNumber < maxTarget,
                                    onClick = {
                                        if (content.mode == QuranReaderMode.SURAH) {
                                            onOpenSurah(content.targetNumber + 1)
                                        } else {
                                            onOpenJuz(content.targetNumber + 1)
                                        }
                                    }
                                ) {
                                    Text(stringResource(R.string.quran_next))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Audio Bar if Audio Active
        val activeGlobal = state.quranAudioState.activeGlobalAyah
        val successContent = state.quranContentState as? QuranContentUiState.Success
        if (activeGlobal != null && successContent != null) {
            val playingAyah = successContent.ayahs.firstOrNull { it.globalNumber == activeGlobal }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (playingAyah != null) {
                                "${playingAyah.surahLatinName} · ${playingAyah.surahNumber}:${playingAyah.numberInSurah}"
                            } else {
                                stringResource(R.string.quran_play_ayah)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        val reciterLabel = state.quranAudioState.reciter.displayName
                        val offlineSuffix = if (state.quranAudioState.isOfflineFile) {
                            " · ${stringResource(R.string.quran_offline_ready)}"
                        } else {
                            ""
                        }
                        Text(
                            text = "$reciterLabel$offlineSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPlayPrevAyah) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.quran_prev)
                            )
                        }
                        IconButton(
                            onClick = {
                                if (playingAyah != null) onPlayOrToggleAyah(playingAyah)
                            }
                        ) {
                            if (state.quranAudioState.isBuffering) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = if (state.quranAudioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.quran_play_ayah)
                                )
                            }
                        }
                        IconButton(onClick = onPlayNextAyah) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.quran_next)
                            )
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
private fun SurahInJuzHeaderCard(surahNumber: Int) {
    val surah = QuranCatalog.getSurah(surahNumber)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${surah.number}. ${surah.latinName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = stringResource(R.string.quran_ayahs_fmt, surah.versesCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
            Text(
                text = surah.arabicName,
                fontFamily = LocalQuranFontFamily.current,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun AyahCard(
    ayah: QuranAyah,
    arabicFontSizeSp: Float,
    showTransliteration: Boolean,
    showTranslation: Boolean,
    isBookmarked: Boolean,
    isActiveAudio: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onPlayOrToggle: () -> Unit,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit
) {
    val appColors = LocalAppColors.current
    val arabicMarker = " ﴿${QuranCatalog.toArabicIndicDigits(ayah.numberInSurah)}﴾"

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActiveAudio) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isActiveAudio) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, appColors.subtleBorder)
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ayah_card_${ayah.surahNumber}_${ayah.numberInSurah}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${ayah.surahNumber}:${ayah.numberInSurah}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.quran_juz_fmt, ayah.juz),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayOrToggle,
                        modifier = Modifier.size(40.dp)
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = stringResource(R.string.quran_play_ayah),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.quran_copy_ayah),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = stringResource(R.string.quran_tab_bookmarks),
                            tint = if (isBookmarked) appColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayah.arabicText + arabicMarker,
                    fontFamily = LocalQuranFontFamily.current,
                    fontSize = arabicFontSizeSp.sp,
                    lineHeight = (arabicFontSizeSp * 1.95f).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showTransliteration && ayah.transliterationText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.transliterationText,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showTranslation && ayah.translationText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ayah.translationText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
