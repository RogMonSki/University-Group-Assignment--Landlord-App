package com.mintakaaaa.teamproject.screens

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
import com.mintakaaaa.teamproject.data.dto.EmailPreviewData
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.flow.first

@Composable
fun TenantUnpaidEmailReminderScreen(
    navController: NavHostController,
    viewModel: LandlordViewModel,
    tenantId: Long
) {
    val tenant by viewModel.getTenantById(tenantId).collectAsState(initial = null)
    val unpaidBills by viewModel.getTenantUnpaidBills(tenantId).collectAsState(initial = emptyList())

    var subjectLineText by remember { mutableStateOf("") }
    var billsSummaryText by remember { mutableStateOf("") }
    var totalOwed by remember { mutableStateOf(0.0) }

    // Get property for the first bill (assuming all bills are for same property)
    val firstBill = unpaidBills.firstOrNull()
    val property by viewModel.getPropertyById(firstBill?.propertyId ?: -1L).collectAsState(initial = null)
    val tenants by viewModel.getTenantsOfProperty(property?.propertyId ?: -1L).collectAsState(initial = emptyList())

    // Calculate total owed and format bills summary
    LaunchedEffect(unpaidBills, property, tenant, tenants) {
        if (unpaidBills.isNotEmpty() && property != null && tenant != null && tenants.isNotEmpty()) {
            val prop = property
            val ten = tenant

            subjectLineText = "Payment Reminder: ${prop!!.name} - ${ten!!.fullName}"

            var total = 0.0
            val billsText = StringBuilder()
            billsText.append("Outstanding Bills:\n\n")

            unpaidBills.forEachIndexed { index, bill ->
                val tenantShare = bill.amountDue / tenants.size

                //get tenant's bill record to find out how much they've already paid
                val tenantBill = viewModel.getTenantBill(tenantId, bill.billId).first()
                val amountAlreadyPaid = tenantBill?.amountPaid ?: 0.0
                val remainingAmount = tenantShare - amountAlreadyPaid

                total += remainingAmount

                billsText.append("${index + 1}. Bill #${bill.billCompanyId}\n")
                billsText.append("   Due Date: ${getDate(bill.dueDate, "dd/MM/yyyy")}\n")
                if (amountAlreadyPaid > 0) {
                    billsText.append("   Your Share: £${"%.2f".format(tenantShare)}\n")
                    billsText.append("   Already Paid: £${"%.2f".format(amountAlreadyPaid)}\n")
                    billsText.append("   Remaining: £${"%.2f".format(remainingAmount)}\n\n")
                } else {
                    billsText.append("   Your Share: £${"%.2f".format(tenantShare)}\n\n")
                }
            }

            billsText.append("Total Amount Due: £${"%.2f".format(total)}")
            billsSummaryText = billsText.toString()
            totalOwed = total
        }
    }

    val user by viewModel.user.collectAsState(initial = User(userId = 0, contactText = "", paymentText = "", emailText = ""))
    var contactText by remember(user) { mutableStateOf(user.contactText) }
    var paymentText by remember(user) { mutableStateOf(user.paymentText) }
    var extraNotesText by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFE8EBF4))
    ) {
        MenuHeader("Payment Reminder - Multiple Bills")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(text = "Tenant", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = tenant?.fullName ?: "",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 5.dp)
                    )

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
                        text = "Bills Summary",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    Text(
                        text = billsSummaryText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF5F5F5), RoundedCornerShape(5.dp))
                            .padding(10.dp),
                        fontSize = 14.sp
                    )

                    Text(
                        text = "How to pay",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )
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
                        Button(
                            onClick = { navController.popBackStack() },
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
                                imageVector = Icons.Filled.Cancel,
                                contentDescription = "Cancel",
                                tint = Color.White
                            )
                            Text(text = "Cancel", modifier = Modifier.padding(start = 4.dp))
                        }

                        Button(
                            onClick = {
                                val previewData = EmailPreviewData(
                                    subjectLine = subjectLineText,
                                    amountDue = totalOwed.toString(),
                                    dueDate = (unpaidBills.firstOrNull()?.dueDate ?: 0).toString(),
                                    paymentText = paymentText,
                                    contactText = contactText,
                                    extraNotes = billsSummaryText + "\n\n" + extraNotesText
                                )
                                viewModel.setEmailPreview(previewData)
                                navController.navigate("tenantUnpaidEmailReminderPreview/$tenantId")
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