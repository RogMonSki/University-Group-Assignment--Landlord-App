package com.mintakaaaa.teamproject.screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.data.dto.EmailPreviewData
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.helper.EmailScreenType
import com.mintakaaaa.teamproject.helper.formatDate
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel


@Composable
fun BillEmailPreviewScreen(
    navController: NavHostController,
    viewModel: LandlordViewModel,
    billId: Long,
    propertyId: Long,
    screenType: EmailScreenType
) {
    val tenants by viewModel.getTenantsOfProperty(propertyId).collectAsState(initial = emptyList())

    val eData = viewModel.emailPreviewData

    val tenantCheckedStates = remember {
        mutableStateMapOf<Long, Boolean>().apply {
            tenants.forEach { this[it.tenantId] = false }
        }
    }
    val emailBody = when (screenType) {
        EmailScreenType.ISSUE_BILL ->
            """
            Dear tenant,

            This is a message letting you know the bill displayed in the subject of this email has been issued to you.
            Please see bill details and payment instructions below.

            Amount due: £${eData?.amountDue}
                    
            Due date: ${eData?.dueDate}
                    
            Payment instructions:
            ${eData?.paymentText}
                    
            Contact information:
            ${eData?.contactText}
            ${if (eData?.extraNotes != "") "\nFurther information:\n${eData?.extraNotes}" else ""}
            """.trimIndent()
        EmailScreenType.REMINDER ->
            """
            Dear tenant,

            This is a friendly reminder to send payment for the bill displayed in the subject of this email.
            Please see bill details and payment instructions below.

            Amount due: £${eData?.amountDue}
                    
            Due date: ${eData?.dueDate}
                    
            Payment instructions:
            ${eData?.paymentText}
                    
            Contact information:
            ${eData?.contactText}
            ${if (eData?.extraNotes != "") "\nFurther information:\n${eData?.extraNotes}" else ""}
            """.trimIndent()
    }

    val screenTitle = when (screenType) {
        EmailScreenType.ISSUE_BILL -> "Bill Issue Email"
        EmailScreenType.REMINDER -> "Bill Payment Request"
    }

    val context = LocalContext.current

    Column(Modifier
        .fillMaxSize()
        .background(Color(0xFFE8EBF4))) {

        MenuHeader(screenTitle)

        Column(modifier = Modifier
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
                    Text(text = "Subject line", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 5.dp))
                    Text(text = eData?.subjectLine ?: "", Modifier
                        .background(color = Color(0xFFEAEAEA), shape = RoundedCornerShape(5.dp))
                        .padding(10.dp))

                    Text(text = "Email body", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                    Text(text = emailBody, Modifier
                        .fillMaxWidth()
                        .background(color = Color(0xFFEAEAEA), shape = RoundedCornerShape(5.dp))
                        .padding(10.dp))

                    Text(text = "Recipients", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))

                    tenants.forEach { tenant ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = tenantCheckedStates[tenant.tenantId] ?: false,
                                onCheckedChange = { tenantCheckedStates[tenant.tenantId] = it }
                            )
                            Text(tenant.fullName)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = {
                            viewModel.clearEmailPreview()
                            navController.popBackStack()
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
                                imageVector = Icons.Filled.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                            Text(text = "Back", modifier = Modifier.padding(start = 4.dp))
                        }

                        Button(onClick = {
                            val recipientEmails = tenants // find selected tenant emails
                                .filter { tenantCheckedStates[it.tenantId] == true }
                                .map { it.email }
                                .toTypedArray()

                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = "mailto:".toUri()
                                putExtra(Intent.EXTRA_EMAIL, recipientEmails)
                                putExtra(Intent.EXTRA_SUBJECT, eData?.subjectLine)
                                putExtra(Intent.EXTRA_TEXT, emailBody)
                            }

                            // launch if there is email app
                            if (intent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(intent)
                            }
                            else {
                                Toast.makeText(context, "No email apps installed on device",
                                    Toast.LENGTH_LONG).show()
                            }

                            if (screenType == EmailScreenType.ISSUE_BILL) {
                                viewModel.setBillIssued(billId, true)
                            }
                            viewModel.clearEmailPreview() //clear email preview and navigate
                            navController.navigate("bills") { popUpTo(0) { inclusive = true } }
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
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White
                            )
                            Text(text =
                                when (screenType) {
                                    EmailScreenType.ISSUE_BILL -> "Issue bill"
                                    EmailScreenType.REMINDER -> "Send reminder"
                            }, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
}