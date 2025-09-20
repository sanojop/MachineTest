package com.app.flagschallenge.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.app.flagschallenge.R
import com.app.flagschallenge.ui.util.TimePickerDialogUtil
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TimeSetter(onSave: (LocalDateTime) -> Unit) {
    var openDialog by remember { mutableStateOf(false) }
    var selectedTime by remember { mutableStateOf<LocalDateTime?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { openDialog = true }) {
            Text(stringResource(id = R.string.select_challenge_time))
        }

        selectedTime?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    id = R.string.selected_time,
                    it.format(DateTimeFormatter.ofPattern("HH:mm"))
                ),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        if (openDialog) {
            TimePickerDialogUtil(
                onSave = {
                    selectedTime = it
                    onSave(it)
                    openDialog = false
                },
                onDismiss = { openDialog = false }
            )
        }
    }
}
