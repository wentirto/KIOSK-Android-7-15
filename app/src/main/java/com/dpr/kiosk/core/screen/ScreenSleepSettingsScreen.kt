package com.dpr.kiosk.core.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenSleepSettingsScreen(
    preferences: ScreenSleepPreferences,
    initialSettings: ScreenSleepSettings,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {
    var enabled by remember {
        mutableStateOf(initialSettings.enabled)
    }

    var offTime by remember {
        mutableStateOf(initialSettings.offTime)
    }

    var onTime by remember {
        mutableStateOf(initialSettings.onTime)
    }

    var showOffTimePicker by remember {
        mutableStateOf(false)
    }

    var showOnTimePicker by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),

            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Screen Sleep",
                fontSize = 32.sp
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Enable Screen Sleep",
                    fontSize = 22.sp
                )

                Switch(
                    checked = enabled,

                    onCheckedChange = {
                        enabled = it
                    }
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            Button(
                onClick = {
                    showOffTimePicker = true
                }
            ) {

                Text(
                    text = "Screen OFF: $offTime"
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Button(
                onClick = {
                    showOnTimePicker = true
                }
            ) {

                Text(
                    text = "Screen ON: $onTime"
                )
            }

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {

                Button(
                    onClick = {

                        scope.launch {

                            preferences.saveSettings(
                                ScreenSleepSettings(
                                    enabled = enabled,
                                    offTime = offTime,
                                    onTime = onTime
                                )
                            )

                            onSaved()
                        }
                    }
                ) {

                    Text("SIMPAN")
                }

                Button(
                    onClick = onCancel
                ) {

                    Text("BATAL")
                }
            }
        }
    }

    if (showOffTimePicker) {

        val initialTime =
            parseTime(offTime)

        val timePickerState =
            rememberTimePickerState(
                initialHour = initialTime.first,
                initialMinute = initialTime.second,
                is24Hour = true
            )

        TimePickerDialog(
            onDismissRequest = {
                showOffTimePicker = false
            },

            confirmButton = {

                Button(
                    onClick = {

                        offTime =
                            formatTime(
                                timePickerState.hour,
                                timePickerState.minute
                            )

                        showOffTimePicker = false
                    }
                ) {

                    Text("OK")
                }
            },

            dismissButton = {

                Button(
                    onClick = {
                        showOffTimePicker = false
                    }
                ) {

                    Text("BATAL")
                }
            },

            title = {
                Text("Pilih waktu Screen OFF")
            }

        ) {

            TimePicker(
                state = timePickerState
            )
        }
    }

    if (showOnTimePicker) {

        val initialTime =
            parseTime(onTime)

        val timePickerState =
            rememberTimePickerState(
                initialHour = initialTime.first,
                initialMinute = initialTime.second,
                is24Hour = true
            )

        TimePickerDialog(
            onDismissRequest = {
                showOnTimePicker = false
            },

            confirmButton = {

                Button(
                    onClick = {

                        onTime =
                            formatTime(
                                timePickerState.hour,
                                timePickerState.minute
                            )

                        showOnTimePicker = false
                    }
                ) {

                    Text("OK")
                }
            },

            dismissButton = {

                Button(
                    onClick = {
                        showOnTimePicker = false
                    }
                ) {

                    Text("BATAL")
                }
            },

            title = {
                Text("Pilih waktu Screen ON")
            }

        ) {

            TimePicker(
                state = timePickerState
            )
        }
    }
}

private fun parseTime(
    value: String
): Pair<Int, Int> {

    val parts =
        value.split(":")

    if (parts.size != 2) {
        return 0 to 0
    }

    val hour =
        parts[0].toIntOrNull() ?: 0

    val minute =
        parts[1].toIntOrNull() ?: 0

    return hour.coerceIn(0, 23) to
            minute.coerceIn(0, 59)
}

private fun formatTime(
    hour: Int,
    minute: Int
): String {

    return "%02d:%02d".format(
        hour,
        minute
    )
}