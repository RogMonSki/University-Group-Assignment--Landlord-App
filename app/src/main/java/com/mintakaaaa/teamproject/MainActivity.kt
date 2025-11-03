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
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    @SuppressLint("WrongThread")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "landlord-db"
        ).build()
        db.clearAllTables()
        val propertyDao = db.propertyDAO()
        val ourProperty = Property("123 Carrington Road", "The House")
        runBlocking {
            propertyDao.insertProperty(ourProperty)
        }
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