package com.wizhy.expensetracker.domain.usecase

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import java.io.OutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object ExportEngine {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

    fun generateCsv(
        transactions: List<TransactionEntity>,
        accountsById: Map<Long, AccountEntity>,
        categoriesById: Map<Long, CategoryEntity>,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Type,Description,Category,Account,DestinationAccount,Amount,Currency,Notes")
        for (tx in transactions) {
            val date = Instant.ofEpochMilli(tx.dateEpochMs).atZone(zoneId).format(dateFormatter)
            val cat = tx.categoryId?.let { categoriesById[it]?.name }.orEmpty()
            val acc = accountsById[tx.accountId]?.name.orEmpty()
            val dest = tx.destinationAccountId?.let { accountsById[it]?.name }.orEmpty()
            val formattedAmt = MoneyCalculator.format(tx.amountMinor, tx.currencyCode)
            sb.appendLine(
                listOf(
                    csvEscape(date),
                    csvEscape(tx.type.name),
                    csvEscape(tx.description),
                    csvEscape(cat),
                    csvEscape(acc),
                    csvEscape(dest),
                    csvEscape(formattedAmt),
                    csvEscape(tx.currencyCode),
                    csvEscape(tx.notes.orEmpty()),
                ).joinToString(","),
            )
        }
        return sb.toString()
    }

    fun writePdf(
        outputStream: OutputStream,
        transactions: List<TransactionEntity>,
        accountsById: Map<Long, AccountEntity>,
        categoriesById: Map<Long, CategoryEntity>,
        title: String = "Wizhy Expense — Transaction Report",
        zoneId: ZoneId = ZoneId.systemDefault(),
    ) {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val titlePaint = Paint().apply { textSize = 16f; isFakeBoldText = true }
        val headerPaint = Paint().apply { textSize = 10f; isFakeBoldText = true }
        val bodyPaint = Paint().apply { textSize = 10f }

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin + 12f

        canvas.drawText(title, margin, y, titlePaint)
        y += 22f
        canvas.drawText("Total Records: ${transactions.size}", margin, y, bodyPaint)
        y += 20f
        canvas.drawText("Date | Type | Description | Account | Amount", margin, y, headerPaint)
        y += 16f

        for (tx in transactions) {
            if (y > pageHeight - margin) {
                doc.finishPage(page)
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin + 12f
            }
            val date = Instant.ofEpochMilli(tx.dateEpochMs).atZone(zoneId).format(dateFormatter)
            val acc = accountsById[tx.accountId]?.name.orEmpty()
            val cat = tx.categoryId?.let { categoriesById[it]?.name } ?: "Transfer"
            val amt = MoneyCalculator.format(tx.amountMinor, tx.currencyCode)
            val line = "$date | ${tx.type.name} | ${tx.description.take(22)} | $cat ($acc) | $amt"
            canvas.drawText(line, margin, y, bodyPaint)
            y += 15f
        }

        doc.finishPage(page)
        doc.writeTo(outputStream)
        doc.close()
    }

    private fun csvEscape(value: String): String {
        val clean = value.replace("\r", " ").replace("\n", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }
}
