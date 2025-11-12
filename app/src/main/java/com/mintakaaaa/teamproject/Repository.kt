package com.mintakaaaa.teamproject

import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.dao.PropertyBillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.dao.UserDAO
import com.mintakaaaa.teamproject.data.model.User
import kotlinx.coroutines.flow.Flow

// would make separate repositories for different things like payment, users, etc.
// for now just chucking everything in one
class Repository(
    private val userDao: UserDAO,
    private val tenantDao: TenantDAO,
    private val tenantBillDao: TenantBillDAO,
    private val propertyDao: PropertyDAO,
    private val propertyBillDao: PropertyBillDAO,
    private val billCompanyDao: BillCompanyDAO
) {

    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()

    suspend fun addUser(user: User) {
        userDao.addUser(user)
        // supabaseClient.insertUser(user) example of where API calls go... TODO much later
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }


}