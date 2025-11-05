package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface TenantDAO {
    @Insert
    suspend fun insertTenant(tenant: Tenant): Long

    @Update
    suspend fun updateTenant(tenant: Tenant): Int

    @Transaction
    suspend fun updateOrInsertTenant(tenant: Tenant) {
        if (updateTenant(tenant) == 0) {
            tenant.tenantId = insertTenant(tenant)
        }
    }

    @Delete
    suspend fun deleteTenant(tenant: Tenant)

    @Query("SELECT * FROM tenant")
    suspend fun getAllTenants(): List<Tenant>

    @Query("SELECT * FROM tenant WHERE propertyId = :propertyId")
    suspend fun getTenantsByPropertyId(propertyId: Long): List<Tenant>

    suspend fun getTenantsByProperty(property: Property): List<Tenant> {
        return getTenantsByPropertyId(property.propertyId)
    }
}