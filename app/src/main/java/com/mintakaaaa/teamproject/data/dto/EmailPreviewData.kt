package com.mintakaaaa.teamproject.data.dto

data class EmailPreviewData(
    val subjectLine: String,
    val amountDue: Double,
    val dueDate: Long,
    val paymentText: String,
    val contactText: String,
    val extraNotes: String
)
