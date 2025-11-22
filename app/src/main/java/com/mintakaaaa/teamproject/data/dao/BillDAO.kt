package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDAO {
    @Query("SELECT * FROM bill")
    fun getBills(): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE billId = :billId")
    fun getBillById(billId: Long): Flow<Bill>

    @Query("SELECT * FROM bill WHERE propertyId = :propertyId")
    fun getPropertyBills(propertyId: Long): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE propertyId = :propertyId AND billCompanyId = :billId")
    fun getBill(propertyId: Long, billId: Long): Flow<List<Bill>>

    @Query("DELETE FROM bill WHERE propertyId = :propertyId AND billCompanyId = :billCompanyId")
    suspend fun deleteBillCompanyFromProperty(propertyId: Long, billCompanyId: Long)

    @Delete
    suspend fun deleteBill(bill: Bill)

    @Insert
    suspend fun insertBill(bill: Bill): Long

    @Update
    suspend fun updateBill(bill: Bill): Int

    suspend fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double, dueDate: Long) {
        val bill =
            Bill(property.propertyId, billCompany.billCompanyId, amountOwed, dueDate)
        if (updateBill(bill) == 0) {
            bill.billId = insertBill(bill)
        }
    }

    @Query("SELECT * FROM bill WHERE ABS(amountDue - :amountDue) < :tolerance")
    fun searchBillsByAmountDue(amountDue: Double, tolerance: Double): Flow<List<Bill>>

    @Query("SELECT * FROM bill ORDER BY amountDue DESC")
    fun sortBillsByAmountDueDescending(): Flow<List<Bill>>

    @Query("SELECT * FROM bill ORDER BY amountDue DESC")
    fun sortBillsByAmountDueAscending(): Flow<List<Bill>>

    // If due date is an epoch, then the lower it is, the sooner it has to be payed
    @Query("SELECT * FROM bill " +
            "WHERE amountDue < amountPaid " +
            "ORDER BY dueDate ASC")
    fun sortBillsByDueDate(): Flow<List<Bill>>
}