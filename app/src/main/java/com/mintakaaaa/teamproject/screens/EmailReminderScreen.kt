package com.mintakaaaa.teamproject.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.dto.EmailPreviewData
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun EmailReminderScreen(
    navController: NavHostController, viewModel: LandlordViewModel,
    billId: Long, propertyId: Long
) {
    val bill by viewModel.getBillById(billId).collectAsState(initial = null)
    val billCompany by viewModel.getBillCompanyById(bill?.billCompanyId ?: -1L)
        .collectAsState(initial = null)

    val property by viewModel.getPropertyById(propertyId).collectAsState(initial = null)

    var subjectLineText by remember { mutableStateOf("") }
    var amountDueText by remember { mutableStateOf("") } // due - paid
    var dueDateText by remember { mutableStateOf("") }

    LaunchedEffect(bill, property, billCompany) {
        if (bill != null && property != null && billCompany != null) {
            subjectLineText = "${property!!.name} bill: ${billCompany!!.companyName}"
            amountDueText = "${bill!!.amountDue - bill!!.amountPaid}"
            Log.d("ABC", bill!!.dueDate.toString())
        }
    }

    var selectedDate by remember(bill) {
        mutableLongStateOf(bill?.dueDate ?: 0L)
    }

    val user by viewModel.user.collectAsState(initial = User(userId = 0, contactText = "", paymentText = "", emailText= ""))
    var contactText by remember(user) { mutableStateOf(user.contactText) }
    var paymentText by remember(user) { mutableStateOf(user.paymentText) }

    var extraNotesText by remember { mutableStateOf("") }

    Column(Modifier
        .fillMaxSize()
        .background(Color(0xFFE8EBF4))) {

        MenuHeader("Bill Payment Request")

        Column(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(text = "Subject line", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = subjectLineText,
                        onValueChange = { subjectLineText = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp),
                        placeholder = { Text("Subject line") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = true
                    )

                    Text(
                        text = "Amount due",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    OutlinedTextField(
                        value = amountDueText,
                        onValueChange = { amountDueText = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp),
                        placeholder = { Text("Amount due") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = true
                    )

                    Text(
                        text = "Due date",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    Text(
                        text = "Selected: ${formatDate(selectedDate)}",
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = 14.sp,
                        color = Color(0xFF193371),
                        fontWeight = FontWeight.Medium
                    )

                    bill?.dueDate?.let { due ->
                        DueDatePicker(prepopulated = due) { picked ->
                            selectedDate = picked
                            dueDateText = picked.toString()
                        }
                    }

                    Text(text = "How to pay", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = paymentText,
                        onValueChange = { paymentText = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp),
                        placeholder = { Text("Payment information") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = false
                    )

                    Text(
                        text = "Contact",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    OutlinedTextField(
                        value = contactText,
                        onValueChange = { contactText = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp),
                        placeholder = { Text("Contact information") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = false
                    )

                    Text(
                        text = "Extra notes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    OutlinedTextField(
                        value = extraNotesText,
                        onValueChange = { extraNotesText = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 5.dp),
                        placeholder = { Text("Extra notes") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = false
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF193371)
                            )
                        ) {
                            Text("Cancel")
                        }

                        Button(onClick = {
                            val previewData = EmailPreviewData(
                                subjectLine = subjectLineText,
                                amountDue = amountDueText,
                                dueDate = formatDate(selectedDate),
                                paymentText = paymentText,
                                contactText = contactText,
                                extraNotes = extraNotesText
                            )
                            viewModel.setEmailPreview(previewData)
                            navController.navigate("emailReminderPreview/${propertyId}")
                                         },
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Preview,
                                contentDescription = "Preview",
                                tint = Color.White
                            )
                            Text(text = "Preview", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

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


fun formatDate(millis: Long): String =
    java.time.Instant.ofEpochMilli(millis)
        .atZone(java.time.ZoneId.systemDefault())
        .toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy"))