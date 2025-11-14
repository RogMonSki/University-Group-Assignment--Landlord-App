package com.mintakaaaa.teamproject

import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import com.mintakaaaa.teamproject.data.TenantBillCrossRef
import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.dao.PropertyBillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.dao.UserDAO
import com.mintakaaaa.teamproject.data.model.BillCompany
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
    private val billCompanyDao: BillCompanyDAO
) {

    fun getUser(): Flow<User> = userDao.getUser()
    fun getAllProperties(): Flow<List<Property>> = propertyDao.getAllProperties()
    fun getAllPropertyBillCrossRefs(): Flow<List<PropertyBillCrossRef>> = propertyBillDao.getPropertyBillCrossRefs()

    fun getAllTenants(): Flow<List<Tenant>> = tenantDao.getAllTenants()
    fun getAllTenantBills(): Flow<List<TenantBillCrossRef>> = tenantBillDao.getAllTenantBills()
    fun getAllBillCompanies(): Flow<List<BillCompany>> = billCompanyDao.getAllBillCompanies()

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
    suspend fun insertCrossRef(crossRef: PropertyBillCrossRef): Long = propertyBillDao.insertPropertyBillCrossRef(crossRef)
    suspend fun updateCrossRef(crossRef: PropertyBillCrossRef): Int = propertyBillDao.updatePropertyBillCrossRef(crossRef)
    suspend fun deleteBillFromProperty(propertyId: Long, billId: Long) = propertyBillDao.deleteBillFromProperty(propertyId, billId)

    fun getPropertyBills(propertyId: Long): Flow<List<PropertyBillCrossRef>> = propertyBillDao.getPropertyBills(propertyId)
    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBillCrossRef>> = propertyBillDao.getPropertyBillCrossRef(propertyId, billId)

    suspend fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double) = propertyBillDao.addBillToProperty(property, billCompany, amountOwed)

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
    fun getTenantBills(tenantId: Long): Flow<List<TenantBillCrossRef>> =
        tenantDao.getTenantBills(tenantId)

    suspend fun insertTenantBill(tenantBillCrossRef: TenantBillCrossRef) =
        tenantDao.insertTenantBill(tenantBillCrossRef)

    suspend fun updateTenantBill(tenantBillCrossRef: TenantBillCrossRef) =
        tenantDao.updateTenantBill(tenantBillCrossRef)

    suspend fun updateOrInsertTenantBill(tenantBillCrossRef: TenantBillCrossRef) =
        tenantDao.updateOrInsertTenantBill(tenantBillCrossRef)
    //    ----------------------------------------------------------

    //    TENANT BILLS----------------------------------------------------------
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBillCrossRef>> =
        tenantBillDao.getAllBillsOfProperty(propertyId)
    //----------------------------------------------------------

    //    BILL COMPANY----------------------------------------------------------
    suspend fun insertBill(billCompany: BillCompany): Long = billCompanyDao.insertBill(billCompany)
    suspend fun updateBill(billCompany: BillCompany): Int = billCompanyDao.updateBill(billCompany)
    suspend fun deleteBill(billCompany: BillCompany) = billCompanyDao.deleteBill(billCompany)
    suspend fun updateOrInsertBill(billCompany: BillCompany) = billCompanyDao.updateOrInsertBill(billCompany)

    fun getBillCompaniesByType(billType: String): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesByType(billType)
    fun getBillCompaniesByName(billName: String): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesByName(billName)
    fun getBillCompanyById(billId: Long): Flow<BillCompany> =
        billCompanyDao.getBillCompanyById(billId)
    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<BillCompany>> =
        billCompanyDao.getBillCompaniesOfProperty(propertyId)
    //----------------------------------------------------------
}