package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mintakaaaa.teamproject.data.TenantBillCrossRef
import com.mintakaaaa.teamproject.data.model.Tenant
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantDAO {
    @Insert
    suspend fun insertTenant(tenant: Tenant)

    @Update
    suspend fun updateTenant(tenant: Tenant): Int

    @Transaction
    suspend fun updateOrInsertTenant(tenant: Tenant) {
        if (updateTenant(tenant) == 0) {
            insertTenant(tenant)
        }
    }

    @Delete
    suspend fun deleteTenant(tenant: Tenant)

    @Query("SELECT * FROM tenant")
    fun getAllTenants(): Flow<List<Tenant>>

    @Query("SELECT * FROM tenant WHERE propertyId = :propertyId")
    fun getTenantsByPropertyId(propertyId: Long): Flow<List<Tenant>>

    @Query("SELECT * FROM tenant WHERE tenantId = :tenantId")
    fun getTenantById(tenantId: Long): Flow<Tenant>

    @Query("SELECT * FROM tenantbillcrossref WHERE tenantbillcrossref.tenantId = :tenantId")
    fun getTenantBills(tenantId: Long): Flow<List<TenantBillCrossRef>>

    @Insert
    suspend fun insertTenantBill(tenantBillCrossRef: TenantBillCrossRef)

    @Update
    suspend fun updateTenantBill(tenantBillCrossRef: TenantBillCrossRef): Int

    @Transaction
    suspend fun updateOrInsertTenantBill(tenantBillCrossRef: TenantBillCrossRef) {
        if (updateTenantBill(tenantBillCrossRef) == 0) {
            insertTenantBill(tenantBillCrossRef)
        }
    }
}