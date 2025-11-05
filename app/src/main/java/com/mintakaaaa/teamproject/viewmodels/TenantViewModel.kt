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
import com.mintakaaaa.teamproject.data.Tenant
import kotlinx.coroutines.runBlocking

class TenantViewModel(app: Application): AndroidViewModel(app), LifecycleEventObserver {
    private val tenantDao = AppDatabase.getDB(app.applicationContext).tenantDAO()
    val allTenants: SnapshotStateList<MutableState<Tenant>> = runBlocking{ tenantDao.getAllTenants().map { mutableStateOf(it) } }.toMutableStateList()

    suspend fun updateTenants() {
        for (tenant in allTenants) {
            tenantDao.updateTenant(tenant.value)
        }
    }

    suspend fun deleteTenant(tenant: MutableState<Tenant>) {
        allTenants.remove(tenant)
        tenantDao.deleteTenant(tenant.value)
    }

    fun getTenantsOfProperty(property: Property): List<MutableState<Tenant>> {
        return allTenants.filter { it.value.propertyId == property.propertyId }
    }

    override fun onStateChanged(
        source: LifecycleOwner,
        event: Lifecycle.Event
    ) {
        if (event == Lifecycle.Event.ON_PAUSE) {
            Log.d("DEBUG", "Updating tenants...")
            runBlocking{ updateTenants() }
        }
    }
}