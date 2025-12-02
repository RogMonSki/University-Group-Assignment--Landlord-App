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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mintakaaaa.teamproject.components.BackupItemRow
import com.mintakaaaa.teamproject.data.cloud.BackupViewModel
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.getUserId
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel

@Composable
fun SettingsScreen(navController: NavHostController, viewModel: LandlordViewModel, backupViewModel: BackupViewModel) {
    val user by viewModel.user.collectAsState(initial = User(userId = 0, contactText = "", paymentText = "", emailText= ""))

    var contactText by remember(user) { mutableStateOf(user.contactText) }
    var paymentText by remember(user) { mutableStateOf(user.paymentText) }

    val backups by backupViewModel.backups.collectAsState()

    val triedFetch = remember { mutableStateOf(false) }

    val context = LocalContext.current
    val userId = getUserId(context)
    Log.d("BACKUP", userId)

    var showExportDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {
        MenuHeader("Settings")

        Column(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ) {
            Text(text = "Payment request fields", color = Color(0xFF333333), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp, top = 10.dp))
            Text(text = "Fill these in so that you don't have to type in your bank details and contact info for email payment requests!", color = Color(0xFF333333), fontSize = 15.sp, modifier = Modifier.padding(start = 10.dp, top = 10.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                ),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(text = "How to pay", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = paymentText,
                        onValueChange = { paymentText = it },
                        modifier = Modifier.fillMaxSize().padding(top = 5.dp),
                        placeholder = { Text("Payment information") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = false
                    )

                    // save text to db on click
                    Button(onClick = { viewModel.updatePaymentText(user.userId, paymentText) }, shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF193371),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 10.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Save",
                            tint = Color.White
                        )
                        Text(text = "Save", modifier = Modifier.padding(start = 4.dp))
                    }

                    Text(
                        text = "Contact",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 10.dp)
                    )

                    OutlinedTextField(
                        value = contactText,
                        onValueChange = { contactText = it },
                        modifier = Modifier.fillMaxSize().padding(top = 5.dp),
                        placeholder = { Text("Contact information") },
                        textStyle = TextStyle(fontSize = 16.sp),
                        singleLine = false
                    )

                    // save text to db on click
                    Button(onClick = { viewModel.updateContactText(user.userId, contactText) }, shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF193371),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 10.dp
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Save",
                            tint = Color.White
                        )
                        Text(text = "Save", modifier = Modifier.padding(start = 4.dp))
                    }

                }
            }

            Text(text = "Cloud database backup", color = Color(0xFF333333), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp, top = 10.dp))
            Text(text = "Back up and retrieve your portfolio database from the cloud", color = Color(0xFF333333), fontSize = 15.sp, modifier = Modifier.padding(start = 10.dp, top = 10.dp))

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                ),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = {
                            triedFetch.value = true
                            backupViewModel.loadUserBackups(userId)
                        }, shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = "Fetch",
                                tint = Color.White
                            )
                            Text(text = "Fetch Backups", modifier = Modifier.padding(start = 4.dp))
                        }
                        Button(onClick = { showExportDialog = true  }, shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Upload,
                                contentDescription = "Export",
                                tint = Color.White
                            )
                            Text(text = "Export Database", modifier = Modifier.padding(start = 4.dp))
                        }
                        if (showExportDialog) {
                            var title by remember { mutableStateOf("") }
                            var description by remember { mutableStateOf("") }

                            AlertDialog(
                                onDismissRequest = { showExportDialog = false },
                                title = { Text("Export Database") },
                                text = {
                                    Column {
                                        OutlinedTextField(
                                            value = title,
                                            onValueChange = { title = it },
                                            label = { Text("Version Title") },
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = description,
                                            onValueChange = { description = it },
                                            label = { Text("Description") },
                                            singleLine = false
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(onClick = {
                                        backupViewModel.uploadBackup("landlord-db", userId, title, description)
                                        showExportDialog = false
                                    }) {
                                        Text("Export")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showExportDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }

                    Column {
                        Text(text = "Backups", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        if (!triedFetch.value) {
                            Text("Try fetching backups")
                        }
                        else if (backups.isEmpty()) {
                            Text("No backups found.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                backups
                                    .sortedByDescending { it.createdAt } // latest first
                                    .forEach { backup ->
                                        BackupItemRow(
                                        backup = backup,
                                        onUse = { selected ->
                                            backupViewModel.restoreBackup(context, selected, viewModel)
                                        },
                                        onUpdate = { updated ->
                                            backupViewModel.updateBackupMetadata(updated)
                                        },
                                        onDelete = { id ->
                                            backupViewModel.deleteBackup(backup.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}