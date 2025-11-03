package com.mintakaaaa.teamproject.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Tenant::class, Bill::class, Property::class, PropertyBillCrossRef::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tenantDAO(): TenantDAO
    abstract fun billDAO(): BillDAO
    abstract fun propertyDAO(): PropertyDAO
}