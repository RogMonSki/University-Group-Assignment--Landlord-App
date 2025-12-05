package com.mintakaaaa.teamproject.helper

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDateTime
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar

enum class EmailScreenType {
    ISSUE_BILL,
    REMINDER
}

fun formatDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("dd/MM/yy"))

@Composable
fun DueDatePicker(prepopulated: Long, onPick: (Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val state = rememberDatePickerState(initialSelectedDateMillis = prepopulated)

    Button(
        onClick = { open = true },
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF193371),
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(6.dp)
    ) {
        Text("Select due date")
    }

    if (open) {
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let(onPick)
                    open = false
                }) { Text("Select") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

fun calculateNextBackupTime(hour: Int, minute: Int, frequency: String): Calendar {
    val now = Calendar.getInstance()

    val next = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    when (frequency.lowercase()) {
        "daily" -> { if (next.before(now)) next.add(Calendar.DAY_OF_MONTH, 1) }
        "weekly" -> { if (next.before(now)) next.add(Calendar.WEEK_OF_YEAR, 1) }
        "monthly" -> { if (next.before(now)) next.add(Calendar.MONTH, 1) }
    }
    return next
}

fun formatTimestamp(ts: String): String {
    val instant = Instant.parse(ts)
    val dt = instant.atZone(ZoneId.systemDefault()).toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss - dd/MM/yy")
    return dt.format(formatter)
}
