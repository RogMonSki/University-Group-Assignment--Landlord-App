package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface BillDAO {
    @Insert
    fun insertBill(bill: Bill)

    @Update
    fun updateBill(bill: Bill)

    @Query("SELECT * FROM bill WHERE billType LIKE :billType")
    fun getBillsByType(billType: String): Array<Bill>

    @Query("SELECT * FROM bill WHERE billName LIKE :billName")
    fun getBillsByName(billName: String): Array<Bill>
}