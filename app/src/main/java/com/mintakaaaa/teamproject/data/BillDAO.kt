package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface BillDAO {
    @Insert
    suspend fun insertBill(bill: Bill): Long

    @Update
    suspend fun updateBill(bill: Bill)

    @Query("SELECT * FROM bill WHERE billType LIKE :billType")
    suspend fun getBillsByType(billType: String): Array<Bill>

    @Query("SELECT * FROM bill WHERE billName LIKE :billName")
    suspend fun getBillsByName(billName: String): Array<Bill>

    @Query("SELECT * FROM bill WHERE billId = :billId")
    suspend fun getBillById(billId: Long): List<Bill>
}