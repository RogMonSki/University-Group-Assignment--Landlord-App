package com.mintakaaaa.teamproject.data

import androidx.room.Entity
import androidx.room.Junction
import androidx.room.PrimaryKey

@Entity
data class Bill(
    // i.e. energy, gas, water
    val billType: String,
    // i.e. the name of the bill company
    val billName: String,
    @PrimaryKey(autoGenerate = true) val billId: Long = -1
)