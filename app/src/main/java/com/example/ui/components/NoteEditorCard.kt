package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CalendarDate
import com.example.model.formatUpdatedTime
import com.example.ui.SaveStatusKind
import com.example.ui.theme.LocalCalendarColors
import com.example.ui.theme.NotoSansTamil
import com.example.ui.theme.PlusJakartaSans

@Composable
fun NoteEditorCard(
    selectedDate: CalendarDate,
    draftText: String,
    hasUnsavedChanges: Boolean,
    lastSavedMillis: Long?,
    saveStatus: SaveStatusKind,
    onDraftChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCalendarColors.current
    val canClear = draftText.isNotEmpty() || lastSavedMillis != null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_editor_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, extra.cardBorder),
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            // Selected date banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedDate.englishFullDate(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${selectedDate.englishWeekday()} · ${selectedDate.tamilWeekday()}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            // Unsaved indicator chip
            AnimatedVisibility(
                visible = hasUnsavedChanges,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(extra.unsavedContainer)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(extra.unsavedText),
                    )
                    Text(
                        text = stringResource(R.string.note_unsaved_hint),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = extra.unsavedText,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.note_prompt_label),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = NotoSansTamil,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = draftText,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 132.dp)
                    .testTag("note_text_field"),
                placeholder = {
                    Text(
                        text = stringResource(R.string.note_placeholder),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = NotoSansTamil,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = NotoSansTamil,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                shape = RoundedCornerShape(16.dp),
                minLines = 4,
                maxLines = 10,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extra.editorBackground,
                    unfocusedContainerColor = extra.editorBackground,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = extra.cardBorder,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            val helperText = if (lastSavedMillis != null && !hasUnsavedChanges) {
                "${stringResource(R.string.status_saved_at_prefix)} ${formatUpdatedTime(lastSavedMillis)}"
            } else {
                stringResource(R.string.note_save_hint)
            }
            Text(
                text = helperText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NotoSansTamil,
                    fontWeight = FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Save & Clear action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("save_note_button"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 3.dp,
                        pressedElevation = 1.dp,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_save_notes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = NotoSansTamil,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onClearClick,
                    enabled = canClear,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("clear_note_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (canClear) extra.cardBorder else extra.cardBorder.copy(alpha = 0.5f),
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = extra.clearText,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_clear),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }

            // Inline status feedback
            AnimatedVisibility(
                visible = saveStatus != SaveStatusKind.NONE,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                val statusConfig = when (saveStatus) {
                    SaveStatusKind.SAVED -> Triple(
                        Icons.Rounded.CheckCircle,
                        extra.noteDot,
                        stringResource(R.string.status_saved),
                    )
                    SaveStatusKind.CLEARED -> Triple(
                        Icons.Rounded.DeleteOutline,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        stringResource(R.string.status_cleared),
                    )
                    SaveStatusKind.RESTORED -> Triple(
                        Icons.Rounded.History,
                        MaterialTheme.colorScheme.primary,
                        stringResource(R.string.status_restored),
                    )
                    SaveStatusKind.ERROR -> Triple(
                        Icons.Rounded.ErrorOutline,
                        extra.clearText,
                        stringResource(R.string.status_error_save),
                    )
                    SaveStatusKind.NONE -> null
                }

                if (statusConfig != null) {
                    val (icon, color, message) = statusConfig
                    Row(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .testTag("note_save_status"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NotoSansTamil,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = color,
                        )
                    }
                }
            }
        }
    }
}
