package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mintakaaaa.teamproject.data.TenantProperty
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantPropertyDAO {

    @Query("""
        SELECT tenant.* FROM tenant
        INNER JOIN TenantProperty ON Tenant.id = TenantProperty.tenantId
        WHERE TenantProperty.propertyId = :propertyId
    """)
    fun getTenantsOfProperty(propertyId: Long): Flow<List<Tenant>>

    @Insert
    suspend fun addTenantToProperty(tenantProperty: TenantProperty) : Long



}