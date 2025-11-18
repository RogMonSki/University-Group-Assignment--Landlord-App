package com.mintakaaaa.teamproject

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.dao.BillDAO
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.PropertyBill
import com.mintakaaaa.teamproject.data.dao.PropertyBillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.TenantProperty
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.dao.TenantPropertyDAO
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.data.dao.UserDAO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities =
    [Tenant::class,
        Bill::class,
        Property::class,
        PropertyBill::class,
        TenantBill::class,
        User::class,
        TenantProperty::class
    ],
    version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tenantDAO(): TenantDAO
    abstract fun billDAO(): BillDAO
    abstract fun propertyDAO(): PropertyDAO
    abstract fun tenantBillDao(): TenantBillDAO
    abstract fun propertyBillDao(): PropertyBillDAO
    abstract fun userDao(): UserDAO
    abstract fun tenantPropertyDao(): TenantPropertyDAO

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
                                val userDao = INSTANCE!!.userDao()
                                val count = userDao.getUserCount()
                                if (count == 0) {
                                    userDao.addUser(
                                        User(contactText = "dont contact me", paymentText = "cool pay me now", emailText = "")
                                    )

                                    val propertyDao = INSTANCE!!.propertyDAO();
                                    val property = Property("abc", "house")
                                    val propertyId = propertyDao.insertProperty(property)

                                    val billDAO = INSTANCE!!.billDAO()
                                    val bill = Bill(
                                        propertyId = propertyId,
                                        supplierName = "octopus",
                                        billType = "electric",
                                        amountDue = 100.0,
                                        dueDate = 100000 // rest are optionals...
                                    )
                                    billDAO.insertBill(bill)

                                    val tenantDao = INSTANCE!!.tenantDAO()
                                    val tenantId = tenantDao.insertTenant(Tenant(
                                        fullName = "aa bb",
                                        email = "abc@gmail.com",
                                        phone = 2490909035L,
                                        notes = "HAHA notes"
                                    ))

                                    val tenantPropertyDao = INSTANCE!!.tenantPropertyDao()
                                    tenantPropertyDao.addTenantToProperty(TenantProperty(tenantId, propertyId))

                                    val secondTenantId = tenantDao.insertTenant(Tenant(
                                        fullName = "cc dd",
                                        email = "fosfc@gmail.com",
                                        phone = 249093534545L,
                                        notes = "HAHA HAHA note"
                                    ))

                                    tenantPropertyDao.addTenantToProperty(TenantProperty(secondTenantId, propertyId))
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