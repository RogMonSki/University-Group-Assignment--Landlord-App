package com.mintakaaaa.teamproject

import androidx.room.Transaction
import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.dao.BillDAO
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.dao.UserDAO
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// would make separate repositories for different things like payment, users, etc.
// for now just chucking everything in one
class Repository(
    private var userDao: UserDAO,
    private var tenantDao: TenantDAO,
    private var tenantBillDao: TenantBillDAO,
    private var propertyDao: PropertyDAO,
    private var billDao: BillDAO,
    private var billCompanyDao: BillCompanyDAO
) {

    fun getUser(): Flow<User> = userDao.getUser()
    fun getAllProperties(): Flow<List<Property>> = propertyDao.getAllProperties()
    fun getAllBills(): Flow<List<Bill>> = billDao.getBills()

    fun getAllTenants(): Flow<List<Tenant>> = tenantDao.getAllTenants()
    fun getAllTenantBills(): Flow<List<TenantBill>> = tenantBillDao.getAllTenantBills()
    fun getAllBillCompanies(): Flow<List<BillCompany>> = billCompanyDao.getAllBillCompanies()

    fun updateDAOSFromDb(db: AppDatabase) { // needed for hotreload of DB after importing a backup
        userDao = db.userDAO()
        tenantDao = db.tenantDAO()
        tenantBillDao = db.tenantBillDAO()
        propertyDao = db.propertyDAO()
        billDao = db.billDAO()
        billCompanyDao = db.billCompanyDAO()
    }

    //    USERS----------------------------------------------------------
    suspend fun addUser(user: User) {
        userDao.addUser(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    suspend fun updateContactText(id: Long, newText: String) {
        userDao.updateContactText(id, newText)
    }
    suspend fun updatePaymentText(id: Long, newText: String) {
        userDao.updatePaymentText(id, newText)
    }

    suspend fun updateAutoBackupTime(id: Long, autoBackupHour: Int, autoBackupMinute: Int) {
        userDao.updateAutoBackupTime(id, autoBackupHour, autoBackupMinute)
    }

    suspend fun setAutoBackupEnabled(id: Long, enabled: Boolean) {
        userDao.setAutoBackupEnabled(id, enabled)
    }

    suspend fun updateAutoBackupFrequency(id: Long, frequency: String) {
        userDao.updateAutoBackupFrequency(id, frequency)
    }
    //    ----------------------------------------------------------

    //    PROPERTIES----------------------------------------------------------
    suspend fun insertProperty(property: Property): Long = propertyDao.insertProperty(property)
    suspend fun updateProperty(property: Property): Int = propertyDao.updateProperty(property)
    suspend fun updateOrInsertProperty(property: Property) = propertyDao.updateOrInsertProperty(property)
    suspend fun deleteProperty(property: Property) = propertyDao.deleteProperty(property)

    fun getPropertyById(propertyId: Long): Flow<Property?> = propertyDao.getPropertyById(propertyId)
    fun getPropertiesByName(propertyName: String): Flow<List<Property>> =
        propertyDao.getPropertiesByName(propertyName)

    fun getPropertiesByAddress(propertyAddress: String): Flow<List<Property>> =
        propertyDao.getPropertiesByAddress(propertyAddress)

    fun searchPropertiesByNameOrAddress(term: String) = propertyDao.searchPropertiesByAddressOrName(term)
    fun searchPropertiesByBillCompany(billCompany: BillCompany) = propertyDao.searchPropertiesByBillCompany(billCompany.billCompanyId)

    fun sortPropertiesByAmountDue(ascending: Boolean): Flow<List<Property>> {
        return if (ascending) {
            propertyDao.sortPropertiesByAmountDueAscending()
        } else {
            propertyDao.sortPropertiesByAmountDueDescending()
        }
    }

    fun sortPropertiesByTenants(ascending: Boolean): Flow<List<Property>> {
        return if (ascending) {
            propertyDao.sortPropertiesByTenantsAscending()
        } else {
            propertyDao.sortPropertiesByTenantsDescending()
        }
    }
    //    ----------------------------------------------------------

    //    PROPERTY BILLS----------------------------------------------------------
    suspend fun insertBill(bill: Bill): Long = billDao.insertBill(bill)
    suspend fun updateBill(bill: Bill): Int = billDao.updateBill(bill)
    suspend fun deleteBill(bill: Bill) = billDao.deleteBill(bill)
    fun getBillById(billId: Long) = billDao.getBillById(billId)
    fun getPropertyBills(propertyId: Long): Flow<List<Bill>> = billDao.getPropertyBills(propertyId)
    fun getSpendingBySupplier() = billDao.getSpendingBySupplier()
    fun getOwedByProperty() = billDao.getOwedByProperty()
    fun getPaymentCollection() = billDao.getPaymentCollection()
    fun getUnpaidTenants() = billDao.getUnpaidTenants()
    fun getCashFlow() = billDao.getCashFlow()
    fun getTenantUnpaidBills(tenantId: Long): Flow<List<Bill>> = billDao.getTenantUnpaidBills(tenantId)

    suspend fun setBillIssued(billId: Long, issued: Boolean) = billDao.setBillIssued(billId, issued)

    fun getBill(propertyId: Long, billCompanyId: Long) = billDao.getBill(propertyId, billCompanyId)
    suspend fun updateBillAmountPaid(billId: Long, amountPaid: Double) = billDao.updateBillAmountPaid(billId, amountPaid)
    suspend fun removeBillCompanyFromProperty(billCompanyId: Long, propertyId: Long) {
        billDao.deleteBillCompanyFromProperty(propertyId, billCompanyId)
    }

    fun getBillsByProperty(propertyId: Long): Flow<List<Bill>> = billDao.getPropertyBills(propertyId)

    suspend fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double, dueDate: Long) = billDao.addBillToProperty(property, billCompany, amountOwed, dueDate)

    suspend fun addTenantBills(billId: Long,tenants: List<Tenant>) = tenantBillDao.addTenantBills(billId,tenants)
    fun searchBillsByAmountDue(amountDue: Double, tolerance: Double) = billDao.searchBillsByAmountDue(amountDue, tolerance)
    fun sortBillsByAmountDue(ascending: Boolean): Flow<List<Bill>> {
        return if (ascending) {
            billDao.sortBillsByAmountDueAscending()
        }
        else {
            billDao.sortBillsByAmountDueDescending()
        }
    }
    fun sortBillsByDueDate(ascending: Boolean): Flow<List<Bill>> {
        return if (ascending) {
            billDao.sortBillsByDueDateAscending()
        } else {
            billDao.sortBillsByDueDateDescending()
        }
    }

    suspend fun getBillAmountPaid(billId: Long): Double { return billDao.getBillAmountPaid(billId) }

    //    TENANTS----------------------------------------------------------
    fun getTenantsByPropertyId(propertyId: Long): Flow<List<Tenant>> =
        tenantDao.getTenantsByPropertyId(propertyId)

    fun getTenantById(tenantId: Long): Flow<Tenant?> =
        tenantDao.getTenantById(tenantId)


    @Transaction
    suspend fun insertTenant(tenant: Tenant, propertyId: Long) {
        val tenantId = tenantDao.insertTenant(tenant)

        // create empty tenant-bill objects so that the NEW tenant can contribute to OLD bills
        val bills = billDao.getPropertyBills(propertyId).first()
        bills.forEach { bill ->
            val tenantBill = TenantBill(tenantId, bill.billId)
            tenantBillDao.insertTenantBill(tenantBill)
        }
    }

    suspend fun updateTenant(tenant: Tenant) = tenantDao.updateTenant(tenant)
    suspend fun updateOrInsertTenant(tenant: Tenant) = tenantDao.updateOrInsertTenant(tenant)
    suspend fun deleteTenant(tenant: Tenant) = tenantDao.deleteTenant(tenant)

    fun getTenantsOfProperty(propertyId: Long) : Flow<List<Tenant>> =
        tenantDao.getTenantsOfProperty(propertyId)

    fun searchTenantsByName(name: String) = tenantDao.searchTenantsByName(name)
    fun searchTenantsByEmail(email: String) = tenantDao.searchTenantsByEmail(email)

    // TenantBillCrossRef
    fun getTenantBills(tenantId: Long): Flow<List<TenantBill>> =
        tenantDao.getTenantBills(tenantId)

    suspend fun insertTenantBill(tenantBill: TenantBill) =
        tenantBillDao.insertTenantBill(tenantBill)

    suspend fun updateTenantBill(tenantBill: TenantBill) =
        tenantBillDao.updateTenantBill(tenantBill)

    suspend fun setTenantPayedBill(tenantId: Long, billId: Long, hasPayed: Boolean) =
        tenantBillDao.setTenantPayedBill(tenantId, billId, hasPayed)
    suspend fun setTenantBillAmountPaid(tenantId: Long, billId: Long, tenantAmountPaid: Double) =
        tenantBillDao.setTenantBillAmountPaid(tenantId, billId, tenantAmountPaid)

    suspend fun getTotalPaidForBill(billId: Long) : Double =
        tenantBillDao.getTotalPaidForBill(billId)

    suspend fun setTenantsAmountPaid(tenantBillId: Long, amountPaid: Double) =
        tenantBillDao.setTenantsAmountPaid(tenantBillId, amountPaid)

    // this method is for the number entry fields in bill details
    @Transaction
    suspend fun updateTenantPayment(tenantId: Long, billId: Long,
                                    tenantAmountPaid: Double, tenantShare: Double) {
        setTenantBillAmountPaid(tenantId, billId, tenantAmountPaid)
        // if they paid more or equal to their share, they paid the bill
        setTenantPayedBill(tenantId, billId, tenantAmountPaid >= tenantShare)

        val totalPaid = getTotalPaidForBill(billId)
        updateBillAmountPaid(billId, totalPaid)
    }

    // this method is for the toggle on bill card
    @Transaction
    suspend fun updateTenantPayment(billId: Long, billPaid: Boolean, amountDue: Double, numberOfTenants: Int) {
        tenantBillDao.updateAllAmountsForBill(billId, if (billPaid) amountDue/numberOfTenants else 0.0)
        tenantBillDao.updateAllPayedForBill(billId, billPaid)
        billDao.updateBillAmountPaid(billId, if (billPaid) amountDue else 0.0)
    }

    suspend fun getTenantBillsByBillId(billId: Long): List<TenantBill> {
        return tenantsPayedBill(billId).first()
    }

    fun tenantsPayedBill(billId: Long): Flow<List<TenantBill>> =
        tenantBillDao.tenantsPayedBill(billId)
    suspend fun updateOrInsertTenantBill(tenantBill: TenantBill) =
        tenantDao.updateOrInsertTenantBill(tenantBill)

    fun getTenantsWhichHavePayed(havePayed: Boolean) = tenantDao.getTenantsWhichHavePayed(havePayed)

    //    ----------------------------------------------------------

    //    TENANT BILLS----------------------------------------------------------
//    suspend fun insertTenantBill(bill: TenantBill) : Long = tenantBillDao.insertTenantBill(bill)
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBill>> =
        tenantBillDao.getAllBillsOfProperty(propertyId)
    fun getTenantBill(tenantId: Long, billId: Long): Flow<TenantBill?> =
        tenantBillDao.getTenantBill(tenantId,billId)
    //----------------------------------------------------------

    //    BILL COMPANY----------------------------------------------------------
    suspend fun insertBillCompany(billCompany: BillCompany): Long = billCompanyDao.insertBill(billCompany)
    suspend fun updateBillCompany(billCompany: BillCompany): Int = billCompanyDao.updateBill(billCompany)
    suspend fun deleteBillCompany(billCompany: BillCompany) = billCompanyDao.deleteBill(billCompany)
    suspend fun updateOrInsertBill(billCompany: BillCompany) = billCompanyDao.updateOrInsertBill(billCompany)

    fun getBillCompaniesByType(billType: String): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesByType(billType)
    fun getBillCompaniesByName(billName: String): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesByName(billName)
    fun getBillCompanyById(billId: Long): Flow<BillCompany?> =
        billCompanyDao.getBillCompanyById(billId)
    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesOfProperty(propertyId)

    fun getBillCompaniesByIds(billCompanyIds: List<Long>): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesByIds(billCompanyIds)

    fun sortBillCompaniesByAmountDue(ascending: Boolean): Flow<List<BillCompany>> {
        return if (ascending) {
            billCompanyDao.sortBillCompaniesByAmountDueAscending()
        }
        else {
            billCompanyDao.sortBillCompaniesByAmountDueDescending()
        }
    }
    //----------------------------------------------------------

    //    BILL----------------------------------------------------------

    fun getOverdueBillCount(): Int = billDao.getOverdueBillCount()
    //----------------------------------------------------------
}