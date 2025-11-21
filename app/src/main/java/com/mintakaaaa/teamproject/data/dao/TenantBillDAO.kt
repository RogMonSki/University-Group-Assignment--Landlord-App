package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.mintakaaaa.teamproject.data.TenantBillCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantBillDAO {
    @Query("SELECT * FROM tenantbillcrossref")
    fun getAllTenantBills(): Flow<List<TenantBillCrossRef>>

    @Query("SELECT * FROM tenantbillcrossref " +
            "INNER JOIN tenant WHERE tenant.propertyId = :propertyId AND " +
            "tenantbillcrossref.tenantId = tenant.tenantId")
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBillCrossRef>>

    @Query("SELECT * FROM tenantbillcrossref WHERE tenantId = :tenantId")
    fun tenantsPayedBill(tenantId: Long): Flow<List<TenantBillCrossRef>>
}