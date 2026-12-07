package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MadrasahClassEntity::class,
        StudentEntity::class,
        AttendanceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MadrasahDatabase : RoomDatabase() {
    abstract fun classDao(): MadrasahClassDao
    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var INSTANCE: MadrasahDatabase? = null

        fun getInstance(context: Context): MadrasahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MadrasahDatabase::class.java,
                    "madrasah_smart_contact.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
