package com.mintakaaaa.teamproject.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mintakaaaa.teamproject.R
import com.mintakaaaa.teamproject.data.model.Property
import coil.compose.AsyncImage
import com.google.android.gms.maps.model.LatLng


@Composable
fun PropertyCard(
    property: Property,
    actionNeeded: Boolean,
    expanded: Boolean = false,
    tenantCount: Int = 0,
    supplierCount: Int = 0,
    outstandingBalance: Double = 0.0,
    overdueBillsCount: Int = 0,
    distanceToUser: String? = null,
    addressMistmatch: Boolean = false,
    address1: String = "",
    address2: String = "",
    onToggleExpand: () -> Unit = {},
    onClick: () -> Unit = {},
    onLoad: () -> Unit = {},
    onAddress1Click: () -> Unit = {},
    onAddress2Click: () -> Unit = {}
    // would pass in the property object with all its data into this function and access data from inside
    // for now im just making it all the same...
    // other params also will need changing like action needed...
) {
    val enabledButtonColours = listOf(Color(0xFF193371), Color.White)

    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier
        .fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(8.dp)) {
            Column(modifier = Modifier.weight(0.5f).padding(end = 10.dp)) {
                /*
                Show the selected property image if one exists in the database
                Fall back to the default house image if no image was selected
                */
                if (property.propertyImageUri != null &&
                    property.propertyImageUri!!.isNotEmpty()) {
                    AsyncImage(
                        model = property.propertyImageUri,
                        contentDescription = "Property",
                        modifier = Modifier.clip(RoundedCornerShape(5.dp))
                    )
                } else {
                    // Fallback to default image if no image selected
                    Image(
                        painter = painterResource(id = R.drawable.house),
                        contentDescription = "Property",
                        modifier = Modifier.clip(RoundedCornerShape(5.dp))
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                if (addressMistmatch) {
                    Text(text = "Address/co-ordinate mismatch detected. Please select the correct address:",
                        color = Color(0xFFE42222))

                    Row( ){
                        Button(
                            onClick = {
                                onAddress1Click()
                            },
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = enabledButtonColours[0],
                                contentColor = enabledButtonColours[1]
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Text(address1)
                        }

                        Button(
                            onClick = {
                                onAddress2Click()
                            },
                            shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = enabledButtonColours[0],
                                contentColor = enabledButtonColours[1]
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Text(address2)
                        }
                    }
                }
                Text(text = buildString {
                    if (property.name.isNotEmpty() == true) {
                        append(property.name)
                        append(", ")
                    }
                    append(property?.address ?: "Loading...")
                })
                if (actionNeeded) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .background(
                                color = Color(0x34FF3131),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 1.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "a",
                            tint = Color(0xFFE42222),
                            modifier = Modifier
                                .size(25.dp)
                                .align(Alignment.CenterVertically)
                                .padding(end = 4.dp)
                        )
                        Text(
                            text = if (overdueBillsCount == 1) "1 BILL OVERDUE" else "$overdueBillsCount BILLS OVERDUE",
                            fontSize = 14.sp
                        )
                    }
                }
                else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Expand",
                            tint = Color(0xFF5BD65B),
                            modifier = Modifier
                                .size(25.dp)
                                .align(Alignment.CenterVertically)
                                .padding(end = 4.dp)
                        )
                        Text(text= "No action needed", fontSize = 14.sp)
                    }
                }
            }
            Column {
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else
                        Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = Color.Black,
                    modifier = Modifier.clickable { onToggleExpand() }
                )
            }
        }

        if (expanded) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF6F6F6))
                    .padding(8.dp)) {
                Row{
                    Text(text = "Distance to you", fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text(text = distanceToUser ?: "Unknown", fontSize = 14.sp)
                }
                Row{
                    Text(text = "Tenants", fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text(text = "$tenantCount", fontSize = 14.sp)
                }
                Row{
                    Text(text = "Utility Suppliers", fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text(text = "$supplierCount", fontSize = 14.sp)
                }
                Row{
                    Text(text = "Outstanding Balance", fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text(text = "£${"%.2f".format(outstandingBalance)}", fontSize = 14.sp)
                }
                /*Row{
                    Text(text = "Overdue Bills", fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Text(text = "$overdueBillsCount", fontSize = 14.sp)
                }*/

            }
        }
        onLoad()
    }
}

