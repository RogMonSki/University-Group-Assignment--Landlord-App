package com.mintakaaaa.teamproject.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BillCompany(
    // i.e. energy, gas, water
    var billType: String,
    // i.e. the name of the bill company
    var companyName: String,
    @PrimaryKey(autoGenerate = true) var billId: Long = 0
)

// TODO:
// should we name this just Bill?
// company is just a string column in the bill table (the only values the user can enter for these
// would be specified by a dropdown in the UI