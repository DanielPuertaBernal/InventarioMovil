package com.inventario.religioso.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import androidx.core.content.FileProvider
import com.inventario.religioso.data.entities.Product
import com.inventario.religioso.data.entities.StockMovement
import com.itextpdf.text.*
import com.itextpdf.text.pdf.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val PRIMARY_COLOR = BaseColor(147, 112, 219)   // pastel purple
    private val HEADER_COLOR = BaseColor(230, 220, 250)
    private val ACCENT_COLOR = BaseColor(100, 75, 160)

    data class ReportOptions(
        val includeName: Boolean = true,
        val includeQuantity: Boolean = true,
        val includeCategory: Boolean = true,
        val includeSize: Boolean = true,
        val includeHistory: Boolean = false,
        val includeLowStock: Boolean = false,
        val categoryFilter: List<String> = emptyList()  // empty = all categories
    )

    fun generateInventoryReport(
        context: Context,
        products: List<Product>,
        movements: List<StockMovement>,
        options: ReportOptions,
        lowStockProducts: List<Product> = emptyList()
    ): File {
        val fileName = "reporte_inventario_${System.currentTimeMillis()}.pdf"
        val file = File(context.getExternalFilesDir("Documents"), fileName)
        file.parentFile?.mkdirs()

        val document = Document(PageSize.A4, 36f, 36f, 54f, 36f)
        PdfWriter.getInstance(document, FileOutputStream(file))
        document.open()

        addHeader(document, "Reporte de Inventario")
        addTimestamp(document)

        if (options.categoryFilter.isNotEmpty()) {
            val filterFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, ACCENT_COLOR)
            val cats = options.categoryFilter.joinToString(", ")
            document.add(Paragraph("Categorías: $cats", filterFont).apply {
                spacingAfter = 8f
            })
        }

        // ── Products table ────────────────────────────────────────────────────
        val columns = mutableListOf<String>()
        if (options.includeName) columns.add("Producto")
        if (options.includeCategory) columns.add("Categoría")
        if (options.includeSize) columns.add("Tamaño")
        if (options.includeQuantity) columns.add("Cantidad")

        if (columns.isNotEmpty()) {
            document.add(sectionTitle("Inventario General"))
            val table = PdfPTable(columns.size).apply { widthPercentage = 100f }
            columns.forEach { addHeaderCell(table, it) }
            products.forEach { p ->
                if (options.includeName) addCell(table, p.name)
                if (options.includeCategory) addCell(table, p.category)
                if (options.includeSize) addCell(table, p.size)
                if (options.includeQuantity) addQuantityCell(table, p.quantity)
            }
            document.add(table)
            document.add(Paragraph(" "))
        }

        // ── Low stock section ─────────────────────────────────────────────────
        if (options.includeLowStock && lowStockProducts.isNotEmpty()) {
            document.add(sectionTitle("⚠ Productos con Bajo Stock (< 5 unidades)"))
            val lowTable = PdfPTable(4).apply { widthPercentage = 100f }
            listOf("Producto", "Categoría", "Tamaño", "Cantidad").forEach {
                addHeaderCell(lowTable, it)
            }
            lowStockProducts.forEach { p ->
                addCell(lowTable, p.name)
                addCell(lowTable, p.category)
                addCell(lowTable, p.size)
                addQuantityCell(lowTable, p.quantity, alert = true)
            }
            document.add(lowTable)
            document.add(Paragraph(" "))
        }

        // ── Movement history ──────────────────────────────────────────────────
        if (options.includeHistory && movements.isNotEmpty()) {
            document.add(sectionTitle("Historial de Movimientos"))
            val histTable = PdfPTable(5).apply { widthPercentage = 100f }
            listOf("Fecha", "Producto", "Tipo", "Cantidad", "Notas").forEach {
                addHeaderCell(histTable, it)
            }
            movements.take(100).forEach { m ->
                addCell(histTable, dateFormat.format(Date(m.createdAt)))
                addCell(histTable, "${m.productName} (${m.size})")
                val typeCell = PdfPCell(Phrase(m.movementType, FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 9f,
                    if (m.movementType == "SALIDA") BaseColor.RED else BaseColor(0, 130, 0)
                ))).apply { horizontalAlignment = Element.ALIGN_CENTER; setPadding(6f) }
                histTable.addCell(typeCell)
                addCell(histTable, m.quantity.toString())
                addCell(histTable, m.notes.ifEmpty { "-" })
            }
            document.add(histTable)
        }

        addFooter(document)
        document.close()
        return file
    }

    fun generateLowStockReport(context: Context, products: List<Product>): File {
        val fileName = "bajo_stock_${System.currentTimeMillis()}.pdf"
        val file = File(context.getExternalFilesDir("Documents"), fileName)
        file.parentFile?.mkdirs()

        val document = Document(PageSize.A4, 36f, 36f, 54f, 36f)
        PdfWriter.getInstance(document, FileOutputStream(file))
        document.open()

        addHeader(document, "Reporte de Bajo Stock")
        addTimestamp(document)

        val warningFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f, BaseColor.RED)
        document.add(Paragraph("⚠ Se encontraron ${products.size} producto(s) con menos de 5 unidades.", warningFont))
        document.add(Paragraph(" "))

        val table = PdfPTable(4).apply { widthPercentage = 100f }
        listOf("Producto", "Categoría", "Tamaño", "Cantidad").forEach { addHeaderCell(table, it) }
        products.forEach { p ->
            addCell(table, p.name)
            addCell(table, p.category)
            addCell(table, p.size)
            addQuantityCell(table, p.quantity, alert = true)
        }
        document.add(table)
        addFooter(document)
        document.close()
        return file
    }

    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun addHeader(document: Document, title: String) {
        val titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20f, ACCENT_COLOR)
        val para = Paragraph(title, titleFont).apply {
            alignment = Element.ALIGN_CENTER
            spacingAfter = 8f
        }
        document.add(para)

        val separator = Paragraph("_".repeat(80)).apply {
            alignment = Element.ALIGN_CENTER
            spacingAfter = 8f
        }
        document.add(separator)
        document.add(Paragraph(" "))
    }
    private fun addTimestamp(document: Document) {
        val font = FontFactory.getFont(FontFactory.HELVETICA, 9f, BaseColor.GRAY)
        document.add(Paragraph("Generado: ${dateFormat.format(Date())}", font).apply {
            alignment = Element.ALIGN_RIGHT
            spacingAfter = 12f
        })
    }

    private fun sectionTitle(title: String): Paragraph {
        val font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13f, ACCENT_COLOR)
        return Paragraph(title, font).apply { spacingBefore = 12f; spacingAfter = 6f }
    }

    private fun addHeaderCell(table: PdfPTable, text: String) {
        val font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, BaseColor.WHITE)
        table.addCell(PdfPCell(Phrase(text, font)).apply {
            backgroundColor = PRIMARY_COLOR
            horizontalAlignment = Element.ALIGN_CENTER
            setPadding(8f)
        })
    }

    private fun addCell(table: PdfPTable, text: String) {
        val font = FontFactory.getFont(FontFactory.HELVETICA, 9f)
        table.addCell(PdfPCell(Phrase(text, font)).apply {
            setPadding(6f)
        })
    }

    private fun addQuantityCell(table: PdfPTable, quantity: Int, alert: Boolean = false) {
        val color = when {
            alert || quantity < 5 -> BaseColor.RED
            quantity < 10 -> BaseColor(200, 100, 0)
            else -> BaseColor(0, 130, 0)
        }
        val font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, color)
        table.addCell(PdfPCell(Phrase(quantity.toString(), font)).apply {
            horizontalAlignment = Element.ALIGN_CENTER
            setPadding(6f)
        })
    }

    private fun addFooter(document: Document) {
        document.add(Paragraph(" "))
        val font = FontFactory.getFont(FontFactory.HELVETICA, 8f, BaseColor.GRAY)
        document.add(Paragraph("Inventario Religioso — Reporte confidencial", font).apply {
            alignment = Element.ALIGN_CENTER
        })
    }
}
