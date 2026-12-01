package com.studyfolder.ui.newtask

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.studyfolder.data.SampleData

@Composable
fun NewTaskScreen(onBack: () -> Unit, onSaved: () -> Unit) {
    var state by remember {
        mutableStateOf(
            NewTaskUiState(
                subjects = SampleData.subjects,
                photoPaths = listOf("contoh1.jpg", "contoh2.jpg"),
                selectedSubjectId = SampleData.subjects.first().id,
            ),
        )
    }

    NewTaskContent(
        state = state,
        onBack = onBack,
        onSelectSubject = { id -> state = state.copy(selectedSubjectId = id) },
        onTitleChange = { text -> state = state.copy(title = text) },
        onPickDate = {},
        onPickTime = {},
        onAddToCalendarChange = { checked -> state = state.copy(addToCalendar = checked) },
        onRemindMeChange = { checked -> state = state.copy(remindMe = checked) },
        onAddPhoto = onBack,
        onSave = onSaved,
    )
}