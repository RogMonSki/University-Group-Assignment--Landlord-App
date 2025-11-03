package com.mintakaaaa.teamproject.data

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity
data class Property (
    // We only declare these two as the other important values will be stored in their own tables
    // connected via foreign keys (so as to keep in accordance with 3NF)
    val address: String,
    // Could have two different values for address and name
    val name: String,
    // Primary key last so that we don't need to specify it on creation
    @PrimaryKey(autoGenerate = true) val propertyId: Long = -1
)