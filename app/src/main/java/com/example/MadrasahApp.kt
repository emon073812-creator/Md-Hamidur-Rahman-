package com.example

import android.app.Application
import com.example.data.local.MadrasahDatabase
import com.example.data.local.SettingsStore
import com.example.data.repository.MadrasahRepository

class MadrasahApp : Application() {
    val database: MadrasahDatabase by lazy { MadrasahDatabase.getInstance(this) }
    val settingsStore: SettingsStore by lazy { SettingsStore(this) }
    val repository: MadrasahRepository by lazy { MadrasahRepository(database, settingsStore) }
}
