package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEmpty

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

    @Insert
    suspend fun insertPropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef): Long

    @Update
    suspend fun updatePropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef): Int

    @Query("SELECT * FROM property")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE propertyId = :propertyId")
    fun getPropertyById(propertyId: Long): Flow<Property>

    @Query("SELECT * FROM property WHERE name LIKE :propertyName")
    fun getPropertiesByName(propertyName: String): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE address LIKE :propertyAddress")
    fun getPropertiesByAddress(propertyAddress: String): Flow<List<Property>>

    @Query("DELETE FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    suspend fun deleteBillFromProperty(propertyId: Long, billId: Long)

    @Query("SELECT * FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBillCrossRef>>

    suspend fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double) {
        val propertyBillCrossRef = PropertyBillCrossRef(property.propertyId, billCompany.billId, amountOwed)
        if (updatePropertyBillCrossRef(propertyBillCrossRef) == 0) {
            propertyBillCrossRef.propertyBillId = insertPropertyBillCrossRef(propertyBillCrossRef)
        }
    }
}