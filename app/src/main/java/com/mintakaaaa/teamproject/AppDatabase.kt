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
    User::class], version = 1)
// TODO: later add callback for adding dummy data... good for testing...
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
                                    val propertyDao = INSTANCE!!.propertyDAO();
                                    val tenantDao = INSTANCE!!.tenantDAO()
                                    val billCompanyDao = INSTANCE!!.billCompanyDAO()
                                    val billDAO = INSTANCE!!.billDAO()

                                    // CREATE PROPERTY WITH 2 TENANTS
                                    val property = Property("abc", "house")
                                    val propertyId = propertyDao.insertProperty(property)
                                    val tenantId = tenantDao.insertTenant(Tenant(
                                        fullName = "aa bb",
                                        email = "abc@gmail.com",
                                        phone = 2490909035L,
                                        notes = "HAHA notes",
                                        propertyId = propertyId
                                    ))
                                    val secondTenantId = tenantDao.insertTenant(Tenant(
                                        fullName = "cc dd",
                                        email = "fosfc@gmail.com",
                                        phone = 249093534545L,
                                        notes = "HAHA HAHA note",
                                        propertyId = propertyId
                                    ))

                                    // ADD BILL TO PROPERTY
                                    val billCompany = BillCompany(
                                        billType = "Water",
                                        companyName = "YoWa"
                                    )
                                    val billCompanyId = billCompanyDao.insertBill(billCompany)

                                    val bill = Bill(
                                        propertyId = propertyId,
                                        amountDue = 100.0,
                                        dueDate = 100000,
                                        billCompanyId = billCompanyId // rest are optionals...
                                    )

                                    billDAO.insertBill(bill)
                                    // ADD MORE BILL COMPANIES
                                    val billCompany2 = BillCompany(
                                        billType = "Electric",
                                        companyName = "Eon"
                                    )
                                    billCompanyDao.insertBill(billCompany2)
                                    val billCompany3 = BillCompany(
                                        billType = "Internet",
                                        companyName = "BT"
                                    )
                                    billCompanyDao.insertBill(billCompany3)
                                    val billCompany4 = BillCompany(
                                        billType = "Gas",
                                        companyName = "British Gas"
                                    )
                                    billCompanyDao.insertBill(billCompany4)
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