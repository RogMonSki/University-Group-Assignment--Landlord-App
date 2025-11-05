package com.mintakaaaa.teamproject.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.Bill
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import kotlinx.coroutines.runBlocking

class BillViewModel(app: Application): AndroidViewModel(app), LifecycleEventObserver {
    private val billDao = AppDatabase.getDB(app.applicationContext).billDAO()

    // Local cache of the bills of each property (so that a DB call is not required every time
    // we want to get the bills of a property)
    private var propertyBills: MutableList<PropertyBillCrossRef> = runBlocking { billDao.getPropertyBillCrossRefs().toMutableList() }

    val allBills: SnapshotStateList<MutableState<Bill>> = runBlocking{ billDao.getAllBills().map { mutableStateOf(it) } }.toMutableStateList()

    suspend fun updateBills() {
        for (bill in allBills) {
            billDao.updateOrInsertBill(bill.value)
        }
    }

    suspend fun updateBillProperties() {
        propertyBills = billDao.getPropertyBillCrossRefs().toMutableList()
    }

    suspend fun deleteBill(bill: MutableState<Bill>) {
        allBills.remove(bill)
        billDao.deleteBill(bill.value)
        propertyBills = runBlocking { billDao.getPropertyBillCrossRefs().toMutableList() }
    }

    fun getBillsOfProperty(property: MutableState<Property>): List<MutableState<Bill>> {
        val billsOfProperty = propertyBills.filter { it.propertyId == property.value.propertyId }.map { it.billId }
        return allBills.filter { billsOfProperty.contains(it.value.billId) }
    }

    override fun onStateChanged(
        source: LifecycleOwner,
        event: Lifecycle.Event
    ) {
        if (event == Lifecycle.Event.ON_PAUSE) {
            Log.d("DEBUG", "Updating bills...")
            runBlocking{ updateBills() }
        }
    }
}