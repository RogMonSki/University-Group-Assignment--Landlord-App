package com.mintakaaaa.teamproject.helper

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.graphics.toColorInt

data class DashboardSummaryData(
    val propertyCount: Int,
    val tenantCount: Int,
    val overdueBills: Int,
    val billsDueThisMonth: Int,
    val receivedFromTenants: Double,
    val paidToSuppliers: Double,
    val netCashFlow: Double,
    val tenantsPaid: Int,
    val tenantsUnpaid: Int,
    val unpaidTenants: List<UnpaidTenantData>
)

data class UnpaidTenantData(
    val fullName: String,
    val totalOwed: Double
)

object PdfGenerator {

    fun generateDashboardPdf(context: Context, data: DashboardSummaryData): Boolean {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        drawDashboardContent(canvas, data, pageWidth)

        pdfDocument.finishPage(page)

        val success = savePdf(context, pdfDocument)
        pdfDocument.close()

        return success
    }

    private fun drawDashboardContent(canvas: Canvas, data: DashboardSummaryData, pageWidth: Int) {
        val titlePaint = Paint().apply {
            color = "#193371".toColorInt()
            textSize = 24f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val headerPaint = Paint().apply {
            color = "#193371".toColorInt()
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
            isAntiAlias = true
        }

        val boldTextPaint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val greenPaint = Paint().apply {
            color = "#1F4F14".toColorInt()
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val redPaint = Paint().apply {
            color = "#E42222".toColorInt()
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = "#E0E0E0".toColorInt()
            strokeWidth = 1f
        }

        val margin = 40f
        var yPos = 60f

        // Title
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        canvas.drawText("Dashboard Summary Report", margin, yPos, titlePaint)
        yPos += 25f
        canvas.drawText("Generated: $currentDate", margin, yPos, textPaint)
        yPos += 40f

        // Divider line
        canvas.drawLine(margin, yPos, pageWidth - margin, yPos, linePaint)
        yPos += 30f

        // KPI Section
        canvas.drawText("Key Performance Indicators", margin, yPos, headerPaint)
        yPos += 30f

        // Properties and Tenants
        canvas.drawText("Properties: ", margin, yPos, textPaint)
        canvas.drawText("${data.propertyCount}", margin + 80f, yPos, boldTextPaint)
        canvas.drawText("Tenants: ", margin + 200f, yPos, textPaint)
        canvas.drawText("${data.tenantCount}", margin + 260f, yPos, boldTextPaint)
        yPos += 25f

        // Bills info
        canvas.drawText("Overdue Bills: ", margin, yPos, textPaint)
        canvas.drawText("${data.overdueBills}", margin + 100f, yPos, redPaint)
        canvas.drawText("Bills Due This Month: ", margin + 200f, yPos, textPaint)
        canvas.drawText("${data.billsDueThisMonth}", margin + 340f, yPos, boldTextPaint)
        yPos += 40f

        // Cash Flow Section
        canvas.drawLine(margin, yPos, pageWidth - margin, yPos, linePaint)
        yPos += 30f

        canvas.drawText("Cash Flow Summary", margin, yPos, headerPaint)
        yPos += 30f

        canvas.drawText("Received from Tenants: ", margin, yPos, textPaint)
        canvas.drawText("£%.2f".format(data.receivedFromTenants), margin + 160f, yPos, greenPaint)
        yPos += 25f

        canvas.drawText("Paid to Suppliers: ", margin, yPos, textPaint)
        canvas.drawText("£%.2f".format(data.paidToSuppliers), margin + 130f, yPos, redPaint)
        yPos += 25f

        canvas.drawText("Net Cash Flow: ", margin, yPos, boldTextPaint)
        val netFlowPaint = if (data.netCashFlow >= 0) greenPaint else redPaint
        canvas.drawText("£%.2f".format(data.netCashFlow), margin + 110f, yPos, netFlowPaint)
        yPos += 40f

        // Tenant Payment Overview
        canvas.drawLine(margin, yPos, pageWidth - margin, yPos, linePaint)
        yPos += 30f

        canvas.drawText("Tenants Payment Overview", margin, yPos, headerPaint)
        yPos += 30f

        canvas.drawText("Tenants Paid: ", margin, yPos, textPaint)
        canvas.drawText("${data.tenantsPaid}", margin + 100f, yPos, greenPaint)
        canvas.drawText("Tenants Unpaid/Partial: ", margin + 200f, yPos, textPaint)
        canvas.drawText("${data.tenantsUnpaid}", margin + 360f, yPos, redPaint)
        yPos += 40f

        // Unpaid Tenants List
        if (data.unpaidTenants.isNotEmpty()) {
            canvas.drawLine(margin, yPos, pageWidth - margin, yPos, linePaint)
            yPos += 30f

            canvas.drawText("Tenants with Outstanding Payments", margin, yPos, headerPaint)
            yPos += 25f

            data.unpaidTenants.forEach { tenant ->
                if (yPos > 780f) return // Prevent overflow, could add more pages for large lists

                canvas.drawText("• ${tenant.fullName}", margin, yPos, textPaint)
                canvas.drawText("Owes: £%.2f".format(tenant.totalOwed), margin + 250f, yPos, redPaint)
                yPos += 20f
            }
        }

        // Footer
        yPos = 810f
        canvas.drawLine(margin, yPos, pageWidth - margin, yPos, linePaint)
        yPos += 15f
        val footerPaint = Paint().apply {
            color = Color.GRAY
            textSize = 10f
            isAntiAlias = true
        }
        canvas.drawText("Property Management App - Dashboard Summary", margin, yPos, footerPaint)
    }

    private fun savePdf(context: Context, pdfDocument: PdfDocument): Boolean {
        val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val timestamp = dateFormat.format(Date())
        val fileName = "DashboardSummary_$timestamp.pdf"

        return try {
            // Use MediaStore for Android 10+
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
            }

            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                contentValues
            )

            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    pdfDocument.writeTo(outputStream)
                }
                Toast.makeText(context, "PDF saved to Documents: $fileName", Toast.LENGTH_LONG).show()
                true
            } ?: run {
                Toast.makeText(context, "Failed to create PDF file", Toast.LENGTH_SHORT).show()
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            false
        }
    }
}

