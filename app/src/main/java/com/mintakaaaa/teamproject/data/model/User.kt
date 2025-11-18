package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    val contactText: String = "",
    val paymentText: String = "",
    val emailText: String = "",
)