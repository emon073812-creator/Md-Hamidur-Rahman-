package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.StudentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BengaliUtils {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = bnDigits.indexOf(ch)
            if (idx >= 0) {
                sb.append(('0'.code + idx).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun todayDateIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun todayDateBengaliDisplay(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        return toBengaliDigits(sdf.format(Date()))
    }

    fun normalizePhoneForDisplay(rawPhone: String): String {
        return toEnglishDigits(rawPhone).trim()
    }

    fun normalizePhoneForDial(rawPhone: String): String {
        val eng = toEnglishDigits(rawPhone).trim()
        val hasPlus = eng.startsWith("+")
        val digits = eng.filter { it.isDigit() }
        return if (hasPlus && digits.isNotEmpty()) "+$digits" else digits
    }

    /**
     * Converts Bangladeshi 11-digit numbers starting with 01 into 8801XXXXXXXXX for wa.me links.
     */
    fun formatWhatsAppNumber(rawPhone: String): String {
        val digits = toEnglishDigits(rawPhone).filter { it.isDigit() }
        return when {
            digits.startsWith("01") && digits.length == 11 -> "880${digits.substring(1)}"
            digits.startsWith("8801") && digits.length >= 13 -> digits
            digits.startsWith("1") && digits.length == 10 -> "880$digits"
            else -> digits
        }
    }

    fun buildGeneralGreeting(madrasahName: String, student: StudentEntity): String {
        val rollBn = toBengaliDigits(student.rollNumber)
        return "আসসালামু আলাইকুম, $madrasahName থেকে বলছি। আপনার সন্তান ${student.name} (রোল: $rollBn) এর বিষয়ে কথা ছিল।"
    }

    fun buildAbsenteeNotice(madrasahName: String, student: StudentEntity): String {
        val rollBn = toBengaliDigits(student.rollNumber)
        return "আসসালামু আলাইকুম, $madrasahName থেকে জানাচ্ছি যে আপনার সন্তান ${student.name} (রোল: $rollBn) আজ মাদ্রাসায় অনুপস্থিত।"
    }

    fun launchDialer(context: Context, phone: String): String? {
        val dialNumber = normalizePhoneForDial(phone)
        if (dialNumber.isEmpty()) return "সঠিক মোবাইল নম্বর পাওয়া যায়নি।"
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialNumber")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        } catch (_: ActivityNotFoundException) {
            "ফোন ডায়ালার অ্যাপ পাওয়া যায়নি।"
        }
    }

    fun launchWhatsApp(context: Context, phone: String, message: String): String? {
        val waNumber = formatWhatsAppNumber(phone)
        if (waNumber.isEmpty()) return "সঠিক মোবাইল নম্বর পাওয়া যায়নি।"
        val url = "https://wa.me/$waNumber?text=${Uri.encode(message)}"
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        } catch (_: ActivityNotFoundException) {
            "হোয়াটসঅ্যাপ বা ব্রাউজার খোলা যায়নি।"
        }
    }

    fun launchSms(context: Context, phone: String, message: String): String? {
        val smsNumber = normalizePhoneForDial(phone)
        if (smsNumber.isEmpty()) return "সঠিক মোবাইল নম্বর পাওয়া যায়নি।"
        return try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$smsNumber")).apply {
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        } catch (_: ActivityNotFoundException) {
            "এসএমএস অ্যাপ পাওয়া যায়নি।"
        }
    }
}
