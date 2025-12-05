package com.mintakaaaa.teamproject.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDAO {
    @Query("SELECT * FROM User LIMIT 1")
    fun getUser(): Flow<User>

    @Insert
    suspend fun addUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM user")
    fun getAllUsers(): Flow<List<User>>

    @Query("UPDATE User SET contactText = :newText WHERE userId = :id")
    suspend fun updateContactText(id: Long, newText: String)
    @Query("UPDATE User SET paymentText = :newText WHERE userId = :id")
    suspend fun updatePaymentText(id: Long, newText: String)

    @Query("SELECT COUNT(*) FROM User")
    suspend fun getUserCount(): Int


    @Query("UPDATE User SET autoBackupHour = :autoBackupHour, autoBackupMinute = :autoBackupMinute WHERE userId = :id")
    suspend fun updateAutoBackupTime(id: Long, autoBackupHour: Int, autoBackupMinute: Int)

    @Query("UPDATE User SET autoBackupsEnabled = :enabled WHERE userId = :id")
    suspend fun setAutoBackupEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE User SET autoBackupFrequency = :frequency WHERE userId = :id")
    suspend fun updateAutoBackupFrequency(id: Long, frequency: String)
}