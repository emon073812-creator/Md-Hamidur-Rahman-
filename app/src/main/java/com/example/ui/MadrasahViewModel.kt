package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettings
import com.example.data.local.MadrasahClassEntity
import com.example.data.local.StudentEntity
import com.example.data.model.AbsenteeGroup
import com.example.data.model.ActionResult
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClassWithStats
import com.example.data.model.StudentWithClass
import com.example.data.repository.MadrasahRepository
import com.example.util.BengaliUtils
import com.example.util.CsvAndSheetHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    ABSENTEES,
    SETTINGS
}

enum class ClassDetailMode {
    CONTACTS,
    ATTENDANCE
}

sealed interface AdminDialogState {
    data object None : AdminDialogState
    data object AddClass : AdminDialogState
    data class RenameClass(val target: MadrasahClassEntity) : AdminDialogState
    data class DeleteClass(val target: MadrasahClassEntity) : AdminDialogState
    data class AddEditStudent(val classId: Long, val existing: StudentEntity? = null) : AdminDialogState
    data class DeleteStudent(val target: StudentEntity) : AdminDialogState
    data class BulkPaste(val fixedClassName: String? = null) : AdminDialogState
}

data class MadrasahUiState(
    val settings: AppSettings = AppSettings(),
    val todayIso: String = BengaliUtils.todayDateIso(),
    val todayDisplayBn: String = BengaliUtils.todayDateBengaliDisplay(),
    val currentTab: MainTab = MainTab.HOME,
    val selectedClassId: Long? = null,
    val classDetailMode: ClassDetailMode = ClassDetailMode.CONTACTS,
    val globalSearchQuery: String = "",
    val inClassSearchQuery: String = "",
    val classesWithStats: List<ClassWithStats> = emptyList(),
    val allClasses: List<MadrasahClassEntity> = emptyList(),
    val globalSearchResults: List<StudentWithClass> = emptyList(),
    val selectedClass: MadrasahClassEntity? = null,
    val selectedClassStudents: List<StudentEntity> = emptyList(),
    val todayAttendanceByStudent: Map<Long, AttendanceStatus> = emptyMap(),
    val absenteeGroups: List<AbsenteeGroup> = emptyList(),
    val totalAbsentToday: Int = 0,
    val isAdminUnlocked: Boolean = false,
    val showPinPrompt: Boolean = false,
    val pinError: String? = null,
    val activeDialog: AdminDialogState = AdminDialogState.None,
    val isSyncingSheet: Boolean = false,
    val isLoading: Boolean = true
)

class MadrasahViewModel(
    private val repository: MadrasahRepository
) : ViewModel() {

    private val todayDate = BengaliUtils.todayDateIso()

    private val _navState = MutableStateFlow(NavInternalState())
    private val _adminUnlocked = MutableStateFlow(false)
    private val _pinPromptState = MutableStateFlow(PinPromptInternalState())
    private val _activeDialog = MutableStateFlow<AdminDialogState>(AdminDialogState.None)
    private val _isSyncingSheet = MutableStateFlow(false)
    private val _isSeedComplete = MutableStateFlow(false)

    private var pendingProtectedAction: (() -> Unit)? = null

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    private data class NavInternalState(
        val tab: MainTab = MainTab.HOME,
        val selectedClassId: Long? = null,
        val classDetailMode: ClassDetailMode = ClassDetailMode.CONTACTS,
        val globalSearchQuery: String = "",
        val inClassSearchQuery: String = ""
    )

    private data class PinPromptInternalState(
        val show: Boolean = false,
        val error: String? = null
    )

    private val dataFlow = combine(
        repository.settingsFlow,
        repository.classesFlow,
        repository.studentsFlow,
        repository.attendanceForDateFlow(todayDate),
        _isSeedComplete
    ) { settings, classes, students, attendanceList, seeded ->
        DataSnapshot(settings, classes, students, attendanceList, seeded)
    }

    private val controlFlow = combine(
        _navState,
        _adminUnlocked,
        _pinPromptState,
        _activeDialog,
        _isSyncingSheet
    ) { nav, unlocked, pinPrompt, dialog, syncing ->
        ControlSnapshot(nav, unlocked, pinPrompt, dialog, syncing)
    }

    private data class DataSnapshot(
        val settings: AppSettings,
        val classes: List<MadrasahClassEntity>,
        val students: List<StudentEntity>,
        val attendanceList: List<com.example.data.local.AttendanceEntity>,
        val seeded: Boolean
    )

    private data class ControlSnapshot(
        val nav: NavInternalState,
        val unlocked: Boolean,
        val pinPrompt: PinPromptInternalState,
        val dialog: AdminDialogState,
        val syncing: Boolean
    )

    val uiState: StateFlow<MadrasahUiState> = combine(dataFlow, controlFlow) { data, ctrl ->
        val attendanceMap = data.attendanceList.mapNotNull { record ->
            AttendanceStatus.fromRaw(record.status)?.let { status ->
                record.studentId to status
            }
        }.toMap()

        val classMap = data.classes.associateBy { it.id }
        val studentsByClass = data.students.groupBy { it.classId }

        val classesWithStats = data.classes.map { cls ->
            val clsStudents = studentsByClass[cls.id].orEmpty()
            var present = 0
            var absent = 0
            for (st in clsStudents) {
                when (attendanceMap[st.id]) {
                    AttendanceStatus.PRESENT -> present++
                    AttendanceStatus.ABSENT -> absent++
                    null -> Unit
                }
            }
            ClassWithStats(
                madrasahClass = cls,
                studentCount = clsStudents.size,
                presentCount = present,
                absentCount = absent
            )
        }

        val globalQuery = ctrl.nav.globalSearchQuery.trim()
        val globalMatches = if (globalQuery.isEmpty()) {
            emptyList()
        } else {
            data.students
                .filter { student -> matchesStudentQuery(student, globalQuery) }
                .sortedWith(
                    compareBy<StudentEntity> { classMap[it.classId]?.sortOrder ?: Int.MAX_VALUE }
                        .thenBy { it.rollNumber }
                )
                .map { student ->
                    StudentWithClass(
                        student = student,
                        className = classMap[student.classId]?.name ?: "",
                        todayStatus = attendanceMap[student.id]
                    )
                }
        }

        val selectedClass = ctrl.nav.selectedClassId?.let { classMap[it] }
        val classQuery = ctrl.nav.inClassSearchQuery.trim()
        val selectedStudents = if (selectedClass == null) {
            emptyList()
        } else {
            studentsByClass[selectedClass.id].orEmpty()
                .filter { student -> classQuery.isEmpty() || matchesStudentQuery(student, classQuery) }
                .sortedBy { it.rollNumber }
        }

        val absenteeGroups = data.classes.mapNotNull { cls ->
            val absentStudents = studentsByClass[cls.id].orEmpty()
                .filter { attendanceMap[it.id] == AttendanceStatus.ABSENT }
                .sortedBy { it.rollNumber }
            if (absentStudents.isEmpty()) null
            else AbsenteeGroup(
                classId = cls.id,
                className = cls.name,
                students = absentStudents
            )
        }
        val totalAbsent = absenteeGroups.sumOf { it.students.size }

        MadrasahUiState(
            settings = data.settings,
            todayIso = todayDate,
            todayDisplayBn = BengaliUtils.todayDateBengaliDisplay(),
            currentTab = ctrl.nav.tab,
            selectedClassId = selectedClass?.id,
            classDetailMode = ctrl.nav.classDetailMode,
            globalSearchQuery = ctrl.nav.globalSearchQuery,
            inClassSearchQuery = ctrl.nav.inClassSearchQuery,
            classesWithStats = classesWithStats,
            allClasses = data.classes,
            globalSearchResults = globalMatches,
            selectedClass = selectedClass,
            selectedClassStudents = selectedStudents,
            todayAttendanceByStudent = attendanceMap,
            absenteeGroups = absenteeGroups,
            totalAbsentToday = totalAbsent,
            isAdminUnlocked = ctrl.unlocked,
            showPinPrompt = ctrl.pinPrompt.show,
            pinError = ctrl.pinPrompt.error,
            activeDialog = ctrl.dialog,
            isSyncingSheet = ctrl.syncing,
            isLoading = !data.seeded
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MadrasahUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedSampleDataIfNeeded()
            _isSeedComplete.value = true
        }
    }

    private fun matchesStudentQuery(student: StudentEntity, rawQuery: String): Boolean {
        val qLower = rawQuery.lowercase()
        val qEng = BengaliUtils.toEnglishDigits(qLower)
        val rollStr = student.rollNumber.toString()
        val rollBn = BengaliUtils.toBengaliDigits(student.rollNumber)
        val phoneEng = BengaliUtils.toEnglishDigits(student.phone)

        return student.name.lowercase().contains(qLower) ||
            student.guardianName.lowercase().contains(qLower) ||
            phoneEng.contains(qEng) ||
            student.phone.contains(rawQuery) ||
            rollStr == qEng ||
            rollBn == rawQuery ||
            rollStr.contains(qEng)
    }

    fun selectTab(tab: MainTab) {
        _navState.update {
            it.copy(
                tab = tab,
                selectedClassId = if (tab != MainTab.HOME) null else it.selectedClassId
            )
        }
    }

    fun openClass(classId: Long) {
        _navState.update {
            it.copy(
                tab = MainTab.HOME,
                selectedClassId = classId,
                classDetailMode = ClassDetailMode.CONTACTS,
                inClassSearchQuery = ""
            )
        }
    }

    fun closeClassDetail() {
        _navState.update {
            it.copy(
                selectedClassId = null,
                inClassSearchQuery = ""
            )
        }
    }

    fun setClassDetailMode(mode: ClassDetailMode) {
        _navState.update { it.copy(classDetailMode = mode) }
    }

    fun updateGlobalSearch(query: String) {
        _navState.update { it.copy(globalSearchQuery = query) }
    }

    fun updateInClassSearch(query: String) {
        _navState.update { it.copy(inClassSearchQuery = query) }
    }

    fun markAttendance(studentId: Long, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.markAttendance(studentId, todayDate, status)
        }
    }

    fun markAllPresentInSelectedClass() {
        val classId = _navState.value.selectedClassId ?: return
        viewModelScope.launch {
            repository.markAllPresentInClass(classId, todayDate)
            _events.emit("সকল শিক্ষার্থীকে উপস্থিত হিসেবে চিহ্নিত করা হয়েছে।")
        }
    }

    fun requestAdminUnlock(onUnlocked: (() -> Unit)? = null) {
        if (_adminUnlocked.value) {
            onUnlocked?.invoke()
            return
        }
        pendingProtectedAction = onUnlocked
        _pinPromptState.value = PinPromptInternalState(show = true, error = null)
    }

    fun toggleAdminBadge() {
        if (_adminUnlocked.value) {
            lockAdmin()
        } else {
            requestAdminUnlock()
        }
    }

    fun lockAdmin() {
        _adminUnlocked.value = false
        _activeDialog.value = AdminDialogState.None
        pendingProtectedAction = null
        emitMessage("অ্যাডমিন মোড লক করা হয়েছে।")
    }

    fun dismissPinPrompt() {
        pendingProtectedAction = null
        _pinPromptState.value = PinPromptInternalState(show = false, error = null)
    }

    fun submitPin(enteredPin: String) {
        val normalized = BengaliUtils.toEnglishDigits(enteredPin).trim()
        val expected = uiState.value.settings.adminPin
        if (normalized == expected) {
            _adminUnlocked.value = true
            _pinPromptState.value = PinPromptInternalState(show = false, error = null)
            val action = pendingProtectedAction
            pendingProtectedAction = null
            if (action != null) {
                action.invoke()
            } else {
                emitMessage("অ্যাডমিন মোড আনলক হয়েছে।")
            }
        } else {
            _pinPromptState.value = PinPromptInternalState(
                show = true,
                error = "ভুল পিন! সঠিক ৪ সংখ্যার পিন দিন।"
            )
        }
    }

    fun openDialogProtected(dialog: AdminDialogState) {
        requestAdminUnlock {
            _activeDialog.value = dialog
        }
    }

    fun dismissDialog() {
        _activeDialog.value = AdminDialogState.None
    }

    fun addClass(name: String) {
        viewModelScope.launch {
            handleResult(repository.addClass(name), closeDialogOnSuccess = true)
        }
    }

    fun renameClass(target: MadrasahClassEntity, newName: String) {
        viewModelScope.launch {
            handleResult(repository.renameClass(target, newName), closeDialogOnSuccess = true)
        }
    }

    fun deleteClass(classId: Long) {
        viewModelScope.launch {
            if (_navState.value.selectedClassId == classId) {
                closeClassDetail()
            }
            handleResult(repository.deleteClass(classId), closeDialogOnSuccess = true)
        }
    }

    fun saveStudent(
        id: Long,
        classId: Long,
        rollText: String,
        name: String,
        guardianName: String,
        phone: String
    ) {
        val roll = BengaliUtils.toEnglishDigits(rollText).filter { it.isDigit() }.toIntOrNull() ?: 0
        viewModelScope.launch {
            handleResult(
                repository.upsertStudent(id, classId, roll, name, guardianName, phone),
                closeDialogOnSuccess = true
            )
        }
    }

    fun deleteStudent(studentId: Long) {
        viewModelScope.launch {
            handleResult(repository.deleteStudent(studentId), closeDialogOnSuccess = true)
        }
    }

    fun bulkPasteImport(rawText: String, fixedClassName: String?) {
        viewModelScope.launch {
            val parsed = CsvAndSheetHelper.parseBulkRows(rawText, fixedClassName)
            handleResult(repository.bulkImportRows(parsed.rows), closeDialogOnSuccess = true)
        }
    }

    fun updateMadrasahName(name: String) {
        requestAdminUnlock {
            viewModelScope.launch {
                handleResult(repository.updateMadrasahName(name))
            }
        }
    }

    fun updateAdminPin(newPin: String) {
        requestAdminUnlock {
            viewModelScope.launch {
                handleResult(repository.updateAdminPin(newPin))
            }
        }
    }

    fun syncGoogleSheet(url: String) {
        requestAdminUnlock {
            if (_isSyncingSheet.value) return@requestAdminUnlock
            viewModelScope.launch {
                _isSyncingSheet.value = true
                try {
                    handleResult(repository.syncFromGoogleSheet(url))
                } finally {
                    _isSyncingSheet.value = false
                }
            }
        }
    }

    suspend fun buildExportJson(): String = repository.exportJsonString()

    suspend fun buildExportCsv(): String = repository.exportCsvString()

    fun importBackupJson(rawJson: String) {
        requestAdminUnlock {
            viewModelScope.launch {
                handleResult(repository.importJsonString(rawJson))
            }
        }
    }

    fun emitMessage(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }

    private suspend fun handleResult(result: ActionResult, closeDialogOnSuccess: Boolean = false) {
        when (result) {
            is ActionResult.Success -> {
                if (closeDialogOnSuccess) _activeDialog.value = AdminDialogState.None
                _events.emit(result.message)
            }
            is ActionResult.Error -> {
                _events.emit(result.message)
            }
        }
    }

    class Factory(private val repository: MadrasahRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MadrasahViewModel(repository) as T
        }
    }
}
