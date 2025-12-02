package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mintakaaaa.teamproject.data.TenantBill
import com.mintakaaaa.teamproject.data.model.Tenant
import kotlinx.coroutines.flow.Flow

@Dao
interface TenantDAO {
    @Insert
    suspend fun insertTenant(tenant: Tenant) : Long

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

    @Query("SELECT * FROM tenant WHERE tenantId = :tenantId")
    fun getTenantById(tenantId: Long): Flow<Tenant?>
    @Query("SELECT * FROM tenant WHERE propertyId = :propertyId")
    fun getTenantsByPropertyId(propertyId: Long): Flow<List<Tenant>>

    @Query("SELECT * FROM tenantbill WHERE tenantId = :tenantId")
    fun getTenantBills(tenantId: Long): Flow<List<TenantBill>>

    @Insert
    suspend fun insertTenantBill(tenantBill: TenantBill)

    @Update
    suspend fun updateTenantBill(tenantBill: TenantBill): Int

    @Transaction
    suspend fun updateOrInsertTenantBill(tenantBill: TenantBill) {
        if (updateTenantBill(tenantBill) == 0) {
            insertTenantBill(tenantBill)
        }
    }

    @Query("""SELECT * FROM tenant WHERE propertyId = :propertyId""")
    fun getTenantsOfProperty(propertyId: Long): Flow<List<Tenant>>

    @Query("SELECT * FROM tenant WHERE UPPER(fullName) LIKE UPPER(:name)")
    fun searchTenantsByName(name: String): Flow<List<Tenant>>

    @Query("SELECT * FROM tenant WHERE UPPER(email) LIKE UPPER(:email)")
    fun searchTenantsByEmail(email: String): Flow<List<Tenant>>

    @Query("SELECT * FROM tenant INNER JOIN tenantbill ON tenant.tenantId = tenantbill.tenantId " +
            "WHERE tenantbill.hasPayed = :hasPayed")
    fun getTenantsWhichHavePayed(hasPayed: Boolean): Flow<List<Tenant>>
}