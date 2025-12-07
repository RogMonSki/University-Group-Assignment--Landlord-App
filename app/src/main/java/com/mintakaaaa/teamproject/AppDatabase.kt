package com.mintakaaaa.teamproject

import android.content.Context
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.dao.BillDAO
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.data.dao.UserDAO
import com.mintakaaaa.teamproject.data.model.BillCompany
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Database(entities = [
    Tenant::class,
    BillCompany::class,
    Property::class,
    Bill::class,
    TenantBill::class,
    User::class],
    version = 6)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tenantDAO(): TenantDAO
    abstract fun billCompanyDAO(): BillCompanyDAO
    abstract fun propertyDAO(): PropertyDAO
    abstract fun tenantBillDAO(): TenantBillDAO
    abstract fun billDAO(): BillDAO
    abstract fun userDAO(): UserDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun resetInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "landlord-db"
                )
                    .setJournalMode(JournalMode.TRUNCATE)
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            // prepopulate SINGLE guaranteed landlord user
                            CoroutineScope(Dispatchers.IO).launch {
                                val userDao = INSTANCE!!.userDAO()
                                val count = userDao.getUserCount()
                                if (count == 0) {
                                    userDao.addUser(
                                        User(contactText = "Super effective contact details here :]", paymentText = "Super easy payment information such as bank details :]", emailText = "")
                                    )
                                    val propertyDAO = INSTANCE!!.propertyDAO();
                                    val tenantDAO = INSTANCE!!.tenantDAO()
                                    val billCompanyDAO = INSTANCE!!.billCompanyDAO()
                                    val billDAO = INSTANCE!!.billDAO()
                                    val tenantBillDAO = INSTANCE!!.tenantBillDAO()

                                    // CREATE PROPERTY WITH TENANTS
                                    val propertyId = seedPropertyWithTenants(propertyDAO, tenantDAO)
                                    // ADD BILLS TO PROPERTY
                                    seedBillsForProperty(propertyId, billCompanyDAO, billDAO, tenantBillDAO,tenantDAO)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

private suspend fun seedPropertyWithTenants(propertyDao: PropertyDAO, tenantDao: TenantDAO): Long {
    val propertyId = propertyDao.insertProperty(Property(address = "1 Pisgah House Road", name = "cool house"))

    tenantDao.insertTenant(
        Tenant(
            fullName = "John Doe",
            email = "john@gmail.com",
            phone = "249093534545",
            notes = "Very good tenant",
            propertyId = propertyId
        )
    )

    tenantDao.insertTenant(
        Tenant(
            fullName = "Jane Doe",
            email = "Jane@gmail.com",
            phone = "2490909035",
            notes = "Always pay bills late",
            propertyId = propertyId
        )
    )
    return propertyId
}

private suspend fun seedBillsForProperty(propertyId: Long, billCompanyDao: BillCompanyDAO, billDao: BillDAO, tenantBillDAO: TenantBillDAO,tenantDao: TenantDAO) {
    // note: prepaid bills
    suspend fun createBillDueThisMonth(companyId: Long, amountPaid: Double) {
        val bill =  Bill(
            propertyId = propertyId,
            amountDue = 100.0,
            dueDate = 1764512161000L, // 30 nov 2025
            billCompanyId = companyId,
            amountPaid = amountPaid
        )


    }

    suspend fun createOverdueBill(companyId: Long, amountPaid: Double) {
        val bill = Bill(
            propertyId = propertyId,
            amountDue = 100.0,
            dueDate =  1764028800000L,
            billCompanyId = companyId,
            amountPaid = amountPaid
        )
        val billId= billDao.insertBill(bill)
        var tenants : List<Tenant> = emptyList()
        tenantDao.getTenantsOfProperty(propertyId).collect { tenant ->
            tenants =tenant
        }
        tenantBillDAO.addTenantBills(billId, tenants)

    }


    val waterId = billCompanyDao.insertBill(BillCompany("Water", "Yorkshire Water"))
    val electricId = billCompanyDao.insertBill(BillCompany("Electric", "Octopus"))
    val gasId = billCompanyDao.insertBill(BillCompany("Gas", "British Gas"))
    val eonId = billCompanyDao.insertBill(BillCompany("Electric", "E.ON"))
    val internetId = billCompanyDao.insertBill(BillCompany("Internet", "BT"))

//    createBillDueThisMonth(waterId, 30.0)
//    createBillDueThisMonth(electricId, 50.0)
//    createBillDueThisMonth(internetId, 0.0)
//    createOverdueBill(gasId, 70.0)
//    createOverdueBill(eonId, 100.0) // paid

}
