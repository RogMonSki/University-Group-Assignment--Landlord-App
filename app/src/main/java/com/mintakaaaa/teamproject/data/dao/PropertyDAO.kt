package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDAO {
    @Insert
    suspend fun insertProperty(property: Property): Long

    @Update
    suspend fun updateProperty(property: Property): Int

    @Transaction
    suspend fun updateOrInsertProperty(property: Property) {
        // If no property could be updated,
        if (updateProperty(property) == 0) {
            // Then insert one
            insertProperty(property)
        }
    }

    @Delete
    suspend fun deleteProperty(property: Property)

    @Query("SELECT * FROM property")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE propertyId = :propertyId")
    fun getPropertyById(propertyId: Long): Flow<Property?>

    @Query("SELECT * FROM property WHERE UPPER(name) LIKE UPPER(:propertyName)")
    fun getPropertiesByName(propertyName: String): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE UPPER(address) LIKE UPPER(:propertyAddress)")
    fun getPropertiesByAddress(propertyAddress: String): Flow<List<Property>>

    // Fairly complicated SQL query, as we have to sum the amount due of all bills of a property
    // We create a SQL variable of total_amount as the sum of the bills
    @Query("SELECT *, SUM(IFNULL(bill.amountDue, 0.0)) AS [total_amount] " +
            // LEFT JOIN here so even properties with no assigned bills will be kept track of
            "FROM property LEFT JOIN bill ON bill.propertyId = property.propertyId " +
            // GROUP BY so that the sum only includes bills of the relevant property
            "GROUP BY bill.propertyId, property.propertyId " +
            "ORDER BY total_amount DESC")
    fun sortPropertiesByAmountDueDescending(): Flow<List<Property>>

    @Query("SELECT *, SUM(IFNULL(bill.amountDue, 0.0)) AS [total_amount] " +
            // LEFT JOIN here so even properties with no assigned bills will be kept track of
            "FROM property LEFT JOIN bill ON bill.propertyId = property.propertyId " +
            // GROUP BY so that the sum only includes bills of the relevant property
            "GROUP BY bill.propertyId, property.propertyId " +
            "ORDER BY total_amount ASC")
    fun sortPropertiesByAmountDueAscending(): Flow<List<Property>>

    @Query("SELECT *, COUNT(tenant.tenantId) AS [tenant_count] " +
            "FROM property LEFT JOIN tenant ON tenant.propertyId = property.propertyId " +
            "GROUP BY tenant.propertyId, property.propertyId " +
            "ORDER BY tenant_count ASC")
    fun sortPropertiesByTenantsAscending(): Flow<List<Property>>

    @Query("SELECT *, COUNT(tenant.tenantId) AS [tenant_count] " +
            "FROM property LEFT JOIN tenant ON tenant.propertyId = property.propertyId " +
            "GROUP BY tenant.propertyId, property.propertyId " +
            "ORDER BY tenant_count DESC")
    fun sortPropertiesByTenantsDescending(): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE UPPER(address) LIKE UPPER(:term) OR UPPER(name) LIKE UPPER(:term)")
    fun searchPropertiesByAddressOrName(term: String): Flow<List<Property>>

    @Query("SELECT * FROM property INNER JOIN bill ON bill.propertyId = property.propertyId " +
            "WHERE bill.billCompanyId = :billCompanyId")
    fun searchPropertiesByBillCompany(billCompanyId: Long): Flow<List<Property>>
}