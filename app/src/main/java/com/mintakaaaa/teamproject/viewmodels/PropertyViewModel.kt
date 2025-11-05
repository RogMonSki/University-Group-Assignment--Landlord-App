package com.mintakaaaa.teamproject.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.Bill
import com.mintakaaaa.teamproject.data.BillDAO
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.data.PropertyDAO
import com.mintakaaaa.teamproject.data.TenantDAO
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class PropertyViewModel(app: Application): AndroidViewModel(app), LifecycleEventObserver {
    private val propertyDao = AppDatabase.getDB(app.applicationContext).propertyDAO()
    // Here we have an array of all properties
    // If the array itself changes (i.e. grows or shrinks), then parts of the u.i. will change - hence, SnapshotStateList
    // but also, if any values of the array change, then parts of the u.i. will change too - so the elements are
    // MutableState
    val allProperties: SnapshotStateList<MutableState<Property>> = runBlocking{ propertyDao.getAllProperties().map { mutableStateOf(it) } }.toMutableStateList()

    suspend fun updateProperties() {
        for (property in allProperties) {
            propertyDao.updateOrInsertProperty(property.value)
        }
    }

    // Must be MutableState so that it can be found in the array
    suspend fun deleteProperty(property: MutableState<Property>) {
        allProperties.remove(property)
        propertyDao.deleteProperty(property.value)
    }

    suspend fun deleteBillFromProperty(property: MutableState<Property>, bill: Bill) {
        propertyDao.deleteBillFromProperty(property.value.propertyId, bill.billId)
    }

    suspend fun addBillToProperty(property: MutableState<Property>, bill: Bill) {
        propertyDao.addBillToProperty(property.value, bill)
    }

    suspend fun addBillsToProperty(property: MutableState<Property>, bills: List<Bill>) {
        propertyDao.addBillsToProperty(property.value, bills.toList())
    }

    override fun onStateChanged(
        source: LifecycleOwner,
        event: Lifecycle.Event
    ) {
        if (event == Lifecycle.Event.ON_PAUSE) {
            Log.d("DEBUG", "Updating properties...")
            runBlocking{ updateProperties() }
        }
    }
}