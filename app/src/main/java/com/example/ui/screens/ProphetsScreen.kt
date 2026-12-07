package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.ProphetFeatureTag
import com.example.domain.model.ProphetStory
import com.example.ui.i18n.LocalizationHelper
import com.example.ui.i18n.ProphetStoriesLocalization
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.LocalQuranFontFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.viewmodel.MainUiState

@Composable
fun ProphetsScreen(
    state: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectTag: (ProphetFeatureTag?) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenStory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val langTag = LocalizationHelper.effectiveLanguageTag(context, state.preferences.languageOption)
    val appColors = LocalAppColors.current
    val bookmarkedIds = state.preferences.bookmarkedProphetIds

    val localizedStories = state.prophetStories.map { ProphetStoriesLocalization.localize(it, langTag) }

    val filteredStories = localizedStories.filter { story ->
        val matchesQuery = state.prophetSearchQuery.isBlank() ||
            story.prophetName.contains(state.prophetSearchQuery, ignoreCase = true) ||
            story.title.contains(state.prophetSearchQuery, ignoreCase = true) ||
            story.surahReference.contains(state.prophetSearchQuery, ignoreCase = true) ||
            story.indonesianTranslation.contains(state.prophetSearchQuery, ignoreCase = true)

        val matchesTag = state.prophetFilterTag == null || state.prophetFilterTag in story.featureTags
        val matchesBookmark = !state.showBookmarkedProphetsOnly || story.id in bookmarkedIds

        matchesQuery && matchesTag && matchesBookmark
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_prophet_heritage),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            appColors.heroGradientStart.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.prophets_banner_title),
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.prophets_banner_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = state.prophetSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.prophets_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prophet_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.prophetFilterTag == null && !state.showBookmarkedProphetsOnly,
                        onClick = { onSelectTag(null) },
                        label = { Text(stringResource(R.string.filter_all_fmt, state.prophetStories.size)) }
                    )
                    FilterChip(
                        selected = state.showBookmarkedProphetsOnly,
                        onClick = onToggleBookmarkedOnly,
                        label = { Text(stringResource(R.string.filter_saved_fmt, bookmarkedIds.size)) }
                    )
                    FilterChip(
                        selected = state.prophetFilterTag == ProphetFeatureTag.JADWAL_SHOLAT,
                        onClick = { onSelectTag(ProphetFeatureTag.JADWAL_SHOLAT) },
                        label = { Text(stringResource(R.string.filter_prayer)) }
                    )
                    FilterChip(
                        selected = state.prophetFilterTag == ProphetFeatureTag.MASJID_TERDEKAT,
                        onClick = { onSelectTag(ProphetFeatureTag.MASJID_TERDEKAT) },
                        label = { Text(stringResource(R.string.filter_mosque)) }
                    )
                    FilterChip(
                        selected = state.prophetFilterTag == ProphetFeatureTag.KALENDER_HIJRIAH,
                        onClick = { onSelectTag(ProphetFeatureTag.KALENDER_HIJRIAH) },
                        label = { Text(stringResource(R.string.filter_calendar)) }
                    )
                    FilterChip(
                        selected = state.prophetFilterTag == ProphetFeatureTag.IBADAH_HARIAN,
                        onClick = { onSelectTag(ProphetFeatureTag.IBADAH_HARIAN) },
                        label = { Text(stringResource(R.string.filter_worship)) }
                    )
                }
            }
        }

        items(filteredStories, key = { it.id }) { story ->
            ProphetLibraryCard(
                story = story,
                isBookmarked = story.id in bookmarkedIds,
                onToggleBookmark = { onToggleBookmark(story.id) },
                onClick = { onOpenStory(story.id) },
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }
    }
}

@Composable
private fun ProphetLibraryCard(
    story: ProphetStory,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, appColors.subtleBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("prophet_card_${story.id}")
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = story.surahReference,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isBookmarked) appColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = story.prophetName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = story.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = appColors.arabicSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = story.arabicVerse,
                            fontFamily = LocalQuranFontFamily.current,
                            fontSize = 18.sp,
                            lineHeight = 30.sp,
                            textAlign = TextAlign.Right,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\"${story.indonesianTranslation}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = story.eraOrTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.read_more_arrow),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
