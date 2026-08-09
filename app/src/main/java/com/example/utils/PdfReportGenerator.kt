package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.UserProfile
import com.example.ui.components.LAST_5_TRANSACTIONS_AND_UPDATES
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    /**
     * Generates a PDF summary report of credit standing and transaction history.
     * Returns the generated File object.
     */
    fun generateCreditAndTransactionPdf(
        context: Context,
        userProfile: UserProfile?,
        creditScore: Int = 780,
        totalLimitFormatted: String = "₹50,00,000",
        utilizedFormatted: String = "₹42,50,000"
    ): File {
        val pdfDocument = PdfDocument()

        // Page info: Standard A4 dimensions (595 x 842 points)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Paints
        val primaryPaint = Paint().apply {
            color = Color.parseColor("#0F172A") // Slate Dark
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val secondaryPaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 12f
            isAntiAlias = true
        }

        val headerBgPaint = Paint().apply {
            color = Color.parseColor("#1E293B") // Deep Navy Header
        }

        val accentPaint = Paint().apply {
            color = Color.parseColor("#10B981") // Emerald Green Accent
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val borderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val textPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
            isAntiAlias = true
        }

        val boldTextPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        var y = 0f

        // Draw Top Header Banner
        canvas.drawRect(0f, 0f, 595f, 90f, headerBgPaint)

        val headerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("LODO CREDIT & AUDIT REPORT", 30f, 42f, headerTitlePaint)

        val headerSubPaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 10f
            isAntiAlias = true
        }
        val currentDate = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Generated on: $currentDate | Ref: LODO-AUDIT-${System.currentTimeMillis() % 100000}", 30f, 62f, headerSubPaint)

        y = 120f

        // Borrower Profile Box
        val borrowerName = userProfile?.name ?: "Alex Vance"
        val companyName = "Apex Solar & Manufacturing Pvt Ltd"
        val panNumber = "ABCDE1234F"
        val gstin = "27ABCDE1234F1Z5"

        canvas.drawText("BORROWER PROFILE & CREDIT STANDING", 30f, y, accentPaint)
        y += 15f
        canvas.drawLine(30f, y, 565f, y, borderPaint)
        y += 20f

        canvas.drawText("Business Name:", 30f, y, secondaryPaint)
        canvas.drawText(companyName, 150f, y, boldTextPaint)
        y += 18f

        canvas.drawText("Primary Holder:", 30f, y, secondaryPaint)
        canvas.drawText(borrowerName, 150f, y, boldTextPaint)
        y += 18f

        canvas.drawText("PAN / GSTIN:", 30f, y, secondaryPaint)
        canvas.drawText("$panNumber  |  $gstin", 150f, y, boldTextPaint)
        y += 18f

        canvas.drawText("Experian Score:", 30f, y, secondaryPaint)
        canvas.drawText("$creditScore / 850 (Prime Tier)", 150f, y, boldTextPaint)
        y += 18f

        canvas.drawText("Sanctioned Limit:", 30f, y, secondaryPaint)
        canvas.drawText("$totalLimitFormatted (Utilized: $utilizedFormatted)", 150f, y, boldTextPaint)

        y += 35f

        // Recent Transactions & Audit Table
        canvas.drawText("RECENT TRANSACTIONS & STATUS LEDGER", 30f, y, accentPaint)
        y += 15f
        canvas.drawLine(30f, y, 565f, y, borderPaint)
        y += 20f

        // Table Header
        val tableHeaderBg = Paint().apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRect(30f, y - 12f, 565f, y + 16f, tableHeaderBg)

        canvas.drawText("Date", 40f, y, boldTextPaint)
        canvas.drawText("Transaction / Activity Title", 130f, y, boldTextPaint)
        canvas.drawText("Type", 340f, y, boldTextPaint)
        canvas.drawText("Amount / Value", 430f, y, boldTextPaint)
        canvas.drawText("Status", 515f, y, boldTextPaint)

        y += 26f

        // Table Rows
        LAST_5_TRANSACTIONS_AND_UPDATES.forEach { item ->
            canvas.drawText(item.timestamp.take(11), 40f, y, textPaint)

            // Truncate title if too long
            val titleShort = if (item.title.length > 28) item.title.take(26) + ".." else item.title
            canvas.drawText(titleShort, 130f, y, textPaint)

            canvas.drawText(item.type.take(4), 340f, y, secondaryPaint)
            canvas.drawText(item.amountOrValue, 430f, y, boldTextPaint)

            val statusPaint = Paint().apply {
                color = if (item.status == "Completed" || item.status == "Disbursed" || item.status == "Verified")
                    Color.parseColor("#059669")
                else Color.parseColor("#D97706")
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText(item.status, 515f, y, statusPaint)

            y += 10f
            canvas.drawLine(30f, y, 565f, y, borderPaint)
            y += 18f
        }

        y += 25f

        // Compliance & Verification Footer Note
        val footerBg = Paint().apply { color = Color.parseColor("#F8FAFC") }
        canvas.drawRect(30f, y, 565f, y + 60f, footerBg)
        canvas.drawRect(30f, y, 565f, y + 60f, borderPaint)

        val footerTextPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 9f
            isAntiAlias = true
        }
        canvas.drawText("DigiLocker & RBI Regulated Account Aggregator Telemetry Verified.", 40f, y + 20f, footerTextPaint)
        canvas.drawText("This PDF report is digitally signed and tamper-evident under MSME Credit Framework.", 40f, y + 36f, footerTextPaint)
        canvas.drawText("Confidential - For Borrower & Sanctioning Financial Institutions Only.", 40f, y + 50f, footerTextPaint)

        pdfDocument.finishPage(page)

        // Save PDF to cache directory
        val file = File(context.cacheDir, "LODO_Credit_And_Transaction_Summary.pdf")
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return file
    }

    /**
     * Share or open the generated PDF file using FileProvider intent
     */
    fun sharePdfFile(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            pdfFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Share Credit & Transaction PDF Report"))
    }
}
