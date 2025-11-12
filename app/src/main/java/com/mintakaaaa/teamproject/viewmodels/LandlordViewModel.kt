package com.mintakaaaa.teamproject.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.Repository
import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LandlordViewModel(private val repository: Repository): ViewModel() {

    val allUsers = repository.getAllUsers()
    val allProperties = repository.getAllProperties()
    val allPropertyBillCrossRefs: Flow<List<PropertyBillCrossRef>> = repository.getAllCrossRefs()

    val allTenants = repository.getAllTenants()

    //    USERS----------------------------------------------------------
    // We have no method to insert users... this is intentional!! If the app has only one
    // user then there should be no method to do this

    fun updateUser(user: User) = viewModelScope.launch { repository.updateUser(user) }
    //    ----------------------------------------------------------

    //    PROPERTIES----------------------------------------------------------
    fun getPropertiesByName(name: String): Flow<List<Property>> = repository.getPropertiesByName(name)
    fun getPropertiesByAddress(address: String): Flow<List<Property>> = repository.getPropertiesByAddress(address)

    fun insertProperty(property: Property) = viewModelScope.launch { repository.insertProperty(property) }
    fun updateProperty(property: Property) = viewModelScope.launch { repository.updateProperty(property) }
    fun deleteProperty(property: Property) = viewModelScope.launch { repository.deleteProperty(property) }
    //    ----------------------------------------------------------

    // PROPERTY BILLS----------------------------------------------------------
    fun insertCrossRef(crossRef: PropertyBillCrossRef) { // TODO: this would be addBillToProperty(), where you have Property object, and Bill
        viewModelScope.launch {
            repository.insertCrossRef(crossRef) }
    }
    fun updateCrossRef(crossRef: PropertyBillCrossRef) {
        viewModelScope.launch {
            repository.updateCrossRef(crossRef)
        }
    }
    fun deleteBillFromProperty(propertyId: Long, billId: Long) {
        viewModelScope.launch {
            repository.deleteBillFromProperty(propertyId, billId)
        }
    }

    fun getPropertyBills(propertyId: Long): Flow<List<PropertyBillCrossRef>> =
        repository.getPropertyBills(propertyId)
    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBillCrossRef>> =
        repository.getPropertyBillCrossRef(propertyId, billId)
    fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double) {
        viewModelScope.launch {
            repository.addBillToProperty(property, billCompany, amountOwed)
        }
    }
    //    ----------------------------------------------------------

    //    TENANTS----------------------------------------------------------
    fun getTenantsByPropertyId(propertyId: Long): Flow<List<Tenant>> = repository.getTenantsByPropertyId(propertyId)

    fun insertTenant(tenant: Tenant) { viewModelScope.launch { repository.insertTenant(tenant) } }
    fun updateTenant(tenant: Tenant) { viewModelScope.launch { repository.updateTenant(tenant) } }
    fun deleteTenant(tenant: Tenant) { viewModelScope.launch { repository.deleteTenant(tenant) } }
}

class LandlordViewModelFactory(private val repository: Repository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LandlordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LandlordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}








//    suspend fun updateProperty(property: Property) {
//        propertyDao.updateOrInsertProperty(property)
//    }
//
//    suspend fun updateTenant(tenant: Tenant) {
//        tenantDao.updateOrInsertTenant(tenant)
//    }
//
//    fun getBillCompaniesOfProperty(property: Property): Flow<List<BillCompany>> {
//        return billCompanyDao.getBillCompaniesOfProperty(property.propertyId)
//    }
//
//    fun getPropertyBills(property: Property): Flow<List<PropertyBillCrossRef>> {
//        return propertyBillDao.getPropertyBills(property.propertyId)
//    }
//
//    fun getBillsOfTenant(tenant: Tenant): Flow<List<TenantBillCrossRef>> {
//        return tenantDao.getTenantBills(tenant.tenantId)
//    }
//
//    fun getBillsOfProperty(property: Property): Flow<List<TenantBillCrossRef>> {
//        return tenantBillDao.getAllBillsOfProperty(property.propertyId)
//    }
//
//    fun getTenantsOfProperty(property: Property): Flow<List<Tenant>> {
//        return tenantDao.getTenantsByPropertyId(property.propertyId)
//    }
//
//    suspend fun updateTenantBill(tenantBill: TenantBillCrossRef) {
//        tenantDao.updateOrInsertTenantBill(tenantBill)
//    }
//
//    suspend fun updatePropertyBill(propertyBill: PropertyBillCrossRef) {
//        propertyBillDao.updatePropertyBillCrossRef(propertyBill)
//    }
//
//    suspend fun addBillCompanyToProperty(property: Property, billCompany: BillCompany, amountOwed: Double = 0.0) {
//        billCompanyDao.updateOrInsertBill(billCompany)
//        propertyBillDao.addBillToProperty(property, billCompany, amountOwed)
//    }
//
//    suspend fun addTenantToProperty(property: Property, tenant: Tenant) {
//        tenant.propertyId = property.propertyId
//        tenantDao.updateOrInsertTenant(tenant)
//        getPropertyBills(property).collect {
//            for (bill in it) {
//                tenantDao.updateOrInsertTenantBill(TenantBillCrossRef(bill.propertyBillId, tenant.tenantId, 0.0))
//            }
//        }
//    }
//
//    suspend fun deleteProperty(property: Property) {
//        propertyDao.deleteProperty(property)
//    }
//
//    suspend fun deleteTenant(tenant: Tenant) {
//        tenantDao.deleteTenant(tenant)
//    }
//
//    suspend fun deleteBillCompany(billCompany: BillCompany) {
//        billCompanyDao.deleteBill(billCompany)
//    }
//
//    suspend fun removeBillFromProperty(property: Property, billCompany: BillCompany) {
//        propertyBillDao.deleteBillFromProperty(property.propertyId, billCompany.billId)
//    }

