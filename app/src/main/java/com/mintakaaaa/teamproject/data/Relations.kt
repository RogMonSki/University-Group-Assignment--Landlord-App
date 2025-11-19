package com.mintakaaaa.teamproject.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

// File to manage junction tables and relations between other databases

@Entity(foreignKeys = [ForeignKey(
        entity = Property::class,
        parentColumns = ["propertyId"],
        childColumns = ["propertyId"],
        onDelete = CASCADE,
        onUpdate = CASCADE
    ), ForeignKey(
        entity = BillCompany::class,
        parentColumns = ["billId"],
        childColumns = ["billId"],
        onDelete = CASCADE,
        onUpdate = CASCADE,
    )],
    // Slight speed-up from indexing by propertyId and billId, also allows for the UNIQUE constraint
    indices = [Index(value = ["propertyId", "billId"], unique = true)])
data class PropertyBillCrossRef(
    var propertyId: Long,
    var billId: Long,
    // Amount that all the property's tenants need to have payed
    var amountDue: Double,
    val amountPaid: Double = 0.0,

    val dueDate: Long, // epoch? idk
    val reminderDate: Long? = null,

    val photoUri: String? = null,
    val notes: String? = null,
    @PrimaryKey(autoGenerate = true)
    // Needed so that the tenants can reference it
    var propertyBillId: Long = 0,
)

@Entity(primaryKeys = ["propertyBillId", "tenantId"], foreignKeys = [ForeignKey(
    entity = PropertyBillCrossRef::class,
    parentColumns = ["propertyBillId"],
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
