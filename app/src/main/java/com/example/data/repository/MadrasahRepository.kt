package com.example.data.repository

import com.example.data.local.AppSettings
import com.example.data.local.AttendanceEntity
import com.example.data.local.MadrasahClassEntity
import com.example.data.local.MadrasahDatabase
import com.example.data.local.SettingsStore
import com.example.data.local.StudentEntity
import com.example.data.model.ActionResult
import com.example.data.model.AttendanceStatus
import com.example.data.model.BackupAttendanceDto
import com.example.data.model.BackupClassDto
import com.example.data.model.BackupPayload
import com.example.data.model.BackupStudentDto
import com.example.util.BengaliUtils
import com.example.util.CsvAndSheetHelper
import com.example.util.ImportedStudentRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class MadrasahRepository(
    private val database: MadrasahDatabase,
    private val settingsStore: SettingsStore
) {
    private val classDao = database.classDao()
    private val studentDao = database.studentDao()
    private val attendanceDao = database.attendanceDao()

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val classesFlow: Flow<List<MadrasahClassEntity>> = classDao.getAllClasses()
    val studentsFlow: Flow<List<StudentEntity>> = studentDao.getAllStudents()
    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow

    fun attendanceForDateFlow(date: String): Flow<List<AttendanceEntity>> =
        attendanceDao.getAttendanceByDate(date)

    suspend fun seedSampleDataIfNeeded() {
        val settings = settingsStore.getCurrentSettings()
        if (settings.isSeeded) return
        if (classDao.getClassCount() > 0) {
            settingsStore.markSeeded()
            return
        }

        val nuraniId = classDao.insertClass(MadrasahClassEntity(name = "নূরানী বিভাগ", sortOrder = 1))
        val nazeraId = classDao.insertClass(MadrasahClassEntity(name = "নাজেরা বিভাগ", sortOrder = 2))
        val hifzId = classDao.insertClass(MadrasahClassEntity(name = "হিফজ বিভাগ", sortOrder = 3))
        val kitabId = classDao.insertClass(MadrasahClassEntity(name = "কিতাব বিভাগ", sortOrder = 4))

        val sampleStudents = listOf(
            // নূরানী বিভাগ
            StudentEntity(classId = nuraniId, rollNumber = 1, name = "মুহাম্মাদ ইয়াসিন", guardianName = "মাওলানা আব্দুর রহমান", phone = "01711234561"),
            StudentEntity(classId = nuraniId, rollNumber = 2, name = "আব্দুল্লাহ আল মামুন", guardianName = "মোঃ রফিকুল ইসলাম", phone = "01812345672"),
            StudentEntity(classId = nuraniId, rollNumber = 3, name = "তানভীর আহমাদ", guardianName = "হাজী নূরুল ইসলাম", phone = "01913456783"),
            StudentEntity(classId = nuraniId, rollNumber = 4, name = "জুনায়েদ হাসান", guardianName = "মোঃ কামরুল হাসান", phone = "01614567894"),
            StudentEntity(classId = nuraniId, rollNumber = 5, name = "সাফওয়ান হোসাইন", guardianName = "মোঃ মাহবুবুর রহমান", phone = "01715678905"),

            // নাজেরা বিভাগ
            StudentEntity(classId = nazeraId, rollNumber = 1, name = "আহমাদ উল্লাহ", guardianName = "মোঃ সাইফুল ইসলাম", phone = "01721234566"),
            StudentEntity(classId = nazeraId, rollNumber = 2, name = "মুস্তাকিম বিল্লাহ", guardianName = "মোঃ দেলোয়ার হোসেন", phone = "01822345677"),
            StudentEntity(classId = nazeraId, rollNumber = 3, name = "ইব্রাহিম খলিল", guardianName = "মাওলানা জাকির হোসেন", phone = "01923456788"),
            StudentEntity(classId = nazeraId, rollNumber = 4, name = "সিয়াম উদ্দিন", guardianName = "মোঃ আনোয়ার হোসেন", phone = "01524567899"),
            StudentEntity(classId = nazeraId, rollNumber = 5, name = "রায়হান কবির", guardianName = "মোঃ ফজলুল করিম", phone = "01725678910"),

            // হিফজ বিভাগ
            StudentEntity(classId = hifzId, rollNumber = 1, name = "হাফেজ আবু বকর", guardianName = "মোঃ শহীদুল ইসলাম", phone = "01731234511"),
            StudentEntity(classId = hifzId, rollNumber = 2, name = "ওমর ফারুক", guardianName = "মোঃ নজরুল ইসলাম", phone = "01832345612"),
            StudentEntity(classId = hifzId, rollNumber = 3, name = "হামজা ইবনে তারেক", guardianName = "মোঃ তারেক আজিজ", phone = "01933456713"),
            StudentEntity(classId = hifzId, rollNumber = 4, name = "সালেহ আহমাদ", guardianName = "মাওলানা ইদ্রিস আলী", phone = "01634567814"),
            StudentEntity(classId = hifzId, rollNumber = 5, name = "তাওহীদুল ইসলাম", guardianName = "মোঃ মোশাররফ হোসেন", phone = "01735678915"),

            // কিতাব বিভাগ
            StudentEntity(classId = kitabId, rollNumber = 1, name = "মুফতি সাদমান সাকিব", guardianName = "মাওলানা ইউসুফ আলী", phone = "01741234521"),
            StudentEntity(classId = kitabId, rollNumber = 2, name = "মাহমুদুল হাসান", guardianName = "মোঃ আবুল কালাম", phone = "01842345622"),
            StudentEntity(classId = kitabId, rollNumber = 3, name = "নোমান বিন আজাদ", guardianName = "মোঃ আবুল কালাম আজাদ", phone = "01943456723"),
            StudentEntity(classId = kitabId, rollNumber = 4, name = "আরিফুল ইসলাম", guardianName = "মোঃ শফিকুল ইসলাম", phone = "01744567824"),
            StudentEntity(classId = kitabId, rollNumber = 5, name = "হাসান আল বান্না", guardianName = "হাফেজ আব্দুল কাদের", phone = "01545678925")
        )

        studentDao.insertStudents(sampleStudents)

        // Seed realistic today's attendance so Absentee tab & summaries work immediately on first launch
        val insertedStudents = studentDao.getAllStudentsOnce()
        val today = BengaliUtils.todayDateIso()
        val sampleAttendance = mutableListOf<AttendanceEntity>()
        val nuraniStudents = insertedStudents.filter { it.classId == nuraniId }
        val hifzStudents = insertedStudents.filter { it.classId == hifzId }

        nuraniStudents.forEachIndexed { index, student ->
            val status = if (index == 2) AttendanceStatus.ABSENT.raw else AttendanceStatus.PRESENT.raw
            sampleAttendance.add(AttendanceEntity(studentId = student.id, date = today, status = status))
        }
        hifzStudents.forEachIndexed { index, student ->
            if (index <= 2) {
                val status = if (index == 1) AttendanceStatus.ABSENT.raw else AttendanceStatus.PRESENT.raw
                sampleAttendance.add(AttendanceEntity(studentId = student.id, date = today, status = status))
            }
        }
        attendanceDao.upsertAll(sampleAttendance)
        settingsStore.markSeeded()
    }

    suspend fun addClass(name: String): ActionResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return ActionResult.Error("শ্রেণির নাম লিখুন।")
        val existing = classDao.getAllClassesOnce()
        if (existing.any { it.name.equals(trimmed, ignoreCase = true) }) {
            return ActionResult.Error("এই নামে একটি শ্রেণি আগে থেকেই আছে।")
        }
        val maxOrder = existing.maxOfOrNull { it.sortOrder } ?: 0
        classDao.insertClass(MadrasahClassEntity(name = trimmed, sortOrder = maxOrder + 1))
        return ActionResult.Success("'$trimmed' শ্রেণি যোগ করা হয়েছে।")
    }

    suspend fun renameClass(classEntity: MadrasahClassEntity, newName: String): ActionResult {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return ActionResult.Error("শ্রেণির নাম খালি রাখা যাবে না।")
        classDao.updateClass(classEntity.copy(name = trimmed))
        return ActionResult.Success("শ্রেণির নাম আপডেট হয়েছে।")
    }

    suspend fun deleteClass(classId: Long): ActionResult {
        classDao.deleteClassById(classId)
        return ActionResult.Success("শ্রেণি ও এর সকল শিক্ষার্থী মুছে ফেলা হয়েছে।")
    }

    suspend fun upsertStudent(
        id: Long = 0,
        classId: Long,
        rollNumber: Int,
        name: String,
        guardianName: String,
        phone: String
    ): ActionResult {
        if (rollNumber <= 0) return ActionResult.Error("সঠিক রোল নম্বর দিন।")
        if (name.isBlank()) return ActionResult.Error("শিক্ষার্থীর নাম লিখুন।")
        val cleanPhone = BengaliUtils.normalizePhoneForDisplay(phone)
        if (cleanPhone.filter { it.isDigit() }.length < 6) {
            return ActionResult.Error("সঠিক মোবাইল নম্বর দিন।")
        }
        val cleanGuardian = guardianName.trim().ifBlank { "অভিভাবক" }
        val entity = StudentEntity(
            id = id,
            classId = classId,
            rollNumber = rollNumber,
            name = name.trim(),
            guardianName = cleanGuardian,
            phone = cleanPhone
        )
        if (id == 0L) {
            studentDao.insertStudent(entity)
            return ActionResult.Success("নতুন শিক্ষার্থী যোগ করা হয়েছে।")
        } else {
            studentDao.updateStudent(entity)
            return ActionResult.Success("শিক্ষার্থীর তথ্য আপডেট হয়েছে।")
        }
    }

    suspend fun deleteStudent(studentId: Long): ActionResult {
        studentDao.deleteStudentById(studentId)
        return ActionResult.Success("শিক্ষার্থীর তথ্য মুছে ফেলা হয়েছে।")
    }

    suspend fun markAttendance(studentId: Long, date: String, status: AttendanceStatus) {
        attendanceDao.upsertAttendance(
            AttendanceEntity(
                studentId = studentId,
                date = date,
                status = status.raw
            )
        )
    }

    suspend fun markAllPresentInClass(classId: Long, date: String) {
        val students = studentDao.getAllStudentsOnce().filter { it.classId == classId }
        val records = students.map {
            AttendanceEntity(
                studentId = it.id,
                date = date,
                status = AttendanceStatus.PRESENT.raw
            )
        }
        if (records.isNotEmpty()) {
            attendanceDao.upsertAll(records)
        }
    }

    suspend fun bulkImportRows(rows: List<ImportedStudentRow>): ActionResult {
        if (rows.isEmpty()) {
            return ActionResult.Error("কোনো সঠিক তথ্য পাওয়া যায়নি। ফরম্যাট: রোল, নাম, পিতার নাম, মোবাইল")
        }
        val existingClasses = classDao.getAllClassesOnce().toMutableList()
        var nextOrder = (existingClasses.maxOfOrNull { it.sortOrder } ?: 0) + 1
        val classIdByName = existingClasses.associate { it.name.trim() to it.id }.toMutableMap()

        val existingStudents = studentDao.getAllStudentsOnce()
        val existingKeys = existingStudents.associateBy { "${it.classId}_${it.rollNumber}" }.toMutableMap()

        val toInsert = mutableListOf<StudentEntity>()
        var updatedCount = 0

        for (row in rows) {
            val cleanClass = row.className.trim()
            val classId = classIdByName[cleanClass] ?: run {
                val newId = classDao.insertClass(
                    MadrasahClassEntity(name = cleanClass, sortOrder = nextOrder++)
                )
                classIdByName[cleanClass] = newId
                newId
            }

            val key = "${classId}_${row.rollNumber}"
            val existing = existingKeys[key]
            if (existing != null) {
                studentDao.updateStudent(
                    existing.copy(
                        name = row.name,
                        guardianName = row.guardianName,
                        phone = row.phone
                    )
                )
                updatedCount++
            } else {
                toInsert.add(
                    StudentEntity(
                        classId = classId,
                        rollNumber = row.rollNumber,
                        name = row.name,
                        guardianName = row.guardianName,
                        phone = row.phone
                    )
                )
            }
        }

        if (toInsert.isNotEmpty()) {
            studentDao.insertStudents(toInsert)
        }
        val total = toInsert.size + updatedCount
        return ActionResult.Success(
            "মোট ${BengaliUtils.toBengaliDigits(total)} জন শিক্ষার্থীর তথ্য ইমপোর্ট হয়েছে।"
        )
    }

    suspend fun syncFromGoogleSheet(rawUrl: String): ActionResult {
        val csvUrl = CsvAndSheetHelper.convertGoogleSheetUrl(rawUrl)
            ?: return ActionResult.Error("সঠিক গুগল শিট লিংক দিন (https://docs.google.com/spreadsheets/d/...)।")

        settingsStore.updateGoogleSheetUrl(rawUrl)

        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(csvUrl)
                    .header("User-Agent", "MadrasahSmartContact/1.0")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (response.code == 401 || response.code == 403) {
                        return@withContext ActionResult.Error(
                            "শিটটি অ্যাক্সেস করা যায়নি! গুগল শিটে Share -> 'Anyone with the link can view' (যে কেউ লিংকের মাধ্যমে দেখতে পারবেন) সেট করুন।"
                        )
                    }
                    if (!response.isSuccessful) {
                        return@withContext ActionResult.Error(
                            "গুগল শিট থেকে ডাটা আনা যায়নি (কোড: ${BengaliUtils.toBengaliDigits(response.code)})।"
                        )
                    }

                    val contentType = response.header("Content-Type").orEmpty()
                    val body = response.body?.string().orEmpty()

                    if (contentType.contains("text/html", ignoreCase = true) ||
                        body.trimStart().startsWith("<!DOCTYPE html", ignoreCase = true) ||
                        body.trimStart().startsWith("<html", ignoreCase = true) ||
                        body.contains("accounts.google.com", ignoreCase = true)
                    ) {
                        return@withContext ActionResult.Error(
                            "শিটটি সর্বজনীন নয়! গুগল শিটে Share -> 'Anyone with the link can view' চালু করে আবার চেষ্টা করুন।"
                        )
                    }

                    val parsed = CsvAndSheetHelper.parseBulkRows(body)
                    if (parsed.rows.isEmpty()) {
                        return@withContext ActionResult.Error(
                            "শিটে সঠিক শিক্ষার্থী কলাম পাওয়া যায়নি। কলাম ক্রম: শ্রেণি, রোল, শিক্ষার্থীর নাম, পিতার নাম, মোবাইল।"
                        )
                    }

                    bulkImportRows(parsed.rows)
                }
            } catch (_: IOException) {
                ActionResult.Error("ইন্টারনেট সংযোগ পরীক্ষা করুন। গুগল শিটের সাথে সংযোগ করা যায়নি।")
            } catch (e: Exception) {
                ActionResult.Error("সিঙ্ক ব্যর্থ হয়েছে: ${e.localizedMessage ?: "অজানা ত্রুটি"}")
            }
        }
    }

    suspend fun updateMadrasahName(name: String): ActionResult {
        if (name.isBlank()) return ActionResult.Error("মাদ্রাসার নাম লিখুন।")
        settingsStore.updateMadrasahName(name)
        return ActionResult.Success("মাদ্রাসার নাম সংরক্ষিত হয়েছে।")
    }

    suspend fun updateAdminPin(newPin: String): ActionResult {
        val engPin = BengaliUtils.toEnglishDigits(newPin).trim()
        if (engPin.length != 4 || !engPin.all { it.isDigit() }) {
            return ActionResult.Error("৪ সংখ্যার ইংরেজি বা বাংলা ডিজিট দিয়ে পিন দিন।")
        }
        settingsStore.updateAdminPin(engPin)
        return ActionResult.Success("অ্যাডমিন পিন পরিবর্তন হয়েছে।")
    }

    suspend fun exportJsonString(): String {
        val settings = settingsStore.getCurrentSettings()
        val classes = classDao.getAllClassesOnce()
        val students = studentDao.getAllStudentsOnce()
        val attendance = attendanceDao.getAllAttendanceOnce()

        val payload = BackupPayload(
            exportedAt = BengaliUtils.todayDateIso(),
            madrasahName = settings.madrasahName,
            classes = classes.map { BackupClassDto(it.id, it.name, it.sortOrder) },
            students = students.map {
                BackupStudentDto(it.id, it.classId, it.rollNumber, it.name, it.guardianName, it.phone)
            },
            attendance = attendance.map {
                BackupAttendanceDto(it.studentId, it.date, it.status)
            }
        )
        return json.encodeToString(payload)
    }

    suspend fun exportCsvString(): String {
        val classes = classDao.getAllClassesOnce()
        val students = studentDao.getAllStudentsOnce()
        return CsvAndSheetHelper.buildCsvExport(classes, students)
    }

    suspend fun importJsonString(rawJson: String): ActionResult {
        return try {
            val payload = json.decodeFromString<BackupPayload>(rawJson)
            if (payload.classes.isEmpty()) {
                return ActionResult.Error("ব্যাকআপ ফাইলে কোনো শ্রেণির তথ্য পাওয়া যায়নি।")
            }

            attendanceDao.deleteAllAttendance()
            studentDao.deleteAllStudents()
            classDao.deleteAllClasses()

            if (payload.madrasahName.isNotBlank()) {
                settingsStore.updateMadrasahName(payload.madrasahName)
            }

            val oldToNewClassId = mutableMapOf<Long, Long>()
            for ((idx, cls) in payload.classes.withIndex()) {
                val newId = classDao.insertClass(
                    MadrasahClassEntity(
                        name = cls.name,
                        sortOrder = if (cls.sortOrder > 0) cls.sortOrder else idx + 1
                    )
                )
                oldToNewClassId[cls.id] = newId
            }

            val oldToNewStudentId = mutableMapOf<Long, Long>()
            for (st in payload.students) {
                val mappedClassId = oldToNewClassId[st.classId] ?: continue
                val newStudentId = studentDao.insertStudent(
                    StudentEntity(
                        classId = mappedClassId,
                        rollNumber = st.rollNumber,
                        name = st.name,
                        guardianName = st.guardianName,
                        phone = st.phone
                    )
                )
                oldToNewStudentId[st.id] = newStudentId
            }

            val attendanceRecords = payload.attendance.mapNotNull { att ->
                val mappedStudentId = oldToNewStudentId[att.studentId] ?: return@mapNotNull null
                AttendanceEntity(
                    studentId = mappedStudentId,
                    date = att.date,
                    status = att.status
                )
            }
            if (attendanceRecords.isNotEmpty()) {
                attendanceDao.upsertAll(attendanceRecords)
            }
            settingsStore.markSeeded()

            ActionResult.Success(
                "${BengaliUtils.toBengaliDigits(payload.classes.size)}টি শ্রেণি ও ${BengaliUtils.toBengaliDigits(payload.students.size)} জন শিক্ষার্থীর ব্যাকআপ রিস্টোর হয়েছে।"
            )
        } catch (_: Exception) {
            ActionResult.Error("সঠিক JSON ব্যাকআপ ফাইল নির্বাচন করুন। ফাইলটি পড়া যায়নি।")
        }
    }
}
