package com.mintakaaaa.teamproject.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.Repository

import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.launch

class LandlordViewModel(private val repository: Repository): ViewModel() {

    val allUsers = repository.getAllUsers()

    // We have no method to insert users... this is intentional!! If the app has only one
    // user then there should be no method to do this

    fun updateUser(user: User) = viewModelScope.launch { repository.updateUser(user) }

}


class LandlordViewModelFactory(private val repository: Repository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LandlordViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LandlordViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}