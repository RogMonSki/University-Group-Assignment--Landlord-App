package com.mintakaaaa.teamproject

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.withTransaction
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.BillCompany
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeamProjectTheme {
                val landlordViewModel: LandlordViewModel = viewModel()
                val appDb = AppDatabase.getDB(applicationContext)
                val scope = rememberCoroutineScope()
                val allProperties by landlordViewModel.allProperties.collectAsState(listOf())
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    for (property in allProperties) {
                        for (bill in landlordViewModel.getBillCompaniesOfProperty(property).collectAsState(listOf()).value) {
                            Button(onClick = {
                                Log.d("DEBUG", "Button Clicked!")
                                scope.launch {
                                    // N.B. only update with NEW objects!!!!
                                    // otherwise, the Flow<> will not notice the DB change (since the object will remain the same)
                                    // and compose will not trigger re-composition!!
                                    landlordViewModel.updateProperty(
                                        Property(
                                            property.address + "a",
                                            property.name,
                                            property.propertyId
                                        )
                                    )
                                }
                            }) {
                                Greeting(
                                    greeting = property.address + bill.billName,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(greeting: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $greeting!",
        modifier = modifier
    )
}