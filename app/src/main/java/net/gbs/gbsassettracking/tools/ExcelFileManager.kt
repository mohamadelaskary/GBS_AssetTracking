package net.gbs.gbsassettracking.tools

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

/**
 * Reads and creates Excel (.xlsx) files with multiple worksheets.
 * All file I/O runs on Dispatchers.IO — call from a coroutine scope.
 */
object ExcelFileManager {

    // ─────────────────────────────────────────────
    // DATA MODEL
    // ─────────────────────────────────────────────

    data class SheetData(
        val name: String,
        val headers: List<String>,
        val rows: List<List<String>>
    )

    data class WorkbookData(val sheets: List<SheetData>)

    // ─────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────

    /**
     * Reads an Excel file from a URI (returned by file picker / SAF).
     * Returns a WorkbookData with all sheets, or throws on failure.
     */
    suspend fun readFromUri(context: Context, uri: Uri): WorkbookData = withContext(Dispatchers.IO) {
        val inputStream: InputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Cannot open URI: $uri")

        inputStream.use { stream ->
            val workbook: Workbook = WorkbookFactory.create(stream)
            val sheets = mutableListOf<SheetData>()

            for (i in 0 until workbook.numberOfSheets) {
                val sheet = workbook.getSheetAt(i)
                val sheetName = workbook.getSheetName(i)
                val allRows = mutableListOf<List<String>>()

                for (row in sheet) {
                    val cells = (0 until row.lastCellNum).map { colIdx ->
                        val cell = row.getCell(colIdx, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                        cellToString(cell)
                    }
                    allRows.add(cells)
                }

                val headers = allRows.firstOrNull() ?: emptyList()
                val dataRows = if (allRows.size > 1) allRows.drop(1) else emptyList()

                sheets.add(SheetData(sheetName, headers, dataRows))
            }

            workbook.close()
            WorkbookData(sheets)
        }
    }

    // ─────────────────────────────────────────────
    // CREATE & SAVE
    // ─────────────────────────────────────────────

    /**
     * Creates an Excel workbook from [workbookData] and saves it to Downloads.
     *
     * - Android 10+ (API 29+): Uses MediaStore (scoped storage) — no WRITE permission needed.
     * - Android 9-  (API 28-): Writes directly to Environment.DIRECTORY_DOWNLOADS.
     *
     * @param fileName e.g. "report.xlsx" (no path, just the name)
     * @return the Uri of the saved file, or null on failure
     */
    suspend fun saveToDownloads(
        context: Context,
        workbookData: WorkbookData,
        fileName: String
    ): Uri? = withContext(Dispatchers.IO) {

        val workbook = buildWorkbook(workbookData)

        return@withContext try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveViaMediaStore(context, workbook, fileName)
            } else {
                saveToLegacyDownloads(context, workbook, fileName)
            }
        } catch (e: Exception) {
            android.util.Log.e("ExcelFileManager", "Error saving to downloads", e)
            null
        } finally {
            try { workbook.close() } catch (e: Exception) {}
        }
    }

    /**
     * Saves to a URI that was returned by a SAF create-document intent.
     * Use this when the user picked a save location via ACTION_CREATE_DOCUMENT.
     */
    suspend fun saveToUri(
        context: Context,
        workbookData: WorkbookData,
        uri: Uri
    ) = withContext(Dispatchers.IO) {
        val workbook = buildWorkbook(workbookData)
        val outputStream: OutputStream = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Cannot open output stream for URI")
        outputStream.use { workbook.write(it) }
        workbook.close()
    }

    // ─────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────

    private fun buildWorkbook(data: WorkbookData): XSSFWorkbook {
        val workbook = XSSFWorkbook()

        // Header cell style
        val headerStyle: CellStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.DARK_BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            val font = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 12
            }
            setFont(font)
            alignment = HorizontalAlignment.CENTER
        }

        // Data cell style (alternating row coloring done below)
        val dataStyle: CellStyle = workbook.createCellStyle().apply {
            val font = workbook.createFont().apply { fontHeightInPoints = 11 }
            setFont(font)
        }

        val altRowStyle: CellStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.LIGHT_CORNFLOWER_BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            val font = workbook.createFont().apply { fontHeightInPoints = 11 }
            setFont(font)
        }

        for (sheetData in data.sheets) {
            val sheet: Sheet = workbook.createSheet(sheetData.name)

            // Header row
            if (sheetData.headers.isNotEmpty()) {
                val headerRow = sheet.createRow(0)
                sheetData.headers.forEachIndexed { col, title ->
                    val cell = headerRow.createCell(col)
                    cell.setCellValue(title)
                    cell.cellStyle = headerStyle
                }
                // Freeze the header row
                sheet.createFreezePane(0, 1)
            }

            // Data rows
            sheetData.rows.forEachIndexed { rowIdx, rowData ->
                val row = sheet.createRow(rowIdx + 1) // +1 for header
                val style = if (rowIdx % 2 == 0) dataStyle else altRowStyle
                rowData.forEachIndexed { col, value ->
                    val cell = row.createCell(col)
                    // Try to store as number if possible
                    val number = value.toDoubleOrNull()
                    if (number != null) cell.setCellValue(number)
                    else cell.setCellValue(value)
                    cell.cellStyle = style
                }
            }

            // Set column widths (autoSizeColumn is disabled on Android because it requires AWT)
            if (sheetData.headers.isNotEmpty()) {
                for (col in sheetData.headers.indices) {
                    // Set a reasonable default width (e.g., 20 characters)
                    // 1 unit of column width is 1/256th of a character width
                    sheet.setColumnWidth(col, 20 * 256)
                }
            }
        }

        return workbook
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveViaMediaStore(
        context: Context,
        workbook: XSSFWorkbook,
        fileName: String
    ): Uri? {
        val resolver = context.contentResolver

        // On some devices/versions, overwriting works better if we try to delete the existing entry first
        // though it might fail if the file wasn't created by this app instance.
        try {
            val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf(fileName)
            resolver.delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI, selection, selectionArgs)
        } catch (e: Exception) {
            // Ignore failure to delete existing file
        }

        val contentValues = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            ?: return null

        resolver.openOutputStream(uri)?.use { stream ->
            workbook.write(stream)
        }
        return uri
    }

    private fun saveToLegacyDownloads(
        context: Context,
        workbook: XSSFWorkbook,
        fileName: String
    ): Uri? {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) {
            if (!downloadsDir.mkdirs()) {
                android.util.Log.e("ExcelFileManager", "Failed to create downloads directory")
            }
        }

        val file = File(downloadsDir, fileName)
        // If file exists, try to delete it to handle permission/overwrite issues
        if (file.exists()) {
            file.delete()
        }
        
        FileOutputStream(file).use { stream ->
            workbook.write(stream)
        }
        return Uri.fromFile(file)
    }

    private fun cellToString(cell: Cell): String {
        return when (cell.cellType) {
            CellType.STRING  -> cell.stringCellValue
            CellType.NUMERIC -> {
                val num = cell.numericCellValue
                if (num == Math.floor(num)) num.toLong().toString() else num.toString()
            }
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> {
                try { cell.numericCellValue.toString() }
                catch (e: Exception) { cell.stringCellValue }
            }
            else -> ""
        }
    }
}