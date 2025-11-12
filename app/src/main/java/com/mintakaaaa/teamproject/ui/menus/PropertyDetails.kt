package com.mintakaaaa.teamproject.ui.menus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mintakaaaa.teamproject.ui.components.BillCard
import com.mintakaaaa.teamproject.ui.components.NavBar
import com.mintakaaaa.teamproject.ui.components.TenantSmall

@Composable
fun PropertyDetails(
    // would pass in property object here... then populate with object fields...
) {
    Column(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFE8EBF4))) {

        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF122B68))) {
            Text(text = "Property Details", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp, horizontal = 10.dp))
        }

        Column(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                ),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Row {
                        Column {
                            Text(text = "Address", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Flat 31b, The Moor, S13AB")
                        }
                        Spacer(Modifier.weight(1f))
                        OutlinedIconButton(
                            onClick = { /**/ },
                            shape = RoundedCornerShape(5.dp),
                            border = BorderStroke(1.dp, Color.LightGray)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PinDrop,
                                contentDescription = "A",
                                tint = Color(0xFFFF5122)
                            )
                        }
                    }

                    Text(text = "Directions", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    Text(text = "Just around the corner from The Gym Group")

                    Text(text = "Utility Suppliers", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    Text(text = "Octopus, Yorkshire Water, Wifinity")

                    Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF193371),
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 10.dp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "A",
                            tint = Color.White
                        )
                        Text(text = "EDIT PROPERTY", modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }

            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Tenants (2)", color = Color(0xFF333333), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "A",
                        tint = Color.White
                    )
                    Text(text = "ADD TENANT", modifier = Modifier.padding(start = 4.dp))
                }

            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 3.dp
                )) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // for each tenant in property generate...
                    TenantSmall()
                    TenantSmall()
                }
            }

            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Bills", color = Color(0xFF333333), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF193371),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 10.dp
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add bill",
                        tint = Color.White
                    )
                    Text(text = "ADD BILL", modifier = Modifier.padding(start = 4.dp))
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(10.dp)) {
                // for every bill in property, generate...
                BillCard(3)
                BillCard(0)
            }
        }

        NavBar()
    }
}
