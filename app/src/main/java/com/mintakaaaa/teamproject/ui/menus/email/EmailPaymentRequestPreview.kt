package com.mintakaaaa.teamproject.ui.menus.email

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mintakaaaa.teamproject.ui.components.MenuHeader
import com.mintakaaaa.teamproject.ui.components.NavBar

@Preview
@Composable
fun EmailPaymentRequestPreview(
    // pass in payment request params from the form menu...
    subjectLine: String = "test subject line",
    amountDue: String = "18.40",
    dueDate: String = "14/12/34", // TODO: figure out how the calendar select stuff would be...
    paymentText: String = "test payment text\naaaaa jkjfkjkdj\nanedkd al1234 42",
    contactText: String = "test contact text\n103942 2402\n103943204920",
    extraNotesText: String = "test extra notes sfkjofksj ejksljskjlks jelksjlekj lkejlkja"
//    extraNotesText: String = ""
) {
    var checked by remember { mutableStateOf(false) } // fix later

    val emailBody = """
Amount due: $amountDue
        
Due date: $dueDate
        
Payment instructions:
$paymentText
        
Contact information:
$contactText
${if (!extraNotesText.isEmpty()) "\nFurther information:\n$extraNotesText" else ""}
""".trimIndent()

    Column(Modifier.fillMaxSize().background(Color(0xFFE8EBF4))) {

        MenuHeader("Bill Payment Request")

        Column(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth().padding(10.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    Text(text = "Subject line", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 5.dp))
                    Text(text = subjectLine, Modifier.background(color = Color(0xFFEAEAEA), shape = RoundedCornerShape(5.dp)).padding(10.dp))

                    Text(text = "Email body", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                    Text(text = emailBody, Modifier.fillMaxWidth().background(color = Color(0xFFEAEAEA), shape = RoundedCornerShape(5.dp)).padding(10.dp))

                    Text(text = "Recipients", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))

                    // for each tenant of this property, make new recipient row...
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { checked = it }
                        )
                        Text(text = "John Doe")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { checked = it }
                        )
                        Text(text = "John Doe")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.padding(top = 4.dp).weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                            Text(text = "Back", modifier = Modifier.padding(start = 4.dp))
                        }
                        // TODO: onclick send to preview menu with all form inputs...
                        Button(onClick = { /*TODO*/ }, shape = RoundedCornerShape(5.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF193371),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier.padding(top = 4.dp).weight(1f)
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
        NavBar()
    }
}