package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface PropertyDAO {
    @Insert
    suspend fun insertProperty(property: Property)

    @Update
    suspend fun updateProperty(property: Property)

    @Insert
    suspend fun insertPropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef)

    suspend fun addBillToProperty(property: Property, bill: Bill) {
        val propertyBillCrossRef = PropertyBillCrossRef(property.propertyId, bill.billId)
        insertPropertyBillCrossRef(propertyBillCrossRef)
    }

    @Query("SELECT * FROM property")
    suspend fun getAllProperties(): Array<Property>

    @Query("SELECT * FROM property WHERE propertyId = :propertyId")
    suspend fun getPropertyById(propertyId: Long): Property

    @Query("SELECT * FROM property WHERE name LIKE :propertyName")
    suspend fun getPropertiesByName(propertyName: String): Array<Property>

    @Query("SELECT * FROM property WHERE address LIKE :propertyAddress")
    fun getPropertiesByAddress(propertyAddress: String): Array<Property>

    @Transaction
    @Query("SELECT * FROM property")
    suspend fun getBillsWithProperty(): List<PropertyWithBills>
}