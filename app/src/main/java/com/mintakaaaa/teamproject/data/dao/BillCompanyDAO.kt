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
            billCompany.billCompanyId = insertBill(billCompany)
        }
    }

    @Query("SELECT * FROM billcompany")
    fun getAllBillCompanies(): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany WHERE billType LIKE :billType")
    fun getBillCompaniesByType(billType: String): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany WHERE companyName LIKE :billName")
    fun getBillCompaniesByName(billName: String): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany WHERE billCompanyId = :billId LIMIT 1")
    fun getBillCompanyById(billId: Long): Flow<BillCompany?>

    @Query("SELECT * FROM billcompany WHERE billCompanyId IN (:billCompanyIds)")
    fun getBillCompaniesByIds(billCompanyIds: List<Long>): Flow<List<BillCompany>>

    @Query("SELECT * FROM billcompany " +
            "INNER JOIN bill ON bill.billCompanyId = billcompany.billCompanyId " +
            "INNER JOIN property ON property.propertyId = bill.propertyId " +
            "WHERE property.propertyId = :propertyId")
    fun getBillCompaniesOfProperty(propertyId: Long): Flow<List<BillCompany>>

    @Query("SELECT *, SUM(IFNULL(bill.amountDue, 0.0)) AS [total_amount]" +
            "FROM billcompany LEFT JOIN bill ON bill.billCompanyId = billcompany.billCompanyId " +
            "GROUP BY bill.billCompanyId, billCompany.billCompanyId " +
            "ORDER BY amountDue DESC")
    fun sortBillCompaniesByAmountDueDescending(): Flow<List<BillCompany>>

    @Query("SELECT *, SUM(IFNULL(bill.amountDue, 0.0)) AS [total_amount]" +
            "FROM billcompany LEFT JOIN bill ON bill.billCompanyId = billcompany.billCompanyId " +
            "GROUP BY bill.billCompanyId, billCompany.billCompanyId " +
            "ORDER BY amountDue ASC")
    fun sortBillCompaniesByAmountDueAscending(): Flow<List<BillCompany>>
}