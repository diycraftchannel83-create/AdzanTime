package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.ProphetStoriesRepository
import com.example.domain.model.IslamicEvent
import com.example.domain.model.ProphetFeatureTag
import com.example.ui.components.ContextualProphetCard
import com.example.ui.i18n.LocalizationHelper
import com.example.ui.theme.LocalAppColors
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.viewmodel.CalendarDayCell
import com.example.ui.viewmodel.MainUiState

@Composable
fun CalendarEventsScreen(
    state: MainUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectCell: (CalendarDayCell) -> Unit,
    onToggleEventReminder: (String) -> Unit,
    onOpenProphetStory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appColors = LocalAppColors.current
    val hijriStory = ProphetStoriesRepository.getForFeature(ProphetFeatureTag.KALENDER_HIJRIAH)
    val monthHeader = LocalizationHelper.formatMonthYear(context, state.calendarYear, state.calendarMonth)
    val dayHeaders = stringArrayResource(R.array.weekdays_short)

    val firstCurrentCell = state.calendarCells.firstOrNull { it.isCurrentMonth }
    val lastCurrentCell = state.calendarCells.lastOrNull { it.isCurrentMonth }
    val hijriSpanLabel = if (firstCurrentCell != null && lastCurrentCell != null) {
        if (firstCurrentCell.hijriDate.month == lastCurrentCell.hijriDate.month) {
            "${firstCurrentCell.hijriDate.monthName} ${firstCurrentCell.hijriDate.year} H"
        } else {
            "${firstCurrentCell.hijriDate.monthName} – ${lastCurrentCell.hijriDate.monthName} ${lastCurrentCell.hijriDate.year} H"
        }
    } else {
        state.todayHijri.formatted
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.calendar_title),
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                        Text(
                            text = state.todayHijri.formatted,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    TextButton(
                        onClick = onJumpToToday,
                        modifier = Modifier.testTag("jump_today_button")
                    ) {
                        Text(stringResource(R.string.btn_today))
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, appColors.subtleBorder),
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("prev_month_button")) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = monthHeader,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hijriSpanLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onNextMonth, modifier = Modifier.testTag("next_month_button")) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        dayHeaders.forEachIndexed { idx, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = if (idx == 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val rows = state.calendarCells.chunked(7)
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { cell ->
                                val isSelected = state.selectedDayCell?.let {
                                    it.gregorianYear == cell.gregorianYear &&
                                        it.gregorianMonth == cell.gregorianMonth &&
                                        it.gregorianDay == cell.gregorianDay
                                } == true
                                val hasEvents = cell.events.isNotEmpty()
                                val bgColor = when {
                                    cell.isToday -> MaterialTheme.colorScheme.primary
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    cell.isAyyamulBidh && cell.isCurrentMonth -> appColors.goldAccent.copy(alpha = 0.14f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val textColor = when {
                                    cell.isToday -> MaterialTheme.colorScheme.onPrimary
                                    !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bgColor)
                                        .then(
                                            if (isSelected && !cell.isToday) {
                                                Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable { onSelectCell(cell) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = cell.gregorianDay.toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (cell.isToday || hasEvents) FontWeight.Bold else FontWeight.Medium,
                                            color = textColor
                                        )
                                        Text(
                                            text = cell.hijriDate.day.toString(),
                                            fontSize = 9.sp,
                                            color = if (cell.isToday) {
                                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                            } else {
                                                textColor.copy(alpha = 0.7f)
                                            }
                                        )
                                        if (hasEvents) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (cell.isToday) MaterialTheme.colorScheme.onPrimary else appColors.goldAccent)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LegendDot(color = MaterialTheme.colorScheme.primary, label = stringResource(R.string.legend_today))
                        LegendDot(color = appColors.goldAccent.copy(alpha = 0.5f), label = stringResource(R.string.legend_ayyamul_bidh))
                    }
                }
            }
        }

        state.selectedDayCell?.let { cell ->
            item {
                val monthLabel = LocalizationHelper.formatMonthYear(context, cell.gregorianYear, cell.gregorianMonth)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${cell.gregorianDay} $monthLabel · ${cell.hijriDate.formatted}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        val badges = buildList {
                            if (cell.isFriday) add(stringResource(R.string.cal_friday))
                            if (cell.isAyyamulBidh) add(stringResource(R.string.cal_ayyamul_bidh))
                            if (cell.isMondayThursday) add(stringResource(R.string.cal_mon_thu))
                            cell.events.forEach { add(stringResource(it.titleResId)) }
                        }
                        Text(
                            text = if (badges.isEmpty()) stringResource(R.string.cal_normal_day) else badges.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            ContextualProphetCard(
                badgeLabel = stringResource(R.string.hijri_story_badge),
                story = hijriStory,
                languageOption = state.preferences.languageOption,
                onOpenStory = onOpenProphetStory,
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }

        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.islamic_events_header),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(state.upcomingEvents, key = { it.id }) { event ->
            IslamicEventCard(
                event = event,
                onToggleReminder = { onToggleEventReminder(event.id) },
                onOpenProphetStory = { onOpenProphetStory(event.relatedProphetId) },
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IslamicEventCard(
    event: IslamicEvent,
    onToggleReminder: () -> Unit,
    onOpenProphetStory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appColors = LocalAppColors.current
    val countdownLabel = when (event.daysUntil) {
        0L -> stringResource(R.string.countdown_today)
        1L -> stringResource(R.string.countdown_tomorrow)
        else -> stringResource(R.string.countdown_days_fmt, event.daysUntil)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, appColors.subtleBorder),
        modifier = modifier.fillMaxWidth()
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
                        text = stringResource(event.categoryResId),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = countdownLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(event.titleResId),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(
                    R.string.approx_gregorian_fmt,
                    event.gregorianDay,
                    event.gregorianMonth,
                    event.gregorianYear
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(event.summaryResId),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.practices_prefix_fmt, stringResource(event.amalanResId)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = appColors.arabicSurface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenProphetStory() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_story_verse),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (event.reminderEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = if (event.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.label_remind), style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = event.reminderEnabled,
                        onCheckedChange = { onToggleReminder() }
                    )
                }
            }
        }
    }
}
