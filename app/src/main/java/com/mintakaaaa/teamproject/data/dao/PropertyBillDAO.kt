package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mintakaaaa.teamproject.data.PropertyBillCrossRef
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyBillDAO {
    @Query("SELECT * FROM propertybillcrossref")
    fun getPropertyBillCrossRefs(): Flow<List<PropertyBillCrossRef>>

    @Query("SELECT * FROM propertybillcrossref WHERE propertyId = :propertyId")
    fun getPropertyBills(propertyId: Long): Flow<List<PropertyBillCrossRef>>

    @Query("SELECT * FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBillCrossRef>>

    @Query("DELETE FROM propertybillcrossref WHERE propertyId = :propertyId AND billId = :billId")
    suspend fun deleteBillFromProperty(propertyId: Long, billId: Long)

    @Insert
    suspend fun insertPropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef): Long

    @Update
    suspend fun updatePropertyBillCrossRef(propertyBillCrossRef: PropertyBillCrossRef): Int

    suspend fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double) {
        val propertyBillCrossRef =
            PropertyBillCrossRef(property.propertyId, billCompany.billId, amountOwed)
        if (updatePropertyBillCrossRef(propertyBillCrossRef) == 0) {
            propertyBillCrossRef.propertyBillId = insertPropertyBillCrossRef(propertyBillCrossRef)
        }
    }
}