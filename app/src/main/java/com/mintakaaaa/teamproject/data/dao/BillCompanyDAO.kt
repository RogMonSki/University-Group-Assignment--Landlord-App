package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mintakaaaa.teamproject.data.model.BillCompany
import kotlinx.coroutines.flow.Flow

@Dao
interface BillCompanyDAO {
    @Insert
    suspend fun insertBill(billCompany: BillCompany): Long

    @Update
    suspend fun updateBill(billCompany: BillCompany): Int

    @Delete
    suspend fun deleteBill(billCompany: BillCompany)

    @Transaction
    suspend fun updateOrInsertBill(billCompany: BillCompany) {
        if (updateBill(billCompany) == 0) {
            billCompany.billId = insertBill(billCompany)
        }
    }

    @Query("SELECT * FROM billcompany")
    fun getAllBillCompanies(): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany WHERE billType LIKE :billType")
    fun getBillCompaniesByType(billType: String): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany WHERE companyName LIKE :billName")
    fun getBillCompaniesByName(billName: String): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany WHERE billId = :billId")
    fun getBillCompanyById(billId: Long): Flow<BillCompany>

    @Query("SELECT * FROM billcompany " +
            "INNER JOIN propertybillcrossref ON propertybillcrossref.billId = billcompany.billId " +
            "INNER JOIN property ON property.propertyId = propertybillcrossref.propertyId " +
            "WHERE property.propertyId = :propertyId")
    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<BillCompany>>
}