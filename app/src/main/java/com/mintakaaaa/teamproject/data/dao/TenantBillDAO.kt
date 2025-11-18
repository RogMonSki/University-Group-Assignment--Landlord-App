package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.mintakaaaa.teamproject.data.TenantBill
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantBillDAO {
    @Query("SELECT * FROM tenantbill")
    fun getAllTenantBills(): Flow<List<TenantBill>>
}