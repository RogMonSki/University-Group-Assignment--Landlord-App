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

@Entity(primaryKeys = ["propertyBillId", "tenantId"], foreignKeys = [ForeignKey(
    entity = Bill::class,
    parentColumns = ["billId"],
    childColumns = ["propertyBillId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
), ForeignKey(
    entity = Tenant::class,
    parentColumns = ["tenantId"],
    childColumns = ["tenantId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
)])
data class TenantBillCrossRef(
    // Needed so that the tenants can reference it
    var propertyBillId: Long,
    var tenantId: Long,
    // Has the tenant payed the respective bill?
    var hasPayed: Boolean = false
)
