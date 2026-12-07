package com.example

import com.example.data.local.StudentEntity
import com.example.util.BengaliUtils
import com.example.util.CsvAndSheetHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MadrasahUnitTest {

    @Test
    fun formatsBangladeshiNumberForWhatsApp() {
        assertEquals("8801712345678", BengaliUtils.formatWhatsAppNumber("01712345678"))
        assertEquals("8801819234567", BengaliUtils.formatWhatsAppNumber("01819-234567"))
        assertEquals("8801911223344", BengaliUtils.formatWhatsAppNumber("+8801911223344"))
        assertEquals("8801712345678", BengaliUtils.formatWhatsAppNumber("০১৭১২৩৪৫৬৭৮"))
    }

    @Test
    fun convertsBengaliAndEnglishDigits() {
        assertEquals("১২৩", BengaliUtils.toBengaliDigits(123))
        assertEquals("123", BengaliUtils.toEnglishDigits("১২৩"))
    }

    @Test
    fun buildsAbsenteeNoticeTemplate() {
        val student = StudentEntity(
            id = 1L,
            classId = 1L,
            rollNumber = 5,
            name = "তানভীর আহমাদ",
            guardianName = "হাজী নূরুল ইসলাম",
            phone = "01913456783"
        )
        val notice = BengaliUtils.buildAbsenteeNotice("দারুল উলুম মাদ্রাসা", student)
        assertEquals(
            "আসসালামু আলাইকুম, দারুল উলুম মাদ্রাসা থেকে জানাচ্ছি যে আপনার সন্তান তানভীর আহমাদ (রোল: ৫) আজ মাদ্রাসায় অনুপস্থিত।",
            notice
        )
    }

    @Test
    fun convertsGoogleSheetEditUrlToCsvExport() {
        val editUrl = "https://docs.google.com/spreadsheets/d/1AbCdEfGhIjKlMnOpQrStUvWxYz/edit?usp=sharing#gid=12345"
        assertEquals(
            "https://docs.google.com/spreadsheets/d/1AbCdEfGhIjKlMnOpQrStUvWxYz/export?format=csv&gid=12345",
            CsvAndSheetHelper.convertGoogleSheetUrl(editUrl)
        )
        assertNull(CsvAndSheetHelper.convertGoogleSheetUrl("not-a-url"))
    }

    @Test
    fun parsesBulkCsvAndTsvRowsWithHeader() {
        val csv = """
            রোল,শিক্ষার্থীর নাম,পিতার নাম,মোবাইল
            ১,আহমাদ হাসান,আব্দুর রহমান,01711223344
            2	ইয়াসিন আলী	রফিকুল ইসলাম	01811223344
        """.trimIndent()

        val result = CsvAndSheetHelper.parseBulkRows(csv, fixedClassName = "নূরানী বিভাগ")
        assertEquals(2, result.rows.size)
        assertEquals(1, result.rows[0].rollNumber)
        assertEquals("নূরানী বিভাগ", result.rows[0].className)
        assertEquals("আহমাদ হাসান", result.rows[0].name)
        assertEquals(2, result.rows[1].rollNumber)
        assertEquals("01811223344", result.rows[1].phone)
    }
}
