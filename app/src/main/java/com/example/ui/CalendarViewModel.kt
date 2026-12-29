package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DayNoteEntity
import com.example.data.DayNoteRepository
import com.example.model.CalendarDate
import com.example.model.YearMonthValue
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    CALENDAR,
    NOTES,
}

enum class CalendarViewMode {
    MONTH,
    WEEK,
}

enum class SaveStatusKind {
    NONE,
    SAVED,
    CLEARED,
    RESTORED,
    ERROR,
}

@Immutable
data class CalendarUiState(
    val activeTab: AppTab = AppTab.CALENDAR,
    val calendarMode: CalendarViewMode = CalendarViewMode.MONTH,
    val today: CalendarDate = CalendarDate.today(),
    val selectedDate: CalendarDate = CalendarDate.today(),
    val viewedMonth: YearMonthValue = YearMonthValue.fromDate(CalendarDate.today()),
    val viewedWeekAnchor: CalendarDate = CalendarDate.today(),
    val notesByKey: Map<String, DayNoteEntity> = emptyMap(),
    val allNotesSorted: List<DayNoteEntity> = emptyList(),
    val draftText: String = "",
    val hasUnsavedChanges: Boolean = false,
    val saveStatus: SaveStatusKind = SaveStatusKind.NONE,
    val searchQuery: String = "",
    val isLoaded: Boolean = false,
) {
    val selectedNote: DayNoteEntity?
        get() = notesByKey[selectedDate.toIsoKey()]

    val filteredNotes: List<DayNoteEntity>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return allNotesSorted
            return allNotesSorted.filter { entity ->
                val date = CalendarDate.fromIsoKey(entity.dateKey)
                entity.content.contains(q, ignoreCase = true) ||
                    (date?.matchesQuery(q) == true) ||
                    entity.dateKey.contains(q)
            }
        }
}

sealed interface UiFeedbackEvent {
    data class NoteDeletedWithUndo(val deletedNote: DayNoteEntity) : UiFeedbackEvent
    data object SaveFailed : UiFeedbackEvent
}

class CalendarViewModel(
    private val repository: DayNoteRepository,
) : ViewModel() {

    private val initialToday = CalendarDate.today()
    private val _uiState = MutableStateFlow(
        CalendarUiState(
            today = initialToday,
            selectedDate = initialToday,
            viewedMonth = YearMonthValue.fromDate(initialToday),
            viewedWeekAnchor = initialToday,
        ),
    )
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private val _feedbackEvents = MutableSharedFlow<UiFeedbackEvent>()
    val feedbackEvents: SharedFlow<UiFeedbackEvent> = _feedbackEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.allNotes.collect { notes ->
                val map = notes.associateBy { it.dateKey }
                _uiState.update { state ->
                    val currentKey = state.selectedDate.toIsoKey()
                    val serverContent = map[currentKey]?.content.orEmpty()
                    val shouldSyncDraft = !state.isLoaded || !state.hasUnsavedChanges
                    val nextDraft = if (shouldSyncDraft) serverContent else state.draftText
                    val nextDirty = nextDraft.trim() != serverContent.trim()
                    state.copy(
                        notesByKey = map,
                        allNotesSorted = notes,
                        draftText = nextDraft,
                        hasUnsavedChanges = nextDirty,
                        isLoaded = true,
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleCalendarMode() {
        _uiState.update { state ->
            val nextMode = if (state.calendarMode == CalendarViewMode.MONTH) {
                CalendarViewMode.WEEK
            } else {
                CalendarViewMode.MONTH
            }
            state.copy(
                calendarMode = nextMode,
                viewedMonth = YearMonthValue.fromDate(state.selectedDate),
                viewedWeekAnchor = state.selectedDate,
            )
        }
    }

    fun selectDate(date: CalendarDate) {
        _uiState.update { state ->
            val savedContent = state.notesByKey[date.toIsoKey()]?.content.orEmpty()
            state.copy(
                selectedDate = date,
                viewedMonth = YearMonthValue.fromDate(date),
                viewedWeekAnchor = date,
                draftText = savedContent,
                hasUnsavedChanges = false,
                saveStatus = SaveStatusKind.NONE,
            )
        }
    }

    fun openNoteInCalendar(dateKey: String) {
        val date = CalendarDate.fromIsoKey(dateKey) ?: return
        _uiState.update { state ->
            val savedContent = state.notesByKey[dateKey]?.content.orEmpty()
            state.copy(
                activeTab = AppTab.CALENDAR,
                selectedDate = date,
                viewedMonth = YearMonthValue.fromDate(date),
                viewedWeekAnchor = date,
                draftText = savedContent,
                hasUnsavedChanges = false,
                saveStatus = SaveStatusKind.NONE,
            )
        }
    }

    fun goToToday() {
        val now = CalendarDate.today()
        _uiState.update { state ->
            val savedContent = state.notesByKey[now.toIsoKey()]?.content.orEmpty()
            state.copy(
                activeTab = AppTab.CALENDAR,
                today = now,
                selectedDate = now,
                viewedMonth = YearMonthValue.fromDate(now),
                viewedWeekAnchor = now,
                draftText = savedContent,
                hasUnsavedChanges = false,
                saveStatus = SaveStatusKind.NONE,
            )
        }
    }

    fun previousPeriod() {
        _uiState.update { state ->
            if (state.calendarMode == CalendarViewMode.MONTH) {
                state.copy(viewedMonth = state.viewedMonth.plusMonths(-1))
            } else {
                val anchor = state.viewedWeekAnchor.plusDays(-7)
                state.copy(
                    viewedWeekAnchor = anchor,
                    viewedMonth = YearMonthValue.fromDate(anchor),
                )
            }
        }
    }

    fun nextPeriod() {
        _uiState.update { state ->
            if (state.calendarMode == CalendarViewMode.MONTH) {
                state.copy(viewedMonth = state.viewedMonth.plusMonths(1))
            } else {
                val anchor = state.viewedWeekAnchor.plusDays(7)
                state.copy(
                    viewedWeekAnchor = anchor,
                    viewedMonth = YearMonthValue.fromDate(anchor),
                )
            }
        }
    }

    fun onDraftChanged(text: String) {
        _uiState.update { state ->
            val savedContent = state.notesByKey[state.selectedDate.toIsoKey()]?.content.orEmpty()
            state.copy(
                draftText = text,
                hasUnsavedChanges = text.trim() != savedContent.trim(),
                saveStatus = if (state.saveStatus == SaveStatusKind.SAVED ||
                    state.saveStatus == SaveStatusKind.CLEARED
                ) {
                    SaveStatusKind.NONE
                } else {
                    state.saveStatus
                },
            )
        }
    }

    fun saveCurrentNote() {
        val snapshot = _uiState.value
        val key = snapshot.selectedDate.toIsoKey()
        val content = snapshot.draftText.trim()
        val existingNote = snapshot.notesByKey[key]
        viewModelScope.launch {
            runCatching {
                repository.saveNote(key, content)
            }.onSuccess {
                _uiState.update { state ->
                    if (state.selectedDate.toIsoKey() == key) {
                        state.copy(
                            draftText = content,
                            hasUnsavedChanges = false,
                            saveStatus = if (content.isEmpty()) {
                                SaveStatusKind.CLEARED
                            } else {
                                SaveStatusKind.SAVED
                            },
                        )
                    } else {
                        state
                    }
                }
                if (content.isEmpty() && existingNote != null) {
                    _feedbackEvents.emit(UiFeedbackEvent.NoteDeletedWithUndo(existingNote))
                }
            }.onFailure {
                _uiState.update { it.copy(saveStatus = SaveStatusKind.ERROR) }
                _feedbackEvents.emit(UiFeedbackEvent.SaveFailed)
            }
        }
    }

    fun clearCurrentNote() {
        val snapshot = _uiState.value
        val key = snapshot.selectedDate.toIsoKey()
        val existingNote = snapshot.notesByKey[key]
        if (existingNote == null && snapshot.draftText.isEmpty()) return

        viewModelScope.launch {
            runCatching {
                repository.deleteNote(key)
            }.onSuccess {
                _uiState.update { state ->
                    if (state.selectedDate.toIsoKey() == key) {
                        state.copy(
                            draftText = "",
                            hasUnsavedChanges = false,
                            saveStatus = SaveStatusKind.CLEARED,
                        )
                    } else {
                        state
                    }
                }
                if (existingNote != null) {
                    _feedbackEvents.emit(UiFeedbackEvent.NoteDeletedWithUndo(existingNote))
                }
            }.onFailure {
                _uiState.update { it.copy(saveStatus = SaveStatusKind.ERROR) }
                _feedbackEvents.emit(UiFeedbackEvent.SaveFailed)
            }
        }
    }

    fun deleteNoteByKey(dateKey: String) {
        val existingNote = _uiState.value.notesByKey[dateKey] ?: return
        viewModelScope.launch {
            runCatching {
                repository.deleteNote(dateKey)
            }.onSuccess {
                _feedbackEvents.emit(UiFeedbackEvent.NoteDeletedWithUndo(existingNote))
            }
        }
    }

    fun restoreNote(note: DayNoteEntity) {
        viewModelScope.launch {
            runCatching {
                repository.restoreNote(note)
            }.onSuccess {
                _uiState.update { state ->
                    if (state.selectedDate.toIsoKey() == note.dateKey) {
                        state.copy(
                            draftText = note.content,
                            hasUnsavedChanges = false,
                            saveStatus = SaveStatusKind.RESTORED,
                        )
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    class Factory(private val repository: DayNoteRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
                return CalendarViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
