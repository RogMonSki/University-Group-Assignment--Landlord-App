package com.mintakaaaa.teamproject.viewmodels

import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.asLiveData
import com.mintakaaaa.teamproject.data.AppDatabase
import com.mintakaaaa.teamproject.data.BillCompany
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import com.mintakaaaa.teamproject.data.Tenant
import com.mintakaaaa.teamproject.data.TenantBillCrossRef
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking

class LandlordViewModel(app: Application): AndroidViewModel(app) {
    private val propertyDao = AppDatabase.getDB(app.applicationContext).propertyDAO()
    private val billCompanyDao = AppDatabase.getDB(app.applicationContext).billCompanyDAO()
    private val tenantDao = AppDatabase.getDB(app.applicationContext).tenantDAO()
    private val tenantBillDao = AppDatabase.getDB(app.applicationContext).tenantBillDao()
    private val propertyBillDao = AppDatabase.getDB(app.applicationContext).propertyBillDao()

    private val _allProperties = propertyDao.getAllProperties()

    val allProperties: Flow<List<Property>> get() = _allProperties

    suspend fun updateProperty(property: Property) {
        propertyDao.updateOrInsertProperty(property)
    }

    suspend fun updateTenant(tenant: Tenant) {
        tenantDao.updateOrInsertTenant(tenant)
    }

    fun getBillCompaniesOfProperty(property: Property): Flow<List<BillCompany>> {
        return billCompanyDao.getBillCompaniesOfProperty(property.propertyId)
    }

    fun getPropertyBills(property: Property): Flow<List<PropertyBillCrossRef>> {
        return propertyBillDao.getPropertyBills(property.propertyId)
    }

    fun getBillsOfTenant(tenant: Tenant): Flow<List<TenantBillCrossRef>> {
        return tenantDao.getTenantBills(tenant.tenantId)
    }

    fun getBillsOfProperty(property: Property): Flow<List<TenantBillCrossRef>> {
        return tenantBillDao.getAllBillsOfProperty(property.propertyId)
    }

    fun getTenantsOfProperty(property: Property): Flow<List<Tenant>> {
        return tenantDao.getTenantsByPropertyId(property.propertyId)
    }

    suspend fun updateTenantBill(tenantBill: TenantBillCrossRef) {
        tenantDao.updateOrInsertTenantBill(tenantBill)
    }

    suspend fun updatePropertyBill(propertyBill: PropertyBillCrossRef) {
        propertyBillDao.updatePropertyBillCrossRef(propertyBill)
    }

    suspend fun addBillCompanyToProperty(property: Property, billCompany: BillCompany, amountOwed: Double = 0.0) {
        billCompanyDao.updateOrInsertBill(billCompany)
        propertyBillDao.addBillToProperty(property, billCompany, amountOwed)
    }

    suspend fun addTenantToProperty(property: Property, tenant: Tenant) {
        tenant.propertyId = property.propertyId
        tenantDao.updateOrInsertTenant(tenant)
        getPropertyBills(property).collect {
            for (bill in it) {
                tenantDao.updateOrInsertTenantBill(TenantBillCrossRef(bill.propertyBillId, tenant.tenantId, 0.0))
            }
        }
    }

    suspend fun deleteProperty(property: Property) {
        propertyDao.deleteProperty(property)
    }

    suspend fun deleteTenant(tenant: Tenant) {
        tenantDao.deleteTenant(tenant)
    }

    suspend fun deleteBillCompany(billCompany: BillCompany) {
        billCompanyDao.deleteBill(billCompany)
    }

    suspend fun removeBillFromProperty(property: Property, billCompany: BillCompany) {
        propertyBillDao.deleteBillFromProperty(property.propertyId, billCompany.billId)
    }
}