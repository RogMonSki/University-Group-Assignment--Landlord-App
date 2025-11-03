package com.mintakaaaa.teamproject.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mintakaaaa.teamproject.data.BillDAO
import com.mintakaaaa.teamproject.data.Property
import com.mintakaaaa.teamproject.data.PropertyDAO
import com.mintakaaaa.teamproject.data.TenantDAO
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PropertyViewModel(private val propertyDao: PropertyDAO, private val billDao: BillDAO, private val tenantDao: TenantDAO): ViewModel() {
    fun addProperty(property: Property) = viewModelScope.launch {
        propertyDao.insertProperty(property)
    }

    fun getPropertyById(propertyId: Long, onResult: (Property?) -> Unit) = viewModelScope.launch {
        val property = propertyDao.getPropertyById(propertyId).first()
        onResult(property)
    }

    fun getAllProperties(onResult: (List<Property>) -> Unit) = viewModelScope.launch {
        val properties = propertyDao.getAllProperties()
        onResult(properties)
    }

    fun updateProperty(property: Property) = viewModelScope.launch {
        propertyDao.updateProperty(property)
    }
}