package com.mintakaaaa.teamproject.data

import android.database.SQLException
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface PropertyDAO {
    @Insert
    suspend fun insertProperty(property: Property): Long

    @Update
    suspend fun updateProperty(property: Property)

    @Insert
    suspend fun insertPropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef)

    suspend fun addBillToProperty(property: Property, bill: Bill) {
        val propertyBillCrossRef = PropertyBillCrossRef(property.propertyId, bill.billId)
        insertPropertyBillCrossRef(propertyBillCrossRef)
    }

    @Query("SELECT * FROM property")
    suspend fun getAllProperties(): List<Property>

    @Query("SELECT * FROM property WHERE propertyId = :propertyId")
    suspend fun getPropertyById(propertyId: Long): List<Property>

    @Query("SELECT * FROM property WHERE name LIKE :propertyName")
    suspend fun getPropertiesByName(propertyName: String): Array<Property>

    @Query("SELECT * FROM property WHERE address LIKE :propertyAddress")
    fun getPropertiesByAddress(propertyAddress: String): Array<Property>

    @Query("SELECT * FROM bill " +
    "INNER JOIN propertybillcrossref ON propertybillcrossref.billId = bill.billId " +
    "INNER JOIN property ON property.propertyId = propertybillcrossref.propertyId " +
    "WHERE property.propertyId = :propertyId")
    suspend fun getBillsOfProperty(propertyId: Long): List<Bill>

    @Query("SELECT * FROM tenant WHERE propertyId = :propertyId")
    suspend fun getTenantsOfProperty(propertyId: Long): List<Tenant>

    @Query("SELECT * FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    suspend fun getPropertyBillCrossRef(propertyId: Long, billId: Long): List<PropertyBillCrossRef>

    @Transaction
    suspend fun addBillsToProperty(property: Property, bills: List<Bill>) {
        for (bill in bills) {
            if (getPropertyBillCrossRef(property.propertyId, bill.billId).isEmpty()) {
                addBillToProperty(property, bill)
            }
        }
    }
}