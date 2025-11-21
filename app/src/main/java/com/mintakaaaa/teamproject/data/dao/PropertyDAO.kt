package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.mintakaaaa.teamproject.data.model.Property
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDAO {
    @Insert
    suspend fun insertProperty(property: Property): Long

    @Update
    suspend fun updateProperty(property: Property): Int

    @Transaction
    suspend fun updateOrInsertProperty(property: Property) {
        // If no property could be updated,
        if (updateProperty(property) == 0) {
            // Then insert one
            insertProperty(property)
        }
    }

    @Delete
    suspend fun deleteProperty(property: Property)

    @Query("SELECT * FROM property")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE propertyId = :propertyId")
    fun getPropertyById(propertyId: Long): Flow<Property?>

    @Query("SELECT * FROM property WHERE name LIKE :propertyName")
    fun getPropertiesByName(propertyName: String): Flow<List<Property>>

    @Query("SELECT * FROM property WHERE address LIKE :propertyAddress")
    fun getPropertiesByAddress(propertyAddress: String): Flow<List<Property>>
}