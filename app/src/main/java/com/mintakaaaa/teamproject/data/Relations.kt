package com.mintakaaaa.teamproject.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant

// File to manage junction tables and relations between other databases

@Entity(
    primaryKeys = ["tenantId", "propertyId"],
    foreignKeys = [
        ForeignKey(entity = Tenant::class,
            parentColumns = ["id"],
            childColumns = ["tenantId"],
            onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Property::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index(value = ["propertyId"]), Index(value = ["tenantId"])]
)
data class TenantProperty(
    val tenantId: Long,
    val propertyId: Long
)





@Entity(foreignKeys = [ForeignKey(
        entity = Property::class,
        parentColumns = ["id"],
        childColumns = ["propertyId"],
        onDelete = CASCADE,
        onUpdate = CASCADE
    ), ForeignKey(
        entity = Bill::class,
        parentColumns = ["id"],
        childColumns = ["billId"],
        onDelete = CASCADE,
        onUpdate = CASCADE,
    )],

    indices = [Index(value = ["propertyId", "billId"], unique = true)])
data class PropertyBill(
    var propertyId: Long,
    var billId: Long,
    // Amount that all the property's tenants need to have payed
//    var amountOwed: Double,
    @PrimaryKey(autoGenerate = true)

    var propertyBillId: Long = 0,
)

@Entity(primaryKeys = ["propertyBillId", "tenantId"], foreignKeys = [ForeignKey(
    entity = PropertyBill::class,
    parentColumns = ["propertyBillId"],
    childColumns = ["propertyBillId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
), ForeignKey(
    entity = Tenant::class,
    parentColumns = ["id"],
    childColumns = ["tenantId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
)])
data class TenantBill(
    // Needed so that the tenants can reference it
    var propertyBillId: Long,
    var tenantId: Long,
    // Amount that the single tenant has payed
    var amountPayed: Double
)