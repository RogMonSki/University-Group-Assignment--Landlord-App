package com.mintakaaaa.teamproject.viewmodels

import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.mintakaaaa.teamproject.GeolocationManager
import com.mintakaaaa.teamproject.Repository
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.dto.EmailPreviewData
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class LandlordViewModel(private val repository: Repository): ViewModel() {

    var user = repository.getUser()
    var allProperties = repository.getAllProperties()
    var allBills = repository.getAllBills()

    var allTenants = repository.getAllTenants()
    var allTenantBills: Flow<List<TenantBill>> = repository.getAllTenantBills()

    var allBillCompanies: Flow<List<BillCompany>> = repository.getAllBillCompanies()

    var spendingBySupplier = repository.getSpendingBySupplier()
    var owedProperties = repository.getOwedByProperty()
    var paymentCollection = repository.getPaymentCollection()
    var unpaidTenants = repository.getUnpaidTenants()
    var cashFlow = repository.getCashFlow()

    fun refreshAllData() { // used for hot reload of db when importing a backup - dont need restart!
        viewModelScope.launch {
            user = repository.getUser()
            allProperties = repository.getAllProperties()
            allBills = repository.getAllBills()
            allTenants= repository.getAllTenants()
            allTenantBills = repository.getAllTenantBills()
            allBillCompanies = repository.getAllBillCompanies()
            spendingBySupplier = repository.getSpendingBySupplier()
            owedProperties = repository.getOwedByProperty()
            paymentCollection = repository.getPaymentCollection()
            unpaidTenants = repository.getUnpaidTenants()
            cashFlow = repository.getCashFlow()
        }
    }

    //    EMAIL----------------------------------------------------------
    var emailPreviewData by mutableStateOf<EmailPreviewData?>(null)
        private set
    fun setEmailPreview(data: EmailPreviewData) { emailPreviewData = data }
    fun clearEmailPreview() { emailPreviewData = null }

    //    USERS----------------------------------------------------------
    // We have no method to insert users... this is intentional!! If the app has only one
    // user then there should be no method to do this

    fun updateUser(user: User) = viewModelScope.launch { repository.updateUser(user) }
    fun updateContactText(id: Long, newText: String) = viewModelScope.launch { repository.updateContactText(id, newText) }
    fun updatePaymentText(id: Long, newText: String) = viewModelScope.launch { repository.updatePaymentText(id, newText) }


    fun setAutoBackupEnabled(id: Long, enabled: Boolean) =
        viewModelScope.launch { repository.setAutoBackupEnabled(id, enabled) }
    fun updateAutoBackupTime(id: Long, autoBackupHour: Int, autoBackupMinute: Int) =
        viewModelScope.launch { repository.updateAutoBackupTime(id, autoBackupHour, autoBackupMinute) }
    fun updateAutoBackupFrequency(id: Long, frequency: String) =
        viewModelScope.launch { repository.updateAutoBackupFrequency(id, frequency) }

    //    ----------------------------------------------------------

    //    PROPERTIES----------------------------------------------------------
    fun getPropertyById(id: Long): Flow<Property?> =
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

    fun sortPropertiesByAmountDue(ascending: Boolean = false) = repository.sortPropertiesByAmountDue(ascending)

    fun sortPropertiesByTenants(ascending: Boolean = false) = repository.sortPropertiesByTenants(ascending)

    fun sortPropertiesByDistance(currentLocation: Location?, geolocationManager: GeolocationManager, sortingAscended: Boolean = false, timeout: Long = 5000): Flow<List<Property>> {
        return allProperties.map {
            // Use map first so that the suspend fun can be used rather than forcing a runBlocking
            var sorted = it.sortedBy {
                runBlocking {
                    withTimeoutOrNull(timeout) {
                        //val address = geolocationManager.getLatLngFromAddress(it.address)
                        //val address = geolocationManager.getAddressFromName(it.address)
                        if ((it.longitude == 0.0 && it.latitude == 0.0) || currentLocation == null) {
                            Float.POSITIVE_INFINITY
                        } else {
                            val results: FloatArray = floatArrayOf(0.0f)
                            Location.distanceBetween(
                                currentLocation!!.latitude,
                                currentLocation!!.longitude,
                                it.latitude,
                                it.longitude,
                                results
                            )
                            results[0]
                        }
                    }
                }
            }
            if (!sortingAscended) {
                sorted = sorted.reversed()
            }
            sorted
        }
    }

    fun searchPropertiesByAddressOrName(term: String) = repository.searchPropertiesByNameOrAddress(term)
    //    ----------------------------------------------------------

    // PROPERTY BILLS----------------------------------------------------------
    fun insertBill(bill: Bill) = viewModelScope.launch{ repository.insertBill(bill) }

    suspend fun insertBillId(bill: Bill):Long{
        val id = viewModelScope.async{ return@async repository.insertBill(bill) }
        return id.await()
    }
    fun insertBillTenant(bill: Bill, tenants: List<Tenant>){
        viewModelScope.launch {
            val billId = repository.insertBill(bill)
            repository.addTenantBills(billId,tenants)
        }
    }

    fun updateBill(bill: Bill) { viewModelScope.launch { repository.updateBill(bill) } }
    fun deleteBill(bill: Bill) { viewModelScope.launch { repository.deleteBill(bill) } }

    fun setBillIssued(billId: Long, issued: Boolean) { viewModelScope.launch { repository.setBillIssued(billId, issued) }}

    fun getBillById(billId: Long) : Flow<Bill?> = repository.getBillById(billId)

    fun getOverdueBillCount(): Int = repository.getOverdueBillCount()
    fun getBill(propertyId: Long, billCompanyId: Long) = repository.getBill(propertyId, billCompanyId)
    fun archiveBill(bill: Bill){
        viewModelScope.launch {
            repository.updateBill(bill.copy(continued = true))
        }
    }
    fun landlordPaid(bill: Bill, paid: Boolean){
        viewModelScope.launch {
            repository.updateBill(bill.copy(landlordPaid = paid))
        }
    }
    fun getPropertyBills(propertyId: Long): Flow<List<Bill>> =
        repository.getPropertyBills(propertyId)

    fun getTenantUnpaidBills(tenantId: Long): Flow<List<Bill>> =
        repository.getTenantUnpaidBills(tenantId)

    fun updateBillAmountPaid(billId: Long, amountPaid: Double) {
        viewModelScope.launch {
            repository.updateBillAmountPaid(billId, amountPaid)
        }
    }

//    fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double) {
//        viewModelScope.launch {
//            repository.addBillToProperty(property, billCompany, amountOwed, dueDate)
//        }
//    }

//    fun haveTenantsPayedBill(bill: Bill): Flow<Double> {
//        return repository.tenantsPayedBill(bill.billId).map {
//            it.all {
//                it.hasPayed
//            }
//        }
//    }
    fun getTenantBill(tenantId: Long,billId: Long) = repository.getTenantBill(tenantId,billId)

    suspend fun addTenantBills(billId: Long,tenants: List<Tenant>) = repository.addTenantBills(billId,tenants)

    suspend fun insertTenantBill(tenantBill: TenantBill) =repository.insertTenantBill(tenantBill)
    suspend fun updateTenantBill(tenantBill: TenantBill) = repository.updateTenantBill(tenantBill)

    fun setTenantBillAmountPaid(tenantId : Long, billId: Long, tenantAmountPaid: Double, tenantShare: Double) {
        viewModelScope.launch {
            repository.updateTenantPayment(tenantId, billId, tenantAmountPaid, tenantShare)
        }
    }

    fun toggleTenantsBillPaid(billId: Long, billPaid: Boolean, amountDue: Double, numberOfTenants: Int) {
        viewModelScope.launch {
            repository.updateTenantPayment(billId, billPaid, amountDue, numberOfTenants)
        }
    }

    // Low tolerance as floating-point comparison should always allow a small amount of tolerance
    fun searchBillsByAmountDue(amountDue: Double, tolerance: Double = 0.0001) = repository.searchBillsByAmountDue(amountDue, tolerance)
    fun sortBillsByAmountDue(ascending: Boolean = false) = repository.sortBillsByAmountDue(ascending)
    fun sortBillsByDueDate(ascending: Boolean) = repository.sortBillsByDueDate(ascending)
    //    ----------------------------------------------------------

    //    TENANTS----------------------------------------------------------
    fun getTenantsOfProperty(propertyId: Long): Flow<List<Tenant>> =
        repository.getTenantsOfProperty(propertyId)

    fun getTenantById(tenantId: Long): Flow<Tenant?> =
        repository.getTenantById(tenantId)

    fun insertTenant(tenant: Tenant, propertyId: Long) {
        viewModelScope.launch { repository.insertTenant(tenant, propertyId) }
    }

    fun updateTenant(tenant: Tenant) {
        viewModelScope.launch { repository.updateTenant(tenant) }
    }

    fun deleteTenant(tenant: Tenant) {
        viewModelScope.launch { repository.deleteTenant(tenant) }
    }

    fun getTenantsWhichHavePayed(hasPayed: Boolean) = repository.getTenantsWhichHavePayed(hasPayed)

    fun searchTenantsByName(name: String) = repository.searchTenantsByName(name)
    fun searchTenantsByEmail(email: String) = repository.searchTenantsByEmail(email)
    //    ----------------------------------------------------------

    //    TENANT BILLS----------------------------------------------------------
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBill>> =
        repository.getAllBillsOfProperty(propertyId)

    fun getBillsOfTenant(tenant: Tenant): Flow<List<TenantBill>> =
        repository.getTenantBills(tenant.tenantId)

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

    fun getPropertySuppliers(property: Property): Flow<List<BillCompany>> {
        val ids = if (property.supplierIds.isNotEmpty()) {
            property.supplierIds.split(",").mapNotNull { it.toLongOrNull() }
        } else {
            emptyList()
        }
        return if (ids.isNotEmpty()) {
            repository.getBillCompaniesByIds(ids)
        } else {
            flowOf(emptyList())
        }
    }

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

    fun sortBillCompaniesByAmountDue(ascending: Boolean = false) = repository.sortBillCompaniesByAmountDue(ascending)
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

