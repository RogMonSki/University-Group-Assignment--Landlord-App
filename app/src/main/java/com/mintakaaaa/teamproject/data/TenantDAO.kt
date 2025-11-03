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
    suspend fun updateTenant(tenant: Tenant)

    @Delete
    suspend fun deleteTenant(tenant: Tenant)

    @Query("SELECT * FROM tenant WHERE propertyId = :propertyId")
    suspend fun getTenantsByPropertyId(propertyId: Long): Array<Tenant>

    suspend fun getTenantsByProperty(property: Property): Array<Tenant> {
        return getTenantsByPropertyId(property.propertyId)
    }
}