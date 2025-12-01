package com.mintakaaaa.teamproject.data.cloud

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import kotlin.collections.maxByOrNull
import kotlin.collections.plus
import kotlin.io.outputStream
import kotlin.io.use
import kotlin.jvm.java

class BackupViewModel(private val repository: BackupRepository) : ViewModel() {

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

    // download backup to local file
    suspend fun downloadBackup(backup: BackupVersion, localFile: File): Boolean {
        return try {
            val bytes = repository.downloadBackupFile(backup.filePath)
            localFile.outputStream().use { it.write(bytes) }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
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

}


class BackupViewModelFactory(private val repository: BackupRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BackupViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BackupViewModel(repository) as T
        }
        throw kotlin.IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
