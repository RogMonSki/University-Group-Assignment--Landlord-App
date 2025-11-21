package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BillCompany(
    // i.e. energy, gas, water
    var billType: String,
    // i.e. the name of the bill company
    var companyName: String,
    @PrimaryKey(autoGenerate = true) var billCompanyId: Long = 0
)