package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CalendarCard
import com.example.ui.components.NoteEditorCard
import com.example.ui.components.NotesListScreen
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.theme.NotoSansTamil
import com.example.ui.theme.PlusJakartaSans

@Composable
fun CalendarApp(viewModel: CalendarViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val extra = LocalCalendarColors.current

    val clearedMsg = stringResource(R.string.status_cleared)
    val undoLabel = stringResource(R.string.action_undo)
    val errorSaveMsg = stringResource(R.string.status_error_save)

    LaunchedEffect(viewModel) {
        viewModel.feedbackEvents.collect { event ->
            when (event) {
                is UiFeedbackEvent.NoteDeletedWithUndo -> {
                    val result = snackbarHostState.showSnackbar(
                        message = clearedMsg,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreNote(event.deletedNote)
                    }
                }
                UiFeedbackEvent.SaveFailed -> {
                    snackbarHostState.showSnackbar(
                        message = errorSaveMsg,
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    // Return to Calendar tab on back press from Notes tab
    BackHandler(enabled = uiState.activeTab == AppTab.NOTES) {
        viewModel.selectTab(AppTab.CALENDAR)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val washHeight = (size.height * 0.34f).coerceAtMost(720f)
                drawRect(
                    color = extra.washBottom,
                    size = size,
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(extra.washTop, extra.washMid, extra.washBottom),
                        startY = 0f,
                        endY = washHeight,
                    ),
                    topLeft = Offset.Zero,
                    size = Size(size.width, washHeight),
                )
            },
    ) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isExpanded) {
                    BottomNavBar(
                        activeTab = uiState.activeTab,
                        notesCount = uiState.allNotesSorted.size,
                        onSelectTab = {
                            focusManager.clearFocus()
                            viewModel.selectTab(it)
                        },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
            ) {
                if (isExpanded) {
                    SideNavRail(
                        activeTab = uiState.activeTab,
                        notesCount = uiState.allNotesSorted.size,
                        onSelectTab = {
                            focusManager.clearFocus()
                            viewModel.selectTab(it)
                        },
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    // Shared brand top bar
                    BrandHeader(
                        onTodayClick = {
                            focusManager.clearFocus()
                            viewModel.goToToday()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = if (isExpanded) 1120.dp else 600.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    )

                    AnimatedContent(
                        targetState = uiState.activeTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content_transition",
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        when (tab) {
                            AppTab.CALENDAR -> {
                                if (isExpanded) {
                                    // Tablet / Expanded List-Detail side-by-side layout
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .widthIn(max = 1120.dp)
                                            .align(Alignment.CenterHorizontally)
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = 16.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        CalendarCard(
                                            calendarMode = uiState.calendarMode,
                                            viewedMonth = uiState.viewedMonth,
                                            viewedWeekAnchor = uiState.viewedWeekAnchor,
                                            selectedDate = uiState.selectedDate,
                                            today = uiState.today,
                                            noteDateKeys = uiState.notesByKey.keys,
                                            onSelectDate = {
                                                focusManager.clearFocus()
                                                viewModel.selectDate(it)
                                            },
                                            onPreviousPeriod = viewModel::previousPeriod,
                                            onNextPeriod = viewModel::nextPeriod,
                                            onToggleMode = viewModel::toggleCalendarMode,
                                            modifier = Modifier.weight(1.05f),
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            NoteEditorCard(
                                                selectedDate = uiState.selectedDate,
                                                draftText = uiState.draftText,
                                                hasUnsavedChanges = uiState.hasUnsavedChanges,
                                                lastSavedMillis = uiState.selectedNote?.updatedAtMillis,
                                                saveStatus = uiState.saveStatus,
                                                onDraftChange = viewModel::onDraftChanged,
                                                onSaveClick = {
                                                    focusManager.clearFocus()
                                                    viewModel.saveCurrentNote()
                                                },
                                                onClearClick = {
                                                    focusManager.clearFocus()
                                                    viewModel.clearCurrentNote()
                                                },
                                            )
                                            PrivacyFooter()
                                        }
                                    }
                                } else {
                                    // Phone / Medium stacked scrollable layout
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .widthIn(max = 600.dp)
                                                .padding(horizontal = 16.dp),
                                            verticalArrangement = Arrangement.spacedBy(16.dp),
                                        ) {
                                            CalendarCard(
                                                calendarMode = uiState.calendarMode,
                                                viewedMonth = uiState.viewedMonth,
                                                viewedWeekAnchor = uiState.viewedWeekAnchor,
                                                selectedDate = uiState.selectedDate,
                                                today = uiState.today,
                                                noteDateKeys = uiState.notesByKey.keys,
                                                onSelectDate = {
                                                    focusManager.clearFocus()
                                                    viewModel.selectDate(it)
                                                },
                                                onPreviousPeriod = viewModel::previousPeriod,
                                                onNextPeriod = viewModel::nextPeriod,
                                                onToggleMode = viewModel::toggleCalendarMode,
                                            )
                                            NoteEditorCard(
                                                selectedDate = uiState.selectedDate,
                                                draftText = uiState.draftText,
                                                hasUnsavedChanges = uiState.hasUnsavedChanges,
                                                lastSavedMillis = uiState.selectedNote?.updatedAtMillis,
                                                saveStatus = uiState.saveStatus,
                                                onDraftChange = viewModel::onDraftChanged,
                                                onSaveClick = {
                                                    focusManager.clearFocus()
                                                    viewModel.saveCurrentNote()
                                                },
                                                onClearClick = {
                                                    focusManager.clearFocus()
                                                    viewModel.clearCurrentNote()
                                                },
                                            )
                                            PrivacyFooter(
                                                modifier = Modifier.padding(top = 2.dp, bottom = 20.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            AppTab.NOTES -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    NotesListScreen(
                                        allNotesCount = uiState.allNotesSorted.size,
                                        notes = uiState.filteredNotes,
                                        searchQuery = uiState.searchQuery,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onOpenNote = {
                                            focusManager.clearFocus()
                                            viewModel.openNoteInCalendar(it)
                                        },
                                        onDeleteNote = viewModel::deleteNoteByKey,
                                        onGoToCalendar = { viewModel.selectTab(AppTab.CALENDAR) },
                                        modifier = Modifier.widthIn(max = 680.dp),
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

@Composable
private fun BrandHeader(
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCalendarColors.current

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(15.dp),
                        ambientColor = extra.primaryGlow.copy(alpha = 0.35f),
                        spotColor = extra.primaryGlow.copy(alpha = 0.35f),
                    )
                    .clip(RoundedCornerShape(15.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_app_logo),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = NotoSansTamil,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            onClick = onTodayClick,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("today_button"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, extra.cardBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Today,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = stringResource(R.string.action_today),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.action_today_en),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    activeTab: AppTab,
    notesCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    val extra = LocalCalendarColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, extra.cardBorder),
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            windowInsets = NavigationBarDefaults.windowInsets,
        ) {
            NavigationBarItem(
                selected = activeTab == AppTab.CALENDAR,
                onClick = { onSelectTab(AppTab.CALENDAR) },
                modifier = Modifier.testTag("nav_calendar"),
                icon = {
                    Icon(
                        imageVector = if (activeTab == AppTab.CALENDAR) {
                            Icons.Rounded.CalendarMonth
                        } else {
                            Icons.Outlined.CalendarMonth
                        },
                        contentDescription = stringResource(R.string.nav_calendar_en),
                    )
                },
                label = {
                    Text(
                        text = "${stringResource(R.string.nav_calendar)} · ${stringResource(R.string.nav_calendar_en)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
            NavigationBarItem(
                selected = activeTab == AppTab.NOTES,
                onClick = { onSelectTab(AppTab.NOTES) },
                modifier = Modifier.testTag("nav_notes"),
                icon = {
                    Icon(
                        imageVector = if (activeTab == AppTab.NOTES) {
                            Icons.Rounded.StickyNote2
                        } else {
                            Icons.Outlined.StickyNote2
                        },
                        contentDescription = stringResource(R.string.nav_notes_en),
                    )
                },
                label = {
                    val countSuffix = if (notesCount > 0) " ($notesCount)" else ""
                    Text(
                        text = "${stringResource(R.string.nav_notes)} · ${stringResource(R.string.nav_notes_en)}$countSuffix",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun SideNavRail(
    activeTab: AppTab,
    notesCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxHeight(),
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        NavigationRailItem(
            selected = activeTab == AppTab.CALENDAR,
            onClick = { onSelectTab(AppTab.CALENDAR) },
            modifier = Modifier.testTag("rail_calendar"),
            icon = {
                Icon(
                    imageVector = if (activeTab == AppTab.CALENDAR) {
                        Icons.Rounded.CalendarMonth
                    } else {
                        Icons.Outlined.CalendarMonth
                    },
                    contentDescription = stringResource(R.string.nav_calendar_en),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_calendar_en),
                    style = MaterialTheme.typography.labelSmall,
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = activeTab == AppTab.NOTES,
            onClick = { onSelectTab(AppTab.NOTES) },
            modifier = Modifier.testTag("rail_notes"),
            icon = {
                Icon(
                    imageVector = if (activeTab == AppTab.NOTES) {
                        Icons.Rounded.StickyNote2
                    } else {
                        Icons.Outlined.StickyNote2
                    },
                    contentDescription = stringResource(R.string.nav_notes_en),
                )
            },
            label = {
                val suffix = if (notesCount > 0) " ($notesCount)" else ""
                Text(
                    text = "${stringResource(R.string.nav_notes_en)}$suffix",
                    style = MaterialTheme.typography.labelSmall,
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        )
    }
}

@Composable
private fun PrivacyFooter(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.size(13.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.privacy_footer),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NotoSansTamil,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )
    }
}
