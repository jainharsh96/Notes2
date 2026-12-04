package com.notes.shared.coreUi.datetimepicker

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notes.shared.painterResource
import com.notes.shared.utils.DateFormatter
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import notes2.shared.generated.resources.Res
import notes2.shared.generated.resources.ic_arrow_back_black_24dp

@Composable
fun AppDatePicker(
    onDateSelected: (dateLong: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis ?: 0L)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTimePicker(
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(is24Hour = false)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onTimeSelected(timePickerState.hour, timePickerState.minute)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        text = {
            TimePicker(
                state = timePickerState,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun AppDateTimePicker(
    initialSelectedDateTime : Long? = null,
    onDateTimeSelected: (dateTimeLong: Long) -> Unit,
    onDismiss: () -> Unit
) {
    var isDateSelected by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialSelectedDateTime)
    val initialTime = remember(initialSelectedDateTime) {
        initialSelectedDateTime?.let {
            Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).time
        }
    }
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime?.hour ?: 0,
        initialMinute = initialTime?.minute ?: 0,
        is24Hour = false
    )
    var selectedDateLong by remember { mutableStateOf(0L) }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = datePickerState.selectedDateMillis != null && datePickerState.selectedDateMillis != 0L,
                onClick = {
                if (!isDateSelected) {
                    selectedDateLong = DateFormatter.utcMillisToLocalMillis(datePickerState.selectedDateMillis ?: 0L)
                    isDateSelected = true
                } else {
                    val selectedTimeMillis =
                        (timePickerState.hour * 60 * 60 * 1000) + (timePickerState.minute * 60 * 1000)
                    val dateTimeLong = selectedDateLong + selectedTimeMillis
                    onDateTimeSelected(dateTimeLong)
                    onDismiss()
                }
            }) {
                Text(if (isDateSelected) "OK" else "Next")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        if (isDateSelected) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) {
                Row(
                    modifier = Modifier.padding(bottom = 28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_arrow_back_black_24dp),
                        contentDescription = "",
                        modifier = Modifier.padding(start = 20.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable {
                                isDateSelected = false
                            },
                    )
                    Text(
                        modifier = Modifier.padding(start = 20.dp),
                        text = remember(selectedDateLong) {
                            DateFormatter.format(
                                selectedDateLong,
                                DateFormatter.NOTE_ONLY_DATE_FORMAT
                            )
                        },
                        fontSize = 16.sp
                    )
                }
                TimePicker(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    state = timePickerState
                )
            }
        } else {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
@Preview
private fun PreviewAppDateTimePicker() {
    Box(modifier = Modifier.fillMaxSize()) {
        AppDateTimePicker(
            onDateTimeSelected = { dateLong ->
                // Handle the selected date here
            },
            onDismiss = {
                // Handle the dismiss action here
            }
        )
    }
}