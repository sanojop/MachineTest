package com.app.flagschallenge.ui.util
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.app.flagschallenge.R
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialogUtil(
    onSave: (LocalDateTime) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState()
    val now = LocalDateTime.now()

    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            Button(onClick = {
                val setTime = now.withHour(timePickerState.hour)
                    .withMinute(timePickerState.minute)
                    .withSecond(0)
                onSave(setTime)
            }) {
                Text(stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel))
            }
        },
        text = {
            TimePicker(state = timePickerState)
        }
    )
}
