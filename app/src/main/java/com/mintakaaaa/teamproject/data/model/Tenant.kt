package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Tenant(
    @PrimaryKey(autoGenerate = true) var id: Long = 0,
    var fullName: String,
    var email: String,
    var phone: Long,
    var notes: String? = null
)