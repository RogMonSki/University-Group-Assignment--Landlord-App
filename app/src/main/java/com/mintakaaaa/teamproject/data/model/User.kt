package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Should this class reference the properties??? i.e. will the app have multiple local users?
// this should be discussed
@Entity
data class User(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    val contactText: String = "",
    val paymentText: String = "",
    val emailText: String = "",
)