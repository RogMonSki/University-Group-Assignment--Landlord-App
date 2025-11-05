package com.mintakaaaa.teamproject.data

import android.database.SQLException
import android.util.Log
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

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
            property.propertyId = insertProperty(property)
        }
    }

    @Delete
    suspend fun deleteProperty(property: Property)

    @Insert
    suspend fun insertPropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef)

    @Query("SELECT * FROM property")
    suspend fun getAllProperties(): List<Property>

    @Query("SELECT * FROM property WHERE propertyId = :propertyId")
    suspend fun getPropertyById(propertyId: Long): List<Property>

    @Query("SELECT * FROM property WHERE name LIKE :propertyName")
    suspend fun getPropertiesByName(propertyName: String): Array<Property>

    @Query("SELECT * FROM property WHERE address LIKE :propertyAddress")
    suspend fun getPropertiesByAddress(propertyAddress: String): Array<Property>

    @Query("DELETE FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    suspend fun deleteBillFromProperty(propertyId: Long, billId: Long)

    @Query("SELECT * FROM tenant WHERE propertyId = :propertyId")
    suspend fun getTenantsOfProperty(propertyId: Long): List<Tenant>

    @Query("SELECT * FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    suspend fun getPropertyBillCrossRef(propertyId: Long, billId: Long): List<PropertyBillCrossRef>

    suspend fun addBillToProperty(property: Property, bill: Bill) {
        val propertyBillCrossRef = PropertyBillCrossRef(property.propertyId, bill.billId)
        if (getPropertyBillCrossRef(property.propertyId, bill.billId).isEmpty()) {
            insertPropertyBillCrossRef(propertyBillCrossRef)
        }
    }

    @Transaction
    suspend fun addBillsToProperty(property: Property, bills: List<Bill>) {
        for (bill in bills) {
            addBillToProperty(property, bill)
        }
    }
}