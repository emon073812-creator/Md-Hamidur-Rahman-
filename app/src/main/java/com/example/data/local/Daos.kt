package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MadrasahClassDao {
    @Query("SELECT * FROM madrasah_classes ORDER BY sortOrder ASC, id ASC")
    fun getAllClasses(): Flow<List<MadrasahClassEntity>>

    @Query("SELECT * FROM madrasah_classes ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllClassesOnce(): List<MadrasahClassEntity>

    @Query("SELECT COUNT(*) FROM madrasah_classes")
    suspend fun getClassCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(entity: MadrasahClassEntity): Long

    @Update
    suspend fun updateClass(entity: MadrasahClassEntity)

    @Query("DELETE FROM madrasah_classes WHERE id = :classId")
    suspend fun deleteClassById(classId: Long)

    @Query("DELETE FROM madrasah_classes")
    suspend fun deleteAllClasses()
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY rollNumber ASC, name ASC")
    fun getAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY classId ASC, rollNumber ASC, name ASC")
    suspend fun getAllStudentsOnce(): List<StudentEntity>

    @Query("SELECT * FROM students WHERE classId = :classId ORDER BY rollNumber ASC, name ASC")
    fun getStudentsByClass(classId: Long): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudentById(studentId: Long)

    @Query("DELETE FROM students WHERE classId = :classId")
    suspend fun deleteStudentsByClass(classId: Long)

    @Query("DELETE FROM students")
    suspend fun deleteAllStudents()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance")
    suspend fun getAllAttendanceOnce(): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(attendance: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<AttendanceEntity>)

    @Query("DELETE FROM attendance WHERE studentId = :studentId AND date = :date")
    suspend fun deleteForStudentAndDate(studentId: Long, date: String)

    @Query("DELETE FROM attendance")
    suspend fun deleteAllAttendance()
}
