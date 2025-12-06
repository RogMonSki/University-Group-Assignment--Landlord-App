package com.mintakaaaa.teamproject.data.dto

data class UnpaidTenant(
    val tenantId: Long,
    val fullName: String,
    val email: String,
    val totalOwed: Double
)
