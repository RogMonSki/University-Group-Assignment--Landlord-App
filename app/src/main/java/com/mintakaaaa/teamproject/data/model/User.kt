package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Should this class reference the properties??? i.e. will the app have multiple local users?
// this should be discussed
@Entity
data class User(
    val contactText: String = "",
    val paymentText: String = "",
    val emailText: String = "",
    val autoBackupsEnabled: Boolean = false,
    val autoBackupHour: Int = 3, // 3 am...
    val autoBackupMinute: Int = 0, // o'clock
    val autoBackupFrequency: String = "Daily", // options range:daily, weekly, monthly
    @PrimaryKey(autoGenerate = true)
    var userId: Long = 0
)