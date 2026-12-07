package com.example.util

import com.example.data.local.MadrasahClassEntity
import com.example.data.local.StudentEntity

data class ImportedStudentRow(
    val className: String,
    val rollNumber: Int,
    val name: String,
    val guardianName: String,
    val phone: String
)

data class ParsedImportResult(
    val rows: List<ImportedStudentRow>,
    val skippedLines: Int
)

object CsvAndSheetHelper {

    /**
     * Converts a standard Google Sheets share/edit URL into a direct CSV export URL.
     * Supports /edit..., /view..., /pub?output=csv, and direct /export?format=csv URLs.
     */
    fun convertGoogleSheetUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return null

        // Already a direct CSV export or published CSV URL
        if (trimmed.contains("format=csv", ignoreCase = true) ||
            trimmed.contains("output=csv", ignoreCase = true)
        ) {
            return trimmed
        }

        // Standard Google Sheets URL: https://docs.google.com/spreadsheets/d/{ID}/edit...
        val idRegex = Regex("""docs\.google\.com/spreadsheets/d/([a-zA-Z0-9-_]+)""")
        val idMatch = idRegex.find(trimmed) ?: return null
        val sheetId = idMatch.groupValues[1]

        val gidRegex = Regex("""[?#&]gid=(\d+)""")
        val gidMatch = gidRegex.find(trimmed)
        val gidParam = gidMatch?.let { "&gid=${it.groupValues[1]}" } ?: ""

        return "https://docs.google.com/spreadsheets/d/$sheetId/export?format=csv$gidParam"
    }

    fun parseBulkRows(rawText: String, fixedClassName: String? = null): ParsedImportResult {
        val lines = rawText
            .replace("\uFEFF", "")
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (lines.isEmpty()) return ParsedImportResult(emptyList(), 0)

        val rows = mutableListOf<ImportedStudentRow>()
        var skipped = 0

        for ((index, line) in lines.withIndex()) {
            val delimiter = if (line.contains('\t')) '\t' else ','
            val cols = parseDelimitedLine(line, delimiter).map { it.trim() }

            if (index == 0 && isHeaderRow(cols)) {
                continue
            }

            val parsed = parseColumns(cols, fixedClassName)
            if (parsed != null) {
                rows.add(parsed)
            } else {
                skipped++
            }
        }

        return ParsedImportResult(rows = rows, skippedLines = skipped)
    }

    private fun isHeaderRow(cols: List<String>): Boolean {
        val joined = cols.joinToString(" ").lowercase()
        val hasNameOrRollHeader = joined.contains("রোল") ||
            joined.contains("roll") ||
            joined.contains("শিক্ষার্থীর নাম") ||
            joined.contains("student name") ||
            joined.contains("মোবাইল") ||
            joined.contains("phone") ||
            joined.contains("mobile") ||
            joined.contains("class") ||
            joined.contains("শ্রেণি")
        // Also ensure it doesn't accidentally look like a real student phone row
        val hasPhoneDigits = cols.any { col ->
            val eng = BengaliUtils.toEnglishDigits(col).filter { it.isDigit() }
            eng.length >= 10
        }
        return hasNameOrRollHeader && !hasPhoneDigits
    }

    private fun parseColumns(cols: List<String>, fixedClassName: String?): ImportedStudentRow? {
        return when {
            // 5+ columns: Class, Roll, Name, Guardian, Phone
            cols.size >= 5 -> {
                val className = cols[0].ifBlank { fixedClassName ?: return null }
                val roll = BengaliUtils.toEnglishDigits(cols[1]).filter { it.isDigit() }.toIntOrNull()
                    ?: return null
                val name = cols[2]
                val guardian = cols[3].ifBlank { "অভিভাবক" }
                val phone = BengaliUtils.normalizePhoneForDisplay(cols[4])
                if (name.isBlank() || phone.isBlank()) null
                else ImportedStudentRow(className, roll, name, guardian, phone)
            }
            // 4 columns:
            // If fixedClassName is provided -> Roll, Name, Guardian, Phone
            // If fixedClassName is null -> Class, Roll, Name, Phone (guardian defaults) or Roll, Name, Guardian, Phone (General class)
            cols.size == 4 -> {
                val col0IsRoll = BengaliUtils.toEnglishDigits(cols[0]).trim().all { it.isDigit() } &&
                    cols[0].isNotBlank()
                if (fixedClassName != null || col0IsRoll) {
                    val roll = BengaliUtils.toEnglishDigits(cols[0]).filter { it.isDigit() }.toIntOrNull()
                        ?: return null
                    val name = cols[1]
                    val guardian = cols[2].ifBlank { "অভিভাবক" }
                    val phone = BengaliUtils.normalizePhoneForDisplay(cols[3])
                    val targetClass = fixedClassName ?: "সাধারণ শ্রেণি"
                    if (name.isBlank() || phone.isBlank()) null
                    else ImportedStudentRow(targetClass, roll, name, guardian, phone)
                } else {
                    val className = cols[0]
                    val roll = BengaliUtils.toEnglishDigits(cols[1]).filter { it.isDigit() }.toIntOrNull()
                        ?: return null
                    val name = cols[2]
                    val phone = BengaliUtils.normalizePhoneForDisplay(cols[3])
                    if (className.isBlank() || name.isBlank() || phone.isBlank()) null
                    else ImportedStudentRow(className, roll, name, "অভিভাবক", phone)
                }
            }
            // 3 columns when fixedClassName provided: Roll, Name, Phone
            cols.size == 3 && fixedClassName != null -> {
                val roll = BengaliUtils.toEnglishDigits(cols[0]).filter { it.isDigit() }.toIntOrNull()
                    ?: return null
                val name = cols[1]
                val phone = BengaliUtils.normalizePhoneForDisplay(cols[2])
                if (name.isBlank() || phone.isBlank()) null
                else ImportedStudentRow(fixedClassName, roll, name, "অভিভাবক", phone)
            }
            else -> null
        }
    }

    fun parseDelimitedLine(line: String, delimiter: Char): List<String> {
        if (delimiter == '\t') {
            return line.split('\t')
        }
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    fun buildCsvExport(
        classes: List<MadrasahClassEntity>,
        students: List<StudentEntity>
    ): String {
        val classMap = classes.associateBy { it.id }
        val sb = StringBuilder()
        // UTF-8 BOM for clean Bengali display in Excel
        sb.append('\uFEFF')
        sb.append("শ্রেণি,রোল নং,শিক্ষার্থীর নাম,পিতার/অভিভাবকের নাম,মোবাইল নম্বর\n")
        val sortedStudents = students.sortedWith(
            compareBy<StudentEntity> { classMap[it.classId]?.sortOrder ?: Int.MAX_VALUE }
                .thenBy { it.classId }
                .thenBy { it.rollNumber }
        )
        for (student in sortedStudents) {
            val className = classMap[student.classId]?.name ?: ""
            sb.append(escapeCsv(className)).append(',')
            sb.append(student.rollNumber).append(',')
            sb.append(escapeCsv(student.name)).append(',')
            sb.append(escapeCsv(student.guardianName)).append(',')
            sb.append(escapeCsv(student.phone)).append('\n')
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
