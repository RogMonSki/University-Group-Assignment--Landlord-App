package com.mintakaaaa.teamproject.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.Repository
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

class LandlordViewModel(private val repository: Repository): ViewModel() {

    val user = repository.getUser()
    val allProperties = repository.getAllProperties()
    val allBillCrossRefs: Flow<List<Bill>> =
        repository.getAllBills()

    val allTenants = repository.getAllTenants()
    val allTenantBills: Flow<List<TenantBill>> = repository.getAllTenantBills()

    val allBillCompanies: Flow<List<BillCompany>> = repository.getAllBillCompanies()

    //    USERS----------------------------------------------------------
    // We have no method to insert users... this is intentional!! If the app has only one
    // user then there should be no method to do this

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

    fun<T: Comparable<T>> sortPropertiesBy(key: (Property) -> T): Flow<List<Property>> {
        return allProperties.map {
            it.sortedBy(key)
        }
    }

    fun searchPropertiesBy(key: (Property) -> Boolean): Flow<List<Property>> {
        return allProperties.map {
            it.filter(key)
        }
    }

    // Why these and not SQL LIKE queries??
    // For one, these are more efficient... using these will mean only one SQL query rather than two
    // For another, they are more controllable - case and whitespace can be controlled dynamically
    // on the fly, in a less hacky way than it could be with SQL queries
    fun searchPropertiesByAddress(address: String) = searchPropertiesBy { it.address.lowercase().trim().startsWith(address.lowercase().trim()) }
    fun searchPropertiesByName(name: String) = searchPropertiesBy { it.name.lowercase().trim().startsWith(name.lowercase().trim()) }
    //    ----------------------------------------------------------

    // PROPERTY BILLS----------------------------------------------------------
    fun insertBill(bill: Bill) { viewModelScope.launch { repository.insertBill(bill) } }
    fun updateBill(bill: Bill) { viewModelScope.launch { repository.updateBill(bill) } }
    fun deleteBill(bill: Bill) { viewModelScope.launch { repository.deleteBill(bill) } }

    fun getBillById(billId: Long) : Flow<Bill> = repository.getBillById(billId)

    fun getPropertyBills(propertyId: Long): Flow<List<Bill>> =
        repository.getPropertyBills(propertyId)

//    fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double) {
//        viewModelScope.launch {
//            repository.addBillToProperty(property, billCompany, amountOwed, dueDate)
//        }
//    }

    fun haveTenantsPayedBill(bill: Bill): Flow<Boolean> {
        return repository.tenantsPayedBill(bill.billId).map {
            it.all {
                it.hasPayed
            }
        }
    }

    fun setTenantsPayedBill(bill: Bill, hasPayed: Boolean) {
        viewModelScope.launch {
            repository.tenantsPayedBill(bill.billId).collect {
                it.forEach {
                    val newTenantBill = TenantBill(it.propertyBillId, it.tenantId, hasPayed)
                    repository.updateTenantBill(newTenantBill)
                }
            }
        }
    }

    fun<T: Comparable<T>> sortBillsBy(key: (Bill) -> T): Flow<List<Bill>> {
        return allBillCrossRefs.map {
            it.sortedBy(key)
        }
    }

    fun searchBillsBy(key: (Bill) -> Boolean): Flow<List<Bill>> {
        return allBillCrossRefs.map {
            it.sortedBy(key)
        }
    }

    // Low tolerance as floating-point comparison should always allow a small amount of tolerance
    fun searchBillsByAmountDue(amountDue: Double, allowedTolerance: Double = 0.01) = searchBillsBy { (it.amountDue - amountDue).absoluteValue <= allowedTolerance }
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

    fun getTenantById(id: Long): Flow<Tenant> {
        return repository.getTenantById(id)
    }

    fun<T: Comparable<T>> sortTenantsBy(key: (Tenant) -> T): Flow<List<Tenant>> {
        return allTenants.map {
            it.sortedBy(key)
        }
    }

    fun searchTenantsBy(key: (Tenant) -> Boolean): Flow<List<Tenant>> {
        return allTenants.map {
            it.sortedBy(key)
        }
    }

    fun searchTenantsByName(name: String): Flow<List<Tenant>> = searchTenantsBy { it.fullName.lowercase().trim().contains(name.lowercase().trim()) }
    //    ----------------------------------------------------------

    //    TENANT BILLS----------------------------------------------------------
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBill>> =
        repository.getAllBillsOfProperty(propertyId)

    fun getBillsOfTenant(tenant: Tenant): Flow<List<TenantBill>> =
        repository.getTenantBills(tenant.tenantId)

    fun<T: Comparable<T>> sortTenantBillsBy(key: (TenantBill) -> T): Flow<List<TenantBill>> {
        return allTenantBills.map {
            it.sortedBy(key)
        }
    }

    fun searchTenantBillsBy(key: (TenantBill) -> Boolean): Flow<List<TenantBill>> {
        return allTenantBills.map {
            it.sortedBy(key)
        }
    }

    //    ----------------------------------------------------------


    //    BILL COMPANY----------------------------------------------------------
    fun getBillCompaniesByType(billType: String): Flow<List<BillCompany>> =
        repository.getBillCompaniesByType(billType)

    fun getBillCompaniesByName(billName: String): Flow<List<BillCompany>> =
        repository.getBillCompaniesByName(billName)

    fun getBillCompanyById(billId: Long): Flow<BillCompany?> =
        repository.getBillCompanyById(billId)

    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<BillCompany>> =
        repository.getBillCompaniesOfProperty(propertyId)

    fun insertBillCompany(billCompany: BillCompany) {
        viewModelScope.launch { repository.insertBillCompany(billCompany) }
    }

    fun updateBillCompany(billCompany: BillCompany) {
        viewModelScope.launch { repository.updateBillCompany(billCompany) }
    }

    fun deleteBillCompany(billCompany: BillCompany) {
        viewModelScope.launch { repository.deleteBillCompany(billCompany) }
    }

    fun updateOrInsertBillCompany(billCompany: BillCompany) {
        viewModelScope.launch { repository.updateOrInsertBill(billCompany) }
    }

    fun<T: Comparable<T>> sortBillCompanyBy(key: (BillCompany) -> T): Flow<List<BillCompany>> {
        return allBillCompanies.map {
            it.sortedBy(key)
        }
    }

    fun searchBillCompanyBy(key: (BillCompany) -> Boolean): Flow<List<BillCompany>> {
        return allBillCompanies.map {
            it.sortedBy(key)
        }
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

