package com.mintakaaaa.teamproject.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.Repository
import com.mintakaaaa.teamproject.data.PropertyBill
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LandlordViewModel(private val repository: Repository): ViewModel() {

    val user = repository.getUser()
    val allProperties = repository.getAllProperties()
    val allPropertyBillCrossRefs: Flow<List<PropertyBill>> =
        repository.getAllPropertyBillCrossRefs()

    val allTenants = repository.getAllTenants()
    val allTenantBills: Flow<List<TenantBill>> = repository.getAllTenantBills()

    val allBillCompanies: Flow<List<Bill>> = repository.getAllBillCompanies()

    //    USERS----------------------------------------------------------
    // We have no method to insert users... this is intentional!! If the app has only one
    // user then there should be no method to do this

    fun addUser(user: User) = viewModelScope.launch { repository.addUser(user) }
    fun updateUser(user: User) = viewModelScope.launch { repository.updateUser(user) }
    fun updateContactText(id: Long, newText: String) = viewModelScope.launch { repository.updateContactText(id, newText) }
    fun updatePaymentText(id: Long, newText: String) = viewModelScope.launch { repository.updatePaymentText(id, newText) }
    //    ----------------------------------------------------------

    //    PROPERTIES----------------------------------------------------------
    fun getPropertyById(id: Long): Flow<Property> =
        repository.getPropertyById(id)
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
    fun insertCrossRef(crossRef: PropertyBill) { // TODO: this would be addBillToProperty(), where you have Property object, and Bill
        viewModelScope.launch {
            repository.insertCrossRef(crossRef)
        }
    }

    fun updateCrossRef(crossRef: PropertyBill) {
        viewModelScope.launch {
            repository.updateCrossRef(crossRef)
        }
    }

    fun removeBillFromProperty(property: Property, billCompany: Bill) {
        viewModelScope.launch {
            repository.deleteBillFromProperty(property.id, billCompany.id)
        }
    }

//    fun getPropertyBills(propertyId: Long): Flow<List<PropertyBill>> =
//        repository.getPropertyBills(propertyId)

    fun getPropertyBills(propertyId: Long): Flow<List<Bill>> =
        repository.getPropertyBills(propertyId)

    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBill>> =
        repository.getPropertyBillCrossRef(propertyId, billId)

    fun addBillToProperty(property: Property, billCompany: Bill) {
        viewModelScope.launch {
            repository.addBillToProperty(property, billCompany)
        }
    }
    //    ----------------------------------------------------------

    //    TENANTS----------------------------------------------------------
    fun getTenantsOfProperty(propertyId: Long): Flow<List<Tenant>> =
        repository.getTenantsOfProperty(propertyId)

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

    fun getBillsOfTenant(tenant: Tenant): Flow<List<TenantBill>> =
        repository.getTenantBills(tenant.id)

    //    ----------------------------------------------------------


    //    BILL COMPANY----------------------------------------------------------
    fun getBillCompaniesByType(billType: String): Flow<List<Bill>> =
        repository.getBillCompaniesByType(billType)

    fun getBillCompaniesByName(billName: String): Flow<List<Bill>> =
        repository.getBillCompaniesByName(billName)

    fun getBillById(billId: Long): Flow<Bill> =
        repository.getBillById(billId)

    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<Bill>> =
        repository.getBillCompaniesOfProperty(propertyId)

    fun insertBill(billCompany: Bill) {
        viewModelScope.launch { repository.insertBill(billCompany) }
    }

    fun updateBill(billCompany: Bill) {
        viewModelScope.launch { repository.updateBill(billCompany) }
    }

    fun deleteBill(billCompany: Bill) {
        viewModelScope.launch { repository.deleteBill(billCompany) }
    }

    fun updateOrInsertBill(billCompany: Bill) {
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


    var emailPreviewData by mutableStateOf<EmailPreviewData?>(null)
        private set
    fun setEmailPreview(data: EmailPreviewData) { emailPreviewData = data }
    fun clearEmailPreview() { emailPreviewData = null }
}

data class EmailPreviewData(
    val subjectLine: String,
    val amountDue: Double,
    val dueDate: Long,
    val paymentText: String,
    val contactText: String,
    val extraNotes: String
)

class LandlordViewModelFactory(private val repository: Repository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LandlordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LandlordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

