package com.mintakaaaa.teamproject

import com.mintakaaaa.teamproject.data.PropertyBill
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.dao.BillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyBillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.dao.UserDAO
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow

// would make separate repositories for different things like payment, users, etc.
// for now just chucking everything in one
class Repository(
    private val userDao: UserDAO,
    private val tenantDao: TenantDAO,
    private val tenantBillDao: TenantBillDAO,
    private val propertyDao: PropertyDAO,
    private val propertyBillDao: PropertyBillDAO,
    private val billDao: BillDAO
) {

    fun getUser(): Flow<User> = userDao.getUser()
    fun getAllProperties(): Flow<List<Property>> = propertyDao.getAllProperties()
    fun getAllPropertyBillCrossRefs(): Flow<List<PropertyBill>> = propertyBillDao.getPropertyBillCrossRefs()

    fun getAllTenants(): Flow<List<Tenant>> = tenantDao.getAllTenants()
    fun getAllTenantBills(): Flow<List<TenantBill>> = tenantBillDao.getAllTenantBills()
    fun getAllBillCompanies(): Flow<List<Bill>> = billDao.getAllBillCompanies()

    //    USERS----------------------------------------------------------
    suspend fun addUser(user: User) {
        userDao.addUser(user)
        // supabaseClient.insertUser(user) example of where API calls go... TODO much later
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
    //    ----------------------------------------------------------

    //    PROPERTIES----------------------------------------------------------
    suspend fun insertProperty(property: Property): Long = propertyDao.insertProperty(property)
    suspend fun updateProperty(property: Property): Int = propertyDao.updateProperty(property)
    suspend fun updateOrInsertProperty(property: Property) = propertyDao.updateOrInsertProperty(property)
    suspend fun deleteProperty(property: Property) = propertyDao.deleteProperty(property)

    fun getPropertyById(propertyId: Long): Flow<Property> = propertyDao.getPropertyById(propertyId)
    fun getPropertiesByName(propertyName: String): Flow<List<Property>> =
        propertyDao.getPropertiesByName(propertyName)

    fun getPropertiesByAddress(propertyAddress: String): Flow<List<Property>> =
        propertyDao.getPropertiesByAddress(propertyAddress)
    //    ----------------------------------------------------------

    //    PROPERTY BILLS----------------------------------------------------------
    suspend fun insertCrossRef(crossRef: PropertyBill): Long = propertyBillDao.insertPropertyBillCrossRef(crossRef)
    suspend fun updateCrossRef(crossRef: PropertyBill): Int = propertyBillDao.updatePropertyBillCrossRef(crossRef)
    suspend fun deleteBillFromProperty(propertyId: Long, billId: Long) = propertyBillDao.deleteBillFromProperty(propertyId, billId)

//    fun getPropertyBills(propertyId: Long): Flow<List<PropertyBill>> = propertyBillDao.getPropertyBills(propertyId)
    fun getPropertyBills(propertyId: Long): Flow<List<Bill>> = billDao.getPropertyBills(propertyId)

    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBill>> = propertyBillDao.getPropertyBillCrossRef(propertyId, billId)

    suspend fun addBillToProperty(property: Property, billCompany: Bill) = propertyBillDao.addBillToProperty(property, billCompany)

    //    TENANTS----------------------------------------------------------
    fun getTenantsByPropertyId(propertyId: Long): Flow<List<Tenant>> =
        tenantDao.getTenantsByPropertyId(propertyId)

    fun getTenantById(tenantId: Long): Flow<Tenant> =
        tenantDao.getTenantById(tenantId)

    suspend fun insertTenant(tenant: Tenant) = tenantDao.insertTenant(tenant)
    suspend fun updateTenant(tenant: Tenant) = tenantDao.updateTenant(tenant)
    suspend fun updateOrInsertTenant(tenant: Tenant) = tenantDao.updateOrInsertTenant(tenant)
    suspend fun deleteTenant(tenant: Tenant) = tenantDao.deleteTenant(tenant)

    // TenantBillCrossRef
    fun getTenantBills(tenantId: Long): Flow<List<TenantBill>> =
        tenantDao.getTenantBills(tenantId)

    suspend fun insertTenantBill(tenantBill: TenantBill) =
        tenantDao.insertTenantBill(tenantBill)

    suspend fun updateTenantBill(tenantBill: TenantBill) =
        tenantDao.updateTenantBill(tenantBill)

    suspend fun updateOrInsertTenantBill(tenantBill: TenantBill) =
        tenantDao.updateOrInsertTenantBill(tenantBill)
    //    ----------------------------------------------------------

    //    TENANT BILLS----------------------------------------------------------
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBill>> =
        tenantBillDao.getAllBillsOfProperty(propertyId)
    //----------------------------------------------------------

    //    BILL COMPANY----------------------------------------------------------
    suspend fun insertBill(billCompany: Bill): Long = billDao.insertBill(billCompany)
    suspend fun updateBill(billCompany: Bill): Int = billDao.updateBill(billCompany)
    suspend fun deleteBill(billCompany: Bill) = billDao.deleteBill(billCompany)
    suspend fun updateOrInsertBill(billCompany: Bill) = billDao.updateOrInsertBill(billCompany)

    fun getBillCompaniesByType(billType: String): Flow<List<Bill>> =
        billDao.getBillCompaniesByType(billType)
    fun getBillCompaniesByName(billName: String): Flow<List<Bill>> =
        billDao.getBillCompaniesByName(billName)
    fun getBillById(billId: Long): Flow<Bill> =
        billDao.getBillById(billId)
    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<Bill>> =
        billDao.getBillCompaniesOfProperty(propertyId)
    //----------------------------------------------------------
}