package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// Tenants can only rent from one property at a time (might want to change this... worth a discussion)
@Entity(
    foreignKeys = [ForeignKey(
        entity = Property::class,
        parentColumns = ["propertyId"],
        childColumns = ["propertyId"],
        onUpdate = ForeignKey.CASCADE,
        // Do not delete a tenant just because their property has been deleted
        onDelete = ForeignKey.SET_NULL
    )]
)
data class Tenant(
    var fullName: String,
    var email: String,
    var phone: Long,
    var notes: String? = null,
    var propertyId: Long? = null,
    @PrimaryKey(autoGenerate = true) var tenantId: Long = 0,
)
