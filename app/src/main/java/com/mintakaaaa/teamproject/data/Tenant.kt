package com.mintakaaaa.teamproject.data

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
        onDelete = ForeignKey.CASCADE
    )]
)
data class Tenant(
    var tenantName: String,
    var propertyId: Long? = null,
    @PrimaryKey(autoGenerate = true) var tenantId: Long = 0,
)