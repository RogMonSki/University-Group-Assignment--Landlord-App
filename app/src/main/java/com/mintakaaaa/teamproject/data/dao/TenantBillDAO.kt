package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.mintakaaaa.teamproject.data.TenantBill
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantBillDAO {
    @Query("SELECT * FROM tenantbill")
    fun getAllTenantBills(): Flow<List<TenantBill>>

    @Query("SELECT * FROM tenantbill " +
            "INNER JOIN tenant WHERE tenant.propertyId = :propertyId AND " +
            "tenantbill.tenantId = tenant.tenantId")
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBill>>

    @Query("SELECT * FROM tenantbill WHERE tenantId = :tenantId")
    fun tenantsPayedBill(tenantId: Long): Flow<List<TenantBill>>
}