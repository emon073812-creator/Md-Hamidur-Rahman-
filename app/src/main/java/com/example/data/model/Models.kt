package com.example.data.model

import com.example.data.local.MadrasahClassEntity
import com.example.data.local.StudentEntity
import kotlinx.serialization.Serializable

enum class AttendanceStatus(val raw: String) {
    PRESENT("PRESENT"),
    ABSENT("ABSENT");

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus? = entries.find { it.raw == raw }
    }
}

data class ClassWithStats(
    val madrasahClass: MadrasahClassEntity,
    val studentCount: Int,
    val presentCount: Int,
    val absentCount: Int
)

data class StudentWithClass(
    val student: StudentEntity,
    val className: String,
    val todayStatus: AttendanceStatus? = null
)

data class AbsenteeGroup(
    val classId: Long,
    val className: String,
    val students: List<StudentEntity>
)

@Serializable
data class BackupClassDto(
    val id: Long,
    val name: String,
    val sortOrder: Int = 0
)

@Serializable
data class BackupStudentDto(
    val id: Long,
    val classId: Long,
    val rollNumber: Int,
    val name: String,
    val guardianName: String,
    val phone: String
)

@Serializable
data class BackupAttendanceDto(
    val studentId: Long,
    val date: String,
    val status: String
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: String,
    val madrasahName: String,
    val classes: List<BackupClassDto>,
    val students: List<BackupStudentDto>,
    val attendance: List<BackupAttendanceDto> = emptyList()
)

sealed interface ActionResult {
    data class Success(val message: String) : ActionResult
    data class Error(val message: String) : ActionResult
}
