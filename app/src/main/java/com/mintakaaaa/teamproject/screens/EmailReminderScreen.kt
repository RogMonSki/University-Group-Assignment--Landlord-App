package com.mintakaaaa.teamproject.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.EmailPreviewData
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
    var amountDueText by remember { mutableStateOf("") }
    LaunchedEffect(bill, property, billCompany) {
        if (bill != null && property != null && billCompany != null) {
            subjectLineText = "${property!!.name} bill: ${billCompany!!.companyName}"
            amountDueText = "${bill!!.amountDue}"
        }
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

                    OutlinedTextField( // TODO: auto fill this depending on params sent to this page...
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

                    OutlinedTextField( // TODO: again pass in but make user only type numbers and show the pound somehow.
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

                    // TODO: calendar select - or can auto fill to exactly 1 month after previous bill due date
                    // CalendarSelect()
                    Spacer(Modifier
                        .size(100.dp, 50.dp)
                        .background(Color.Black)) // remove when added calendar select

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

                    // TODO: add are you sure popup onClick cancel because user might lose lots of texts accidentally...
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { navController.popBackStack() }, shape = RoundedCornerShape(5.dp),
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
                                imageVector = Icons.Filled.Cancel,
                                contentDescription = "Cancel",
                                tint = Color.White
                            )
                            Text(text = "Cancel", modifier = Modifier.padding(start = 4.dp))
                        }

                        Button(onClick = {
                            val previewData = EmailPreviewData(
                                subjectLine = subjectLineText,
                                amountDue = bill?.amountDue ?: 0.00,
                                dueDate = bill?.dueDate ?: 0,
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