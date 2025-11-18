package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mintakaaaa.teamproject.data.PropertyBill
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyBillDAO {
    @Query("SELECT * FROM propertybill")
    fun getPropertyBillCrossRefs(): Flow<List<PropertyBill>>

    @Query("SELECT * FROM propertybill WHERE propertyId = :propertyId")
    fun getPropertyBills(propertyId: Long): Flow<List<PropertyBill>>

    @Query("SELECT * FROM propertybill WHERE propertyId = :propertyId AND billId = :billId")
    fun getPropertyBillCrossRef(propertyId: Long, billId: Long): Flow<List<PropertyBill>>

    @Query("DELETE FROM propertybill WHERE propertyId = :propertyId AND billId = :billId")
    suspend fun deleteBillFromProperty(propertyId: Long, billId: Long)

    @Insert
    suspend fun insertPropertyBillCrossRef(propertyBill: PropertyBill): Long

    @Update
    suspend fun updatePropertyBillCrossRef(propertyBill: PropertyBill): Int

    // wont need this
    // not using a linker table since its a 1-many not many-many relationship
    // bill won't float around the db without being assigned to a property
    // bill is assigned as soon as it's made...
    suspend fun addBillToProperty(property: Property, bill: Bill) {
        val propertyBill = PropertyBill(property.propertyId, bill.id)
//        if (updatePropertyBillCrossRef(propertyBill) == 0) {
        propertyBill.propertyBillId = insertPropertyBillCrossRef(propertyBill)
//        }
    }
}