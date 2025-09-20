package com.app.flagschallenge.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.*

/**
 * Simple hour/min/sec setter used in your screenshots.
 * Calls onSave(epochMillis) when Save is pressed.
 */
@Composable
fun TimeSetterScreen(
    modifier: Modifier = Modifier,
    onSave: (epochMillis: Long) -> Unit
) {
    var hour by remember { mutableStateOf("0") }
    var minute by remember { mutableStateOf("0") }
    var second by remember { mutableStateOf("0") }

    Card(modifier = modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "WILL START IN", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "00:20", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = hour,
                    onValueChange = { hour = it.filterDigits() },
                    label = { Text("Hour") },
                    singleLine = true,
                    modifier = Modifier.width(80.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = minute,
                    onValueChange = { minute = it.filterDigits() },
                    label = { Text("Minute") },
                    singleLine = true,
                    modifier = Modifier.width(80.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = second,
                    onValueChange = { second = it.filterDigits() },
                    label = { Text("Second") },
                    singleLine = true,
                    modifier = Modifier.width(80.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = {
                val cal = Calendar.getInstance()
                val now = cal.timeInMillis
                cal.add(Calendar.HOUR_OF_DAY, hour.toIntSafe())
                cal.add(Calendar.MINUTE, minute.toIntSafe())
                cal.add(Calendar.SECOND, second.toIntSafe())
                onSave(cal.timeInMillis)
            }) {
                Text("Save")
            }
        }
    }
}

/** small helpers */
private fun String.filterDigits() = this.filter { it.isDigit() }
private fun String.toIntSafe(): Int = this.filterDigits().ifEmpty { "0" }.toInt()
