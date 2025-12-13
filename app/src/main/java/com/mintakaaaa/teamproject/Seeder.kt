package com.mintakaaaa.teamproject

import com.mintakaaaa.teamproject.data.dao.BillCompanyDAO
import com.mintakaaaa.teamproject.data.dao.BillDAO
import com.mintakaaaa.teamproject.data.dao.PropertyDAO
import com.mintakaaaa.teamproject.data.dao.TenantBillDAO
import com.mintakaaaa.teamproject.data.dao.TenantDAO
import com.mintakaaaa.teamproject.data.model.Bill
import com.mintakaaaa.teamproject.data.model.BillCompany
import com.mintakaaaa.teamproject.data.model.Property
import com.mintakaaaa.teamproject.data.model.Tenant
import com.mintakaaaa.teamproject.data.model.User

class Seeder(private val db: AppDatabase) {
    suspend fun seed() {
        val userDao = db.userDAO()
        val billCompanyDao = db.billCompanyDAO()
        if (userDao.getUserCount() == 0) {
            userDao.addUser(
                User(
                    contactText = "Super effective contact details here :]",
                    paymentText = "Super easy payment information such as bank details :]",
                    emailText = ""
                )
            )

            val waterId = billCompanyDao.insertBill(BillCompany("Water", "Yorkshire Water"))
            val electricId = billCompanyDao.insertBill(BillCompany("Electric", "Octopus"))
            val gasId = billCompanyDao.insertBill(BillCompany("Gas", "British Gas"))
            val eonId = billCompanyDao.insertBill(BillCompany("Electric", "E.ON"))
            val internetId = billCompanyDao.insertBill(BillCompany("Internet", "BT"))



        }
    }


    private suspend fun seedPropertyWithTenants(propertyDao: PropertyDAO, tenantDao: TenantDAO): Long {
        val propertyId = propertyDao.insertProperty(Property(address = "1 Pisgah House Road",
            name = "cool house", latitude = 53.379258, longitude = -1.502270))

        tenantDao.insertTenant(
            Tenant(
                fullName = "John Doe",
                email = "john@gmail.com",
                phone = "249093534545",
                notes = "Very good tenant",
                propertyId = propertyId
            )
        )

        tenantDao.insertTenant(
            Tenant(
                fullName = "Jane Doe",
                email = "jane@gmail.com",
                phone = "2490909035",
                notes = "Always pay bills late",
                propertyId = propertyId
            )
        )
        return propertyId
    }

    private suspend fun seedBillsForProperty(propertyId: Long, billCompanyDao: BillCompanyDAO, billDao: BillDAO, tenantBillDAO: TenantBillDAO,tenantDao: TenantDAO) {
        // note: prepaid bills
        suspend fun createBillDueThisMonth(companyId: Long, amountPaid: Double) {
            val bill =  Bill(
                propertyId = propertyId,
                amountDue = 100.0,
                dueDate = 1764512161000L, // 30 nov 2025
                billCompanyId = companyId,
                amountPaid = amountPaid
            )


        }

        suspend fun createOverdueBill(companyId: Long, amountPaid: Double) {
            val bill = Bill(
                propertyId = propertyId,
                amountDue = 100.0,
                dueDate =  1764028800000L,
                billCompanyId = companyId,
                amountPaid = amountPaid
            )
            val billId= billDao.insertBill(bill)
            var tenants : List<Tenant> = emptyList()
            tenantDao.getTenantsOfProperty(propertyId).collect { tenant ->
                tenants =tenant
            }
            tenantBillDAO.addTenantBills(billId, tenants)

        }


        val waterId = billCompanyDao.insertBill(BillCompany("Water", "Yorkshire Water"))
        val electricId = billCompanyDao.insertBill(BillCompany("Electric", "Octopus"))
        val gasId = billCompanyDao.insertBill(BillCompany("Gas", "British Gas"))
        val eonId = billCompanyDao.insertBill(BillCompany("Electric", "E.ON"))
        val internetId = billCompanyDao.insertBill(BillCompany("Internet", "BT"))

//    createOverdueBill(eonId, 0.0)

    }

}