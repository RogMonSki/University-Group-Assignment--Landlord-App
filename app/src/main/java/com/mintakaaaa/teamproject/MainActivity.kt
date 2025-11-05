package com.mintakaaaa.teamproject

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Room
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.Bill
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.ui.theme.TeamProjectTheme
import com.mintakaaaa.teamproject.viewmodels.BillViewModel
import com.mintakaaaa.teamproject.viewmodels.PropertyViewModel
import com.mintakaaaa.teamproject.viewmodels.TenantViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeamProjectTheme {
                val propertyViewModel: PropertyViewModel = viewModel()
                val billViewModel: BillViewModel = viewModel()
                val tenantViewModel: TenantViewModel = viewModel()
                // The viewModels observe the lifecycle, so that they can
                // automatically save changes to the DB onPause
                lifecycle.addObserver(propertyViewModel)
                lifecycle.addObserver(billViewModel)
                lifecycle.addObserver(tenantViewModel)
                // KEEP THESE AS VAL!!!!
                // these are _references_ to the underlying data of the viewModels - they are val
                // so that the references are not overwritten - if they are, (i.e. list.distinct())
                // then it will seem like duplicates have been removed but they will remain in the
                // underlying data of the viewModels (so keep them as val :3)
                val allProperties = propertyViewModel.allProperties
                val allBills = billViewModel.allBills
                val allTenants = tenantViewModel.allTenants
                // Slightly boilerplate to add new elements to the lists - there might be a better way??
                allProperties.add(remember {mutableStateOf( Property("123 Mordor Road"))})
                allBills.add(remember {mutableStateOf( Bill("Gas", "Sauron Gas"))})
                // Do not that just because elements are in the list does not mean that they are in the DB!!!
                // This can cause an exception if you try to add bills which do not exist in the DB to a property
                // To be on the safe side, update() every time you add (or remove) elements from these lists
                //  N.B. the DB is clever enough to cascade deletions so that non-existent bills
                //  won't be referenced in junction tables
                runBlocking {
                    propertyViewModel.updateProperties()
                    billViewModel.updateBills()
                }
                Log.d("DEBUG", allBills.size.toString())
                val scope = rememberCoroutineScope()
                for (property in allProperties) {
                    // Normally, this would be ran from scope.launch (i.e. from the onClick of a button)
                    // but for DB initialization, this is fine (because it will be ran once and only once)
                    runBlocking{
                        propertyViewModel.addBillsToProperty(property, allBills.map { it.value })
                        // This is required after changing the bills which belong to certain properties
                        // otherwise, the local cache held by billViewModel will be invalid and
                        // the changes will not display (in future, maybe have a viewModel for both
                        // bills and properties so that this is done automatically...?)
                        billViewModel.updateBillProperties()
                    }
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    for (property in allProperties) {
                        for (bill in billViewModel.getBillsOfProperty(property)) {
                            Greeting(
                                name = property.value.address + " " + bill.value.billName,
                                modifier = Modifier.padding(innerPadding)
                            )
                            // We can easily change attributes of the bills (or properties)
                            // in a simple way
                            bill.value = Bill(bill.value.billType, "Different name!", bill.value.billId)
                            // N.B. that we have to reassign here as recomposition is only
                            // done on the setting of bill.value (in other words, not the attributes
                            // of bill.value)
                        }
                    }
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