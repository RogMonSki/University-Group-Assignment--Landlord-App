package com.mintakaaaa.teamproject

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.dao.BillDAO
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.dao.UserDAO
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.User

@Database(entities = [
    Tenant::class,
    BillCompany::class,
    Property::class,
    Bill::class,
    TenantBill::class,
    User::class],
    version = 7)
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
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}




