package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.forEach

@Dao
interface TenantBillDAO {
    @Query("SELECT * FROM tenantbill")
    fun getAllTenantBills(): Flow<List<TenantBill>>

    @Query("SELECT * FROM tenantbill " +
            "INNER JOIN tenant WHERE tenant.propertyId = :propertyId AND " +
            "tenantbill.tenantId = tenant.tenantId")
    fun getAllBillsOfProperty(propertyId: Long): Flow<List<TenantBill>>

    @Query("SELECT * FROM tenantbill WHERE billId = :billId")
    fun tenantsPayedBill(billId: Long): Flow<List<TenantBill>>

    @Query("SELECT * FROM tenantbill WHERE tenantId = :tenantId AND billId = :billId")
    fun getTenantBill(tenantId: Long,billId: Long): Flow<TenantBill?>

    @Insert
    suspend fun insertTenantBill(bill: TenantBill) : Long

    @Update
    suspend fun updateTenantBill(bill: TenantBill): Int

    @Query("UPDATE tenantBill SET hasPayed = :hasPayed WHERE tenantId = :tenantId AND billId = :billId")
    suspend fun setTenantPayedBill(tenantId: Long, billId: Long, hasPayed: Boolean)

    @Query("UPDATE tenantBill SET hasPayed = :hasPayed WHERE billId = :billId")
    suspend fun setTenantsPayedBill(billId: Long, hasPayed: Boolean)


    suspend fun addTenantBills(billId: Long, tenants: List<Tenant>){
        tenants.forEach { tenant->
            try {
                val newTenantBill = TenantBill(
                    tenantId = tenant.tenantId,
                    billId = billId
                )
                insertTenantBill(newTenantBill)
            }
            catch(e : Exception){

            }
        }
    }


}