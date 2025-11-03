package com.mintakaaaa.teamproject.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Junction
import androidx.room.Relation
import androidx.room.ForeignKey.Companion.CASCADE

// File to manage junction tables and relations between other databases

@Entity(primaryKeys = ["propertyId", "billId"], foreignKeys = [ForeignKey(
    entity = Property::class,
    parentColumns = ["propertyId"],
    childColumns = ["propertyId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
), ForeignKey(
    entity = Bill::class,
    parentColumns = ["billId"],
    childColumns = ["billId"],
    onDelete = CASCADE,
    onUpdate = CASCADE
)])
data class PropertyBillCrossRef(
    val propertyId: Long,
    val billId: Long
)

data class PropertyWithBills(
    @Embedded val property: Property,
    @Relation(
        parentColumn = "propertyId",
        entityColumn = "billId",
        associateBy = Junction(PropertyBillCrossRef::class)
    )
    val bills: List<Bill>
)