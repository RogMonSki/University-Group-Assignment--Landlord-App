package com.mintakaaaa.teamproject.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BillCompany(
    // i.e. energy, gas, water
    var billType: String,
    // i.e. the name of the bill company
    var billName: String,
    @PrimaryKey(autoGenerate = true) var billId: Long = 0
)