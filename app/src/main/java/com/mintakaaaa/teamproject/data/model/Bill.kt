package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["propertyId"],
            childColumns = ["propertyId"],
            onDelete = CASCADE,
            onUpdate = CASCADE
        )
    ]
)
data class Bill(
    val propertyId: Long, // same bill can't go to many properties - only one...

    val supplierName: String,
    val billType: String,

    val amountDue: Double,
    val amountPaid: Double = 0.0,

    val dueDate: Long, // epoch? idk
    val reminderDate: Long? = null,

    val photoUri: String? = null,
    val notes: String? = null,

    @PrimaryKey(autoGenerate = true)
    var id: Long = 0
)