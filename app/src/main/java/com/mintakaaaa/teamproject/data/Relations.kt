package com.mintakaaaa.teamproject.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

// File to manage junction tables and relations between other databases

@Entity(primaryKeys = ["billId", "tenantId"], foreignKeys = [ForeignKey(
    entity = Bill::class,
    parentColumns = ["billId"],
    childColumns = ["billId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
), ForeignKey(
    entity = Tenant::class,
    parentColumns = ["tenantId"],
    childColumns = ["tenantId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
)])
data class TenantBill(
    // Needed so that the tenants can reference it

    var tenantId: Long,
    var billId: Long,
    // amount the tenant paid for this bill
    var amountPaid: Double = 0.0,
    var hasPayed: Boolean = false
)
