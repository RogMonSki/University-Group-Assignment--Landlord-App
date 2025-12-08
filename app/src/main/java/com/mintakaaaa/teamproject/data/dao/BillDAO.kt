package com.mintakaaaa.teamproject.data.dao

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mintakaaaa.teamproject.data.dto.OwedProperty
import com.mintakaaaa.teamproject.data.dto.PaymentCollection
import com.mintakaaaa.teamproject.data.dto.SupplierSpending
import com.mintakaaaa.teamproject.data.dto.CashFlow
import com.mintakaaaa.teamproject.data.dto.UnpaidTenant
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDAO {
    @Query("SELECT * FROM bill")
    fun getBills(): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE billId = :billId")
    fun getBillById(billId: Long): Flow<Bill?>

    @Query("SELECT * FROM bill WHERE propertyId = :propertyId")
    fun getPropertyBills(propertyId: Long): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE propertyId = :propertyId AND billCompanyId = :billId")
    fun getBill(propertyId: Long, billId: Long): Flow<List<Bill>>

    @Query("SELECT Count(billId) FROM Bill WHERE dueDate < :now")
    fun getOverdueBillCount(now: Long = System.currentTimeMillis()): Int

    @Query("SELECT amountPaid FROM Bill WHERE billId = :billId")
    suspend fun getBillAmountPaid(billId: Long): Double


    @Query("DELETE FROM bill WHERE propertyId = :propertyId AND billCompanyId = :billCompanyId")
    suspend fun deleteBillCompanyFromProperty(propertyId: Long, billCompanyId: Long)

    @Delete
    suspend fun deleteBill(bill: Bill)

    @Insert
    suspend fun insertBill(bill: Bill): Long

    @Update
    suspend fun updateBill(bill: Bill): Int

    @Query("UPDATE bill SET amountPaid = :amountPaid WHERE billId = :billId")
    suspend fun updateBillAmountPaid(billId: Long, amountPaid: Double)

    @Query("UPDATE bill SET issued = :issued WHERE billId = :billId")
    suspend fun setBillIssued(billId: Long, issued: Boolean)

    suspend fun addBillToProperty(property: Property, billCompany: BillCompany, amountOwed: Double, dueDate: Long) {
        val bill =
            Bill(property.propertyId, billCompany.billCompanyId, amountOwed, dueDate)
        if (updateBill(bill) == 0) {
            bill.billId = insertBill(bill)
        }
    }

    @Query("""
        SELECT c.companyName AS supplierName, SUM(b.amountPaid) AS total
        FROM Bill b
        JOIN BillCompany c ON b.billCompanyId = c.billCompanyId
        GROUP BY b.billCompanyId
        """)
    fun getSpendingBySupplier(): Flow<List<SupplierSpending>>

    @Query("""
        SELECT
            p.propertyId AS propertyId,
            p.address AS address,
            SUM(b.amountDue - b.amountPaid) AS totalOwed
        FROM Bill b
        JOIN Property p ON b.propertyId = p.propertyId
        GROUP BY p.propertyId
        HAVING totalOwed > 0
        ORDER BY totalOwed DESC
    """)
    fun getOwedByProperty(): Flow<List<OwedProperty>>

    // count tenants who have paid all their bills, and those who have unpaid bills
    @Query("""
      SELECT
          (SELECT COUNT(DISTINCT tenantId)
           FROM TenantBill tb1
           WHERE NOT EXISTS (
               SELECT 1 FROM TenantBill tb2
               WHERE tb2.tenantId = tb1.tenantId AND tb2.hasPayed = 0
           )) AS tenantsPaid,
          (SELECT COUNT(*) FROM (
               SELECT t.tenantId
               FROM Tenant t
               JOIN TenantBill tb ON t.tenantId = tb.tenantId
               JOIN Bill b ON tb.billId = b.billId
               WHERE tb.hasPayed = 0
               GROUP BY t.tenantId
               HAVING SUM((b.amountDue / (SELECT COUNT(*) FROM Tenant WHERE propertyId = b.propertyId)) - tb.amountPaid) > 0
           )) AS tenantsUnpaid
  """)
    fun getPaymentCollection(): Flow<PaymentCollection?>

    @Query("""
      SELECT
          t.tenantId,
          t.fullName,
          t.email,
          SUM((b.amountDue / (SELECT COUNT(*) FROM Tenant WHERE propertyId = b.propertyId)) - tb.amountPaid) as totalOwed
      FROM Tenant t
      JOIN TenantBill tb ON t.tenantId = tb.tenantId
      JOIN Bill b ON tb.billId = b.billId
      WHERE tb.hasPayed = 0
      GROUP BY t.tenantId, t.fullName, t.email
      HAVING totalOwed > 0
      ORDER BY totalOwed DESC
  """)
    fun getUnpaidTenants(): Flow<List<UnpaidTenant>>

    @Query("""
      SELECT
          COALESCE((SELECT SUM(tb.amountPaid)
           FROM TenantBill tb), 0) AS receivedFromTenants,
          COALESCE((SELECT SUM(amountDue)
           FROM Bill
           WHERE landlordPaid = 1), 0) AS paidToSuppliers
  """)
    fun getCashFlow(): Flow<CashFlow?>

    @Query("""
      SELECT b.*
      FROM Bill b
      JOIN TenantBill tb ON b.billId = tb.billId
      WHERE tb.tenantId = :tenantId AND tb.hasPayed = 0
      ORDER BY b.dueDate ASC
  """)
    fun getTenantUnpaidBills(tenantId: Long): Flow<List<Bill>>

    @Query("SELECT * FROM bill WHERE ABS(amountDue - :amountDue) < :tolerance")
    fun searchBillsByAmountDue(amountDue: Double, tolerance: Double): Flow<List<Bill>>

    @Query("SELECT * FROM bill ORDER BY amountDue DESC")
    fun sortBillsByAmountDueDescending(): Flow<List<Bill>>

    @Query("SELECT * FROM bill ORDER BY amountDue ASC")
    fun sortBillsByAmountDueAscending(): Flow<List<Bill>>

    // If due date is an epoch, then the lower it is, the sooner it has to be payed
    @Query("SELECT * FROM bill " +
            "ORDER BY dueDate ASC")
    fun sortBillsByDueDateAscending(): Flow<List<Bill>>

    @Query("SELECT * FROM bill " +
            "ORDER BY dueDate DESC")
    fun sortBillsByDueDateDescending(): Flow<List<Bill>>
}