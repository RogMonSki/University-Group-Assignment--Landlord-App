package com.mintakaaaa.teamproject

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import com.mintakaaaa.teamproject.data.dao.PropertyBillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.TenantBillCrossRef
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.model.User
import com.mintakaaaa.teamproject.data.dao.UserDAO
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities =
    [Tenant::class,
        BillCompany::class,
        Property::class,
        PropertyBillCrossRef::class,
        TenantBillCrossRef::class,
        User::class
    ],
    version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tenantDAO(): TenantDAO
    abstract fun billCompanyDAO(): BillCompanyDAO
    abstract fun propertyDAO(): PropertyDAO
    abstract fun tenantBillDao(): TenantBillDAO
    abstract fun propertyBillDao(): PropertyBillDAO
    abstract fun userDao(): UserDAO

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
                                val dao = INSTANCE?.userDao()
                                val count = dao?.getUserCount() ?: 0
                                if (count == 0) {
                                    dao?.addUser(
                                        User(contactText = "", paymentText = "", emailText = "")
                                    )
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