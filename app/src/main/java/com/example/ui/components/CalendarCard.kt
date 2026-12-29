package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CalendarDate
import com.example.model.YearMonthValue
import com.example.ui.CalendarViewMode
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.theme.NotoSansTamil
import com.example.ui.theme.PlusJakartaSans

@Composable
fun CalendarCard(
    calendarMode: CalendarViewMode,
    viewedMonth: YearMonthValue,
    viewedWeekAnchor: CalendarDate,
    selectedDate: CalendarDate,
    today: CalendarDate,
    noteDateKeys: Set<String>,
    onSelectDate: (CalendarDate) -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCalendarColors.current
    val isMonthMode = calendarMode == CalendarViewMode.MONTH

    val periodKey = if (isMonthMode) {
        "${viewedMonth.year}-${viewedMonth.month}"
    } else {
        "w-${viewedWeekAnchor.startOfWeek().toIsoKey()}"
    }

    val headerEnglish = if (isMonthMode) {
        viewedMonth.englishTitle()
    } else {
        val start = viewedWeekAnchor.startOfWeek()
        val end = start.plusDays(6)
        if (start.month == end.month) {
            "${start.day}–${end.day} ${end.shortEnglishMonth()} ${end.year}"
        } else {
            "${start.day} ${start.shortEnglishMonth()} – ${end.day} ${end.shortEnglishMonth()}"
        }
    }

    val headerTamil = if (isMonthMode) {
        viewedMonth.tamilTitle()
    } else {
        viewedWeekAnchor.startOfWeek().tamilMonthYear()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calendar_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, extra.cardBorder),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            // Month / Week Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerEnglish,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = headerTamil,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onPreviousPeriod,
                        modifier = Modifier.testTag("prev_period_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, extra.cardBorder, RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = stringResource(
                                    if (isMonthMode) R.string.cd_previous_month else R.string.cd_previous_week,
                                ),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onNextPeriod,
                        modifier = Modifier.testTag("next_period_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, extra.cardBorder, RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = stringResource(
                                    if (isMonthMode) R.string.cd_next_month else R.string.cd_next_week,
                                ),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hint + Month/Week mode toggle chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.calendar_select_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onToggleMode,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_calendar_mode_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (isMonthMode) Icons.Rounded.ViewWeek else Icons.Rounded.CalendarMonth,
                            contentDescription = stringResource(R.string.cd_toggle_view),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(
                                if (isMonthMode) R.string.calendar_view_week else R.string.calendar_view_month,
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NotoSansTamil,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bilingual Sun-Sat weekday header row
            Row(modifier = Modifier.fillMaxWidth()) {
                for (index in 0 until 7) {
                    val isSunday = index == 0
                    val isSaturday = index == 6
                    val headerColor = when {
                        isSunday -> extra.sundayText
                        isSaturday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = CalendarDate.TAMIL_WEEKDAYS_SHORT[index],
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NotoSansTamil,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            color = headerColor,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = CalendarDate.ENGLISH_WEEKDAYS_SHORT[index],
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                            ),
                            color = headerColor.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Animated calendar grid (month or week)
            AnimatedContent(
                targetState = Triple(calendarMode, periodKey, viewedMonth),
                transitionSpec = {
                    val direction = if (targetState.second >= initialState.second) 1 else -1
                    (slideInHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    ) { width -> direction * width / 6 } + fadeIn())
                        .togetherWith(
                            slideOutHorizontally(
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            ) { width -> -direction * width / 6 } + fadeOut(),
                        )
                },
                label = "calendar_period_transition",
            ) { (mode, _, monthValue) ->
                val dates = remember(mode, monthValue, viewedWeekAnchor) {
                    if (mode == CalendarViewMode.MONTH) {
                        monthValue.monthGridDates()
                    } else {
                        viewedWeekAnchor.weekDates()
                    }
                }
                val rows = remember(dates) { dates.chunked(7) }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            week.forEach { date ->
                                val isInCurrentMonth = if (mode == CalendarViewMode.MONTH) {
                                    date.year == monthValue.year && date.month == monthValue.month
                                } else {
                                    true
                                }
                                val isSelected = date == selectedDate
                                val isToday = date == today
                                val hasNote = noteDateKeys.contains(date.toIsoKey())

                                DayCell(
                                    date = date,
                                    isInCurrentMonth = isInCurrentMonth,
                                    isSelected = isSelected,
                                    isToday = isToday,
                                    hasNote = hasNote,
                                    onClick = { onSelectDate(date) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Legend Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LegendItem(
                    dotColor = extra.noteDot,
                    outlineColor = null,
                    label = stringResource(R.string.legend_has_note),
                    modifier = Modifier.weight(1f, fill = false),
                )
                LegendItem(
                    dotColor = MaterialTheme.colorScheme.primary,
                    outlineColor = null,
                    label = stringResource(R.string.legend_selected),
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    date: CalendarDate,
    isInCurrentMonth: Boolean,
    isSelected: Boolean,
    isToday: Boolean,
    hasNote: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCalendarColors.current
    val shape = RoundedCornerShape(14.dp)
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "day_elevation",
    )

    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> extra.todayFill
        else -> Color.Transparent
    }

    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.primary
        !isInCurrentMonth -> extra.outOfMonthText
        date.isSunday() -> extra.sundayText
        else -> MaterialTheme.colorScheme.onSurface
    }

    val noteDotColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else extra.noteDot
    val accessibilityLabel = buildString {
        append(date.englishFullDate())
        append(", ")
        append(date.englishWeekday())
        if (isToday) append(", Today")
        if (hasNote) append(", has saved note")
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = extra.primaryGlow.copy(alpha = 0.35f),
                spotColor = extra.primaryGlow.copy(alpha = 0.35f),
            )
            .clip(shape)
            .background(bgColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(1.5.dp, extra.todayOutline, shape)
                } else {
                    Modifier
                },
            )
            .semantics {
                contentDescription = accessibilityLabel
                selected = isSelected
            }
            .clickable(onClick = onClick)
            .testTag("day_cell_${date.toIsoKey()}"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = date.day.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = textColor,
            maxLines = 1,
        )
        if (hasNote) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(noteDotColor),
            )
        }
    }
}

@Composable
private fun LegendItem(
    dotColor: Color,
    outlineColor: Color?,
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
                .then(
                    if (outlineColor != null) {
                        Modifier.border(1.dp, outlineColor, CircleShape)
                    } else {
                        Modifier
                    },
                ),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NotoSansTamil,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
