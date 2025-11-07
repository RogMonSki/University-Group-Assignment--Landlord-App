package com.mintakaaaa.teamproject.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Tenant::class, BillCompany::class, Property::class, PropertyBillCrossRef::class, TenantBillCrossRef::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tenantDAO(): TenantDAO
    abstract fun billDAO(): BillDAO
    abstract fun propertyDAO(): PropertyDAO

    companion object {
        private const val DB_NAME = "landlord-db"

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(context,
                AppDatabase::class.java,
                DB_NAME).fallbackToDestructiveMigration(true).build()

        @Volatile private var thisDB: AppDatabase? = null

        fun getDB(context: Context): AppDatabase =
            thisDB ?: synchronized(this) {
                thisDB ?: buildDatabase(context).also{ thisDB = it }
            }
    }
}