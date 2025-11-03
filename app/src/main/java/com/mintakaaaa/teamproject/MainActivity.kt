package com.mintakaaaa.teamproject

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Room
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.Bill
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import com.mintakaaaa.teamproject.viewmodels.PropertyViewModel
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    @SuppressLint("WrongThread")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "landlord-db"
        ).allowMainThreadQueries().build()
        val propertyDao = db.propertyDAO()
        val billDao = db.billDAO()
        val tenantDao = db.tenantDAO()
        var ourProperty = Property("123 Carrington Road", "The House")
        var ourBill = Bill("Gas", "British Gas")
        val propertyViewModel = PropertyViewModel(propertyDao, billDao, tenantDao)
        val test: List<Bill>
        propertyViewModel.addProperty(ourProperty)
        enableEdgeToEdge()
        setContent {
            TeamProjectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TeamProjectTheme {
        Greeting("Android")
    }
}