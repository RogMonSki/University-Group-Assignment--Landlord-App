package com.mintakaaaa.teamproject.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.Repository
import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import com.mintakaaaa.teamproject.data.TenantBillCrossRef
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LandlordViewModel(private val repository: Repository): ViewModel() {

    val user = repository.getUser()
    val allProperties = repository.getAllProperties()
    val allPropertyBillCrossRefs: Flow<List<PropertyBillCrossRef>> =
        repository.getAllPropertyBillCrossRefs()

    val allTenants = repository.getAllTenants()
    val allTenantBills: Flow<List<TenantBillCrossRef>> = repository.getAllTenantBills()

    val allBillCompanies: Flow<List<BillCompany>> = repository.getAllBillCompanies()

    //    USERS----------------------------------------------------------
    // We have no method to insert users... this is intentional!! If the app has only one
    // user then there should be no method to do this

    fun addUser(user: User) = viewModelScope.launch { repository.addUser(user) }
    fun updateUser(user: User) = viewModelScope.launch { repository.updateUser(user) }
    fun updateContactText(id: Long, newText: String) = viewModelScope.launch { repository.updateContactText(id, newText) }
    fun updatePaymentText(id: Long, newText: String) = viewModelScope.launch { repository.updatePaymentText(id, newText) }
    //    ----------------------------------------------------------

    //    PROPERTIES----------------------------------------------------------
    fun getPropertiesByName(name: String): Flow<List<Property>> =
        repository.getPropertiesByName(name)

    fun getPropertiesByAddress(address: String): Flow<List<Property>> =
        repository.getPropertiesByAddress(address)

    fun insertProperty(property: Property) =
        viewModelScope.launch { repository.insertProperty(property) }

    fun updateProperty(property: Property) =
        viewModelScope.launch { repository.updateProperty(property) }

    fun deleteProperty(property: Property) =
        viewModelScope.launch { repository.deleteProperty(property) }
    //    ----------------------------------------------------------

    // PROPERTY BILLS----------------------------------------------------------
    fun insertCrossRef(crossRef: PropertyBillCrossRef) { // TODO: this would be addBillToProperty(), where you have Property object, and Bill
        viewModelScope.launch {
            repository.insertCrossRef(crossRef)
        }
    }

    fun updateCrossRef(crossRef: PropertyBillCrossRef) {
        viewModelScope.launch {
            repository.updateCrossRef(crossRef)
        }
    }

    fun removeBillFromProperty(property: Property, billCompany: BillCompany) {
        viewModelScope.launch {
            repository.deleteBillFromProperty(property.propertyId, billCompany.billId)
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
    fun getTenantsOfProperty(property: Property): Flow<List<Tenant>> =
        repository.getTenantsByPropertyId(property.propertyId)

    fun insertTenant(tenant: Tenant) {
        viewModelScope.launch { repository.insertTenant(tenant) }
    }

    fun updateTenant(tenant: Tenant) {
        viewModelScope.launch { repository.updateTenant(tenant) }
    }

    fun deleteTenant(tenant: Tenant) {
        viewModelScope.launch { repository.deleteTenant(tenant) }
    }
    //    ----------------------------------------------------------

    //    TENANT BILLS----------------------------------------------------------
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBillCrossRef>> =
        repository.getAllBillsOfProperty(propertyId)

    fun getBillsOfTenant(tenant: Tenant): Flow<List<TenantBillCrossRef>> =
        repository.getTenantBills(tenant.tenantId)

    //    ----------------------------------------------------------


    //    BILL COMPANY----------------------------------------------------------
    fun getBillCompaniesByType(billType: String): Flow<List<BillCompany>> =
        repository.getBillCompaniesByType(billType)

    fun getBillCompaniesByName(billName: String): Flow<List<BillCompany>> =
        repository.getBillCompaniesByName(billName)

    fun getBillCompanyById(billId: Long): Flow<BillCompany> =
        repository.getBillCompanyById(billId)

    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<BillCompany>> =
        repository.getBillCompaniesOfProperty(propertyId)

    fun insertBill(billCompany: BillCompany) {
        viewModelScope.launch { repository.insertBill(billCompany) }
    }

    fun updateBill(billCompany: BillCompany) {
        viewModelScope.launch { repository.updateBill(billCompany) }
    }

    fun deleteBill(billCompany: BillCompany) {
        viewModelScope.launch { repository.deleteBill(billCompany) }
    }

    fun updateOrInsertBill(billCompany: BillCompany) {
        viewModelScope.launch { repository.updateOrInsertBill(billCompany) }
    }
    //    ----------------------------------------------------------

    // these DAO calls would be in a repository in a method labeled with a @Transaction tag
//    suspend fun addBillCompanyToProperty(property: Property, billCompany: BillCompany, amountOwed: Double = 0.0) {
//        billCompanyDao.updateOrInsertBill(billCompany) // TODO: shouldn't use update or insert, just insert since we are adding a bill
//        propertyBillDao.addBillToProperty(property, billCompany, amountOwed)
//    }

//    same for this one...
//    suspend fun addTenantToProperty(property: Property, tenant: Tenant) {
//        tenant.propertyId = property.propertyId
//        tenantDao.updateOrInsertTenant(tenant)
//        getPropertyBills(property).collect {
//            for (bill in it) {
//                tenantDao.updateOrInsertTenantBill(TenantBillCrossRef(bill.propertyBillId, tenant.tenantId, 0.0))
//            }
//        }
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

