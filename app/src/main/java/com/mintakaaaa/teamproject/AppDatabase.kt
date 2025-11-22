package com.mintakaaaa.teamproject

import android.content.Context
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
import kotlinx.coroutines.launch

@Database(entities = [
    Tenant::class,
    BillCompany::class,
    Property::class,
    Bill::class,
    TenantBill::class,
    User::class],
    version = 1)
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

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "landlord-db"
                )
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
                                        User(contactText = "dont contact me", paymentText = "cool pay me now", emailText = "")
                                    )
                                    val propertyDAO = INSTANCE!!.propertyDAO();
                                    val tenantDAO = INSTANCE!!.tenantDAO()
                                    val billCompanyDAO = INSTANCE!!.billCompanyDAO()
                                    val billDAO = INSTANCE!!.billDAO()

                                    // CREATE PROPERTY WITH TENANTS
                                    val propertyId = seedPropertyWithTenants(propertyDAO, tenantDAO)
                                    // ADD BILLS TO PROPERTY
                                    seedBillsForProperty(propertyId, billCompanyDAO, billDAO)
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
    val propertyId = propertyDao.insertProperty(Property(address = "abc road", name = "cool house"))

    tenantDao.insertTenant(
        Tenant(
            fullName = "aa bb",
            email = "abc@gmail.com",
            phone = 249093534545L,
            notes = "lajdksjfo note",
            propertyId = propertyId
        )
    )

    tenantDao.insertTenant(
        Tenant(
            fullName = "cc dd",
            email = "fosfc@gmail.com",
            phone = 2490909035L,
            notes = "alaklaklka notes",
            propertyId = propertyId
        )
    )
    return propertyId
}

private suspend fun seedBillsForProperty(propertyId: Long, billCompanyDao: BillCompanyDAO, billDao: BillDAO) {
    suspend fun createCompany(type: String, name: String): Long {
        return billCompanyDao.insertBill(
            BillCompany(
                billType = type,
                companyName = name
            )
        )
    }

    // note: prepaid bills
    suspend fun createBill(companyId: Long, amountPaid: Double) {
        billDao.insertBill(
            Bill(
                propertyId = propertyId,
                amountDue = 100.0,
                dueDate = 100000, //overdue
                billCompanyId = companyId,
                amountPaid = amountPaid
            )
        )
    }

    val waterId = createCompany("Water", "Yorkshire Water")
    val electricId = createCompany("Electric", "Octopus")
    val gasId = createCompany("Gas", "British Gas")
    val eonId = createCompany("Electric", "E.ON")

    createBill(waterId, 30.0)
    createBill(electricId, 50.0)
    createBill(gasId, 70.0)
    createBill(eonId, 80.0)
}
