package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(foreignKeys = [ForeignKey(
    entity = Property::class,
    parentColumns = ["propertyId"],
    childColumns = ["propertyId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
), ForeignKey(
    entity = BillCompany::class,
    parentColumns = ["billCompanyId"],
    childColumns = ["billCompanyId"],
    onDelete = CASCADE,
    onUpdate = CASCADE,
)],
    // Slight speed-up from indexing by propertyId and billId
    indices = [Index(value = ["propertyId", "billCompanyId"])])
data class Bill(
    var propertyId: Long,
    var billCompanyId: Long,
    // Amount that all the property's tenants need to have payed
    var amountDue: Double,

    val dueDate: Long, // epoch
    val amountPaid: Double = 0.0,
    val reminderDate: Long? = null,
    val continued: Boolean = false,
    val landlordPaid : Boolean = false,
    val issued: Boolean = false, // TODO: make clicking the email send button for issue bill issue the bill so set this to true!!

    val photoUri: String? = null,
    val notes: String = "",
    @PrimaryKey(autoGenerate = true)
    // Needed so that the tenants can reference it
    var billId: Long = 0
)