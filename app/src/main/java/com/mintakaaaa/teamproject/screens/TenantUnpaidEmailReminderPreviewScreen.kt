package com.mintakaaaa.teamproject.screens

import android.content.Intent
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun TenantUnpaidEmailReminderPreviewScreen(
    navController: NavHostController,
    viewModel: LandlordViewModel,
    tenantId: Long
) {
    val tenant by viewModel.getTenantById(tenantId).collectAsState(initial = null)
    val eData = viewModel.emailPreviewData

    val emailBody = """
  ${eData?.extraNotes ?: ""}

  Payment instructions:
  ${eData?.paymentText}

  Contact information:
  ${eData?.contactText}
  """.trimIndent()

    val context = LocalContext.current

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {

        MenuHeader("Bill Payment Request Preview")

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
                    Text(
                        text = "Subject line",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    Text(
                        text = eData?.subjectLine ?: "",
                        Modifier
                            .background(
                                color = Color(0xFFEAEAEA),
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(10.dp)
                    )

                    Text(
                        text = "Email body",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                    Text(
                        text = emailBody,
                        Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0xFFEAEAEA),
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(10.dp)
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
                                imageVector = Icons.Filled.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                            Text(text = "Back", modifier = Modifier.padding(start = 4.dp))
                        }

                        Button(
                            onClick = {
                                val emailIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "message/rfc822"
                                    putExtra(Intent.EXTRA_EMAIL, arrayOf(tenant?.email ?: ""))
                                    putExtra(Intent.EXTRA_SUBJECT, eData?.subjectLine ?: "")
                                    putExtra(Intent.EXTRA_TEXT, emailBody)
                                }
                                context.startActivity(
                                    Intent.createChooser(emailIntent, "Send email via...")
                                )
                                navController.popBackStack()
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
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = Color.White
                            )
                            Text(text = "Send", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
}