package com.mintakaaaa.teamproject.data.cloud

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.AppDatabase
import com.mintakaaaa.teamproject.Repository
import com.mintakaaaa.teamproject.viewmodels.LandlordViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.collections.maxByOrNull
import kotlin.collections.plus

class BackupViewModel(
    private val repository: BackupRepository,
    private val mainRepository: Repository
) : ViewModel() {

    private val _backups = MutableStateFlow<List<BackupVersion>>(emptyList())
    val backups: StateFlow<List<BackupVersion>> get() = _backups as StateFlow<List<BackupVersion>>

    fun loadUserBackups(userId: String) {
        viewModelScope.launch {
            try {
                val list = repository.getUserBackups(userId)
                _backups.value = list
            } catch (e: Exception) {
                Log.e("BackupViewModel", "Failed to load backups", e)
            }
        }
    }

    suspend fun getLatestBackup(userId: String): BackupVersion? {
        val userBackups = repository.getUserBackups(userId)
        return userBackups.maxByOrNull { it.createdAt } // assumes createdAt is comparable
    }

    fun uploadBackup(dbName: String, userId: String, title: String, description: String) {
        viewModelScope.launch {
            try {
                val backup = repository.uploadBackup(dbName, userId, title, description)
                _backups.value = _backups.value + backup // add backup to current backups state
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateBackupMetadata(updated: BackupVersion) {
        viewModelScope.launch {
            try {
                val newItem = repository.updateBackupMetadata(updated)

                //replace the item in the list
                _backups.value = _backups.value.map {
                    if (it.id == newItem.id) newItem else it
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteAllUserBackups(userId: String) {
        viewModelScope.launch {
            try {
                repository.deleteAllUserBackups(userId)
                _backups.value = emptyList() // clear the local state
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteBackup(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteBackupById(id)
                _backups.value = _backups.value.filterNot { it.id == id }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun restoreBackup(context: Context, backup: BackupVersion, landlordViewModel: LandlordViewModel) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val backupFile = File(context.filesDir, "${backup.userId}-selected-backup.db")
                val success = repository.downloadBackup(backup, backupFile)
                if (!success) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to download backup", Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }

                AppDatabase.getInstance(context).close() // close db while overwriting it

                val dbFile = context.getDatabasePath("landlord-db")
                backupFile.copyTo(dbFile, overwrite = true) // write to usual db from downloaded backup

                AppDatabase.resetInstance() // open up the db again and refresh all data
                val db = AppDatabase.getInstance(context)
                mainRepository.updateDAOSFromDb(db)
                landlordViewModel.refreshAllData() // basically hot reload

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Backup restored successfully", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to restore backup", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}


class BackupViewModelFactory(
    private val backupRepository: BackupRepository,
    private val mainRepository: Repository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BackupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BackupViewModel(backupRepository, mainRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}