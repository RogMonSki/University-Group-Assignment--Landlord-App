package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface BillDAO {
    @Insert
    suspend fun insertBill(bill: Bill): Long

    @Update
    suspend fun updateBill(bill: Bill): Int

    @Delete
    suspend fun deleteBill(bill: Bill)

    @Transaction
    suspend fun updateOrInsertBill(bill: Bill) {
        if (updateBill(bill) == 0) {
            bill.billId = insertBill(bill)
        }
    }

    @Query("SELECT * FROM bill")
    suspend fun getAllBills(): List<Bill>

    @Query("SELECT * FROM bill WHERE billType LIKE :billType")
    suspend fun getBillsByType(billType: String): List<Bill>

    @Query("SELECT * FROM bill WHERE billName LIKE :billName")
    suspend fun getBillsByName(billName: String): List<Bill>

    @Query("SELECT * FROM bill WHERE billId = :billId")
    suspend fun getBillById(billId: Long): List<Bill>

    @Query("SELECT * FROM propertybillcrossref")
    suspend fun getPropertyBillCrossRefs(): List<PropertyBillCrossRef>

    @Query("SELECT * FROM bill " +
            "INNER JOIN propertybillcrossref ON propertybillcrossref.billId = bill.billId " +
            "INNER JOIN property ON property.propertyId = propertybillcrossref.propertyId " +
            "WHERE property.propertyId = :propertyId")
    suspend fun getBillsOfProperty(propertyId: Long): List<Bill>
}