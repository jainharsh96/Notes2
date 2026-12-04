package com.notes.shared.ui.reminders

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notes.shared.coreUi.TopBar
import com.notes.shared.coreUi.datetimepicker.AppDateTimePicker
import com.notes.shared.painterResource
import com.notes.shared.ui.NavigationAction
import com.notes.shared.ui.createnotescreen.SetHint
import com.notes.shared.ui.uientity.ReminderEntity
import com.notes.shared.ui.uientity.ReminderState
import com.notes.shared.utils.DateFormatter
import com.notes.shared.utils.colorResource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import notes2.shared.generated.resources.Res
import notes2.shared.generated.resources.add_notes
import notes2.shared.generated.resources.colorPrimaryDark
import notes2.shared.generated.resources.colorUpdate
import notes2.shared.generated.resources.disable
import notes2.shared.generated.resources.ic_arrow_back_black_24dp
import notes2.shared.generated.resources.ic_check_black_24dp
import notes2.shared.generated.resources.white


@Composable
fun AddEditReminderScreenShared(
    state: AddEditReminderContract.State,
    effect: SharedFlow<AddEditReminderContract.SideEffect>,
    onAction: (NavigationAction) -> Unit,
    event: (AddEditReminderContract.Event) -> Unit
) {
    val allowToSave = state.reminderEntity?.title?.isNotEmpty() == true
    LaunchedEffect(key1 = Unit) {
        if (state.reminderEntity == null){
            event(AddEditReminderContract.Event.LoadReminder)
        }
    }
    LaunchedEffect(key1 = Unit) {
        effect.collect { sideEffect ->
            when (sideEffect) {
                AddEditReminderContract.SideEffect.ClickBack -> onAction(NavigationAction.Back)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar(
                title = state.getTitle(),
                leadingIcons = {
                    Image(
                        painter = painterResource(Res.drawable.ic_arrow_back_black_24dp),
                        contentDescription = "",
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { onAction(NavigationAction.Back) },
                    )
                },
            )

            ReminderDateTimePicker(
                modifier = Modifier.padding(16.dp),
                remindAtDateLong = state.reminderEntity?.getRemindAtDateLongUtc() ?: 0L,
                title = state.reminderEntity?.remindAtDate.orEmpty(),
                onChangeReminder = { newVal ->
                    event(AddEditReminderContract.Event.OnSetRemindAt(newVal))
                }
            )

            Text(
                modifier = Modifier.padding(start = 16.dp),
                text = "REMINDER FREQUENCY (in days)",
                color = colorResource(Res.string.disable),
                fontSize = 12.sp
            )
            BasicTextField(
                value = state.reminderEntity?.frequency.toString(),
                onValueChange = { newVal ->
                    event(AddEditReminderContract.Event.OnSetFrequency(newVal.toIntOrNull() ?: 0))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp),
                textStyle = TextStyle(fontSize = 16.sp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                decorationBox = { innerTextField ->
                    SetHint(
                        hint = "    Enter Frequency, 0 means does not repeat",
                        showHint = state.reminderEntity?.frequency == 0
                    )
                    innerTextField()
                }
            )

            Text(
                modifier = Modifier.padding(start = 16.dp, top = 16.dp),
                text = "REMINDER TITLE",
                color = colorResource(Res.string.disable),
                fontSize = 12.sp
            )
            BasicTextField(
                value = state.reminderEntity?.title.orEmpty(),
                onValueChange = { newVal ->
                    event(AddEditReminderContract.Event.OnTypeTitle(newVal))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                textStyle = TextStyle(fontSize = 16.sp),
                decorationBox = { innerTextField ->
                    SetHint(
                        hint = "Give reminder title and description in next lines",
                        showHint = state.reminderEntity?.title?.isEmpty() == true
                    )
                    innerTextField()
                }
            )

            Button(
                onClick = { event(AddEditReminderContract.Event.SaveReminder) },
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                enabled = allowToSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(if (allowToSave.not()) Res.string.disable else Res.string.colorUpdate)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_check_black_24dp),
                    contentDescription = "", colorFilter = ColorFilter.tint(
                        colorResource(Res.string.white)
                    )
                )
            }
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)) // dim background
                .clickable(enabled = false) {},  // disable clicks
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun ReminderDateTimePicker(
    modifier: Modifier = Modifier,
    remindAtDateLong : Long,
    title: String,
    onChangeReminder: (Long) -> Unit
) {
    var showDateTimePicker by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier
                .background(Color.Transparent),
            text = "REMIND AT",
            color = colorResource(Res.string.disable),
            fontSize = 12.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth()
            .clickable {
                showDateTimePicker = true
            }.padding(bottom = 12.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
            )
            Icon(
                painter = painterResource(Res.drawable.add_notes),
                contentDescription = "",
                modifier = Modifier.padding(start = 6.dp)
                    .size(16.dp),
                tint = colorResource(Res.string.colorPrimaryDark),
            )
        }
    }
    if (showDateTimePicker) {
        AppDateTimePicker(
            initialSelectedDateTime = remindAtDateLong.takeIf { it > 0 },
            onDateTimeSelected = { dateTimeLong ->
                // Handle the selected date and time here
                showDateTimePicker = false
                onChangeReminder(dateTimeLong)
            },
            onDismiss = {
                showDateTimePicker = false
            }
        )
    }
}

@Composable
@Preview
private fun PreviewAddEditReminderScreenShared() {
    val currentTime = remember {
        DateFormatter.currentDateTime()
    }
    Box(modifier = Modifier.fillMaxSize().background(color = Color.White)) {
        AddEditReminderScreenShared(
            state = AddEditReminderContract.State(
                isLoading = false,
                isEditing = false,
                reminderEntity = ReminderEntity(
                    title = "",
                    createdDate = 0L,
                    updatedDate = 0L,
                    remindAtDate = currentTime,
                    frequency = 0,
                    state = ReminderState.SET,
                    linkedNoteId = null
                )
            ),
            effect = MutableSharedFlow(),
            onAction = {},
            event = {}
        )
    }
}