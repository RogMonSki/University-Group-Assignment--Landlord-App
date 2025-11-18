package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mintakaaaa.teamproject.data.model.Bill
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDAO {
    @Insert
    suspend fun insertBill(billCompany: Bill): Long

    @Update
    suspend fun updateBill(billCompany: Bill): Int

    @Delete
    suspend fun deleteBill(billCompany: Bill)

    @Query("SELECT * FROM bill WHERE propertyId = :propertyId")
    fun getPropertyBills(propertyId: Long): Flow<List<Bill>>


    @Transaction
    suspend fun updateOrInsertBill(bill: Bill) {
        if (updateBill(bill) == 0) {
            bill.id = insertBill(bill)
        }
    }

    @Query("SELECT * FROM bill")
    fun getAllBillCompanies(): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE billType LIKE :billType")
    fun getBillCompaniesByType(billType: String): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE supplierName LIKE :billName")
    fun getBillCompaniesByName(billName: String): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE id = :billId")
    fun getBillById(billId: Long): Flow<Bill>

    @Query("SELECT * FROM bill " +
            "INNER JOIN propertybill ON propertybill.billId = bill.id " +
            "INNER JOIN property ON property.propertyId = propertybill.propertyId " +
            "WHERE property.propertyId = :propertyId")
    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<Bill>>
}