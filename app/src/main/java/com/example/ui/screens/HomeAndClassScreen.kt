package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HighlightOff
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MadrasahClassEntity
import com.example.data.local.StudentEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.ClassWithStats
import com.example.ui.ClassDetailMode
import com.example.ui.MadrasahUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SearchInputBar
import com.example.ui.components.StudentContactCard
import com.example.ui.theme.MadrasahColors
import com.example.util.BengaliUtils

@Composable
fun HomeClassesScreen(
    state: MadrasahUiState,
    onGlobalSearchChange: (String) -> Unit,
    onOpenClass: (Long) -> Unit,
    onAddClassClick: () -> Unit,
    onRenameClassClick: (MadrasahClassEntity) -> Unit,
    onDeleteClassClick: (MadrasahClassEntity) -> Unit,
    onCallStudent: (StudentEntity) -> Unit,
    onWhatsAppStudent: (StudentEntity) -> Unit,
    onSmsStudent: (StudentEntity) -> Unit,
    onEditStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onUnlockAdminClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalStudents = state.classesWithStats.sumOf { it.studentCount }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val useTwoColumns = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SearchInputBar(
                    query = state.globalSearchQuery,
                    onQueryChange = onGlobalSearchChange,
                    placeholder = "নাম, রোল বা মোবাইল নম্বর দিয়ে খুঁজুন...",
                    testTag = "global_search_input"
                )
            }

            if (state.globalSearchQuery.isNotBlank()) {
                item {
                    Text(
                        text = "খোঁজার ফলাফল: ${BengaliUtils.toBengaliDigits(state.globalSearchResults.size)} জন",
                        style = MaterialTheme.typography.titleSmall,
                        color = MadrasahColors.TextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (state.globalSearchResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.SearchOff,
                            title = "কোনো শিক্ষার্থী পাওয়া যায়নি",
                            subtitle = "অন্য নাম, রোল নম্বর অথবা মোবাইল নম্বর দিয়ে আবার চেষ্টা করুন।"
                        )
                    }
                } else {
                    items(
                        items = state.globalSearchResults,
                        key = { it.student.id }
                    ) { item ->
                        StudentContactCard(
                            student = item.student,
                            classNameBadge = item.className,
                            isAbsentBadge = item.todayStatus == AttendanceStatus.ABSENT,
                            isAdminUnlocked = state.isAdminUnlocked,
                            onCallClick = { onCallStudent(item.student) },
                            onWhatsAppClick = { onWhatsAppStudent(item.student) },
                            onSmsClick = { onSmsStudent(item.student) },
                            onEditClick = { onEditStudent(item.student) },
                            onDeleteClick = { onDeleteStudent(item.student) }
                        )
                    }
                }
            } else {
                // Summary & Add Class Row
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MadrasahColors.EmeraldSoft,
                        border = BorderStroke(1.dp, MadrasahColors.EmeraldContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "শ্রেণি তালিকা",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MadrasahColors.EmeraldDeep
                                )
                                Text(
                                    text = "মোট শ্রেণি: ${BengaliUtils.toBengaliDigits(state.classesWithStats.size)}টি | মোট শিক্ষার্থী: ${BengaliUtils.toBengaliDigits(totalStudents)} জন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MadrasahColors.EmeraldDark
                                )
                            }
                            if (state.isAdminUnlocked) {
                                Button(
                                    onClick = onAddClassClick,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MadrasahColors.EmeraldPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("add_class_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "নতুন শ্রেণি যোগ করুন",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+ নতুন শ্রেণি")
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MadrasahColors.EmeraldContainer),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onUnlockAdminClick)
                                        .testTag("unlock_hint_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "অ্যাডমিন আনলক করুন",
                                            tint = MadrasahColors.EmeraldDark,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "যোগ/সম্পাদনা",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MadrasahColors.EmeraldDeep
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (state.classesWithStats.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Class,
                            title = "কোনো শ্রেণি যুক্ত করা হয়নি",
                            subtitle = "উপর থেকে অ্যাডমিন মোড আনলক করে '+ নতুন শ্রেণি' বাটনে ট্যাপ করুন।"
                        )
                    }
                } else if (useTwoColumns) {
                    val chunked = state.classesWithStats.chunked(2)
                    items(chunked) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (cls in rowItems) {
                                ClassCard(
                                    item = cls,
                                    isAdminUnlocked = state.isAdminUnlocked,
                                    onClick = { onOpenClass(cls.madrasahClass.id) },
                                    onRenameClick = { onRenameClassClick(cls.madrasahClass) },
                                    onDeleteClick = { onDeleteClassClick(cls.madrasahClass) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(
                        items = state.classesWithStats,
                        key = { it.madrasahClass.id }
                    ) { cls ->
                        ClassCard(
                            item = cls,
                            isAdminUnlocked = state.isAdminUnlocked,
                            onClick = { onOpenClass(cls.madrasahClass.id) },
                            onRenameClick = { onRenameClassClick(cls.madrasahClass) },
                            onDeleteClick = { onDeleteClassClick(cls.madrasahClass) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassCard(
    item: ClassWithStats,
    isAdminUnlocked: Boolean,
    onClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("class_card_${item.madrasahClass.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MadrasahColors.CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MadrasahColors.BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MadrasahColors.EmeraldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = item.madrasahClass.name,
                    tint = MadrasahColors.EmeraldPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.madrasahClass.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MadrasahColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "মোট শিক্ষার্থী: ${BengaliUtils.toBengaliDigits(item.studentCount)} জন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MadrasahColors.TextSecondary
                )
                if (item.presentCount > 0 || item.absentCount > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MadrasahColors.EmeraldSoft
                        ) {
                            Text(
                                text = "উপস্থিত: ${BengaliUtils.toBengaliDigits(item.presentCount)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MadrasahColors.EmeraldDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (item.absentCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MadrasahColors.AbsentRedBg
                            ) {
                                Text(
                                    text = "অনুপস্থিত: ${BengaliUtils.toBengaliDigits(item.absentCount)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MadrasahColors.AbsentRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isAdminUnlocked) {
                IconButton(
                    onClick = onRenameClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("rename_class_${item.madrasahClass.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "শ্রেণির নাম পরিবর্তন",
                        tint = MadrasahColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_class_${item.madrasahClass.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "শ্রেণি মুছুন",
                        tint = MadrasahColors.AbsentRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "শ্রেণি খুলুন",
                    tint = MadrasahColors.TextMuted
                )
            }
        }
    }
}

@Composable
fun ClassDetailScreen(
    state: MadrasahUiState,
    onBack: () -> Unit,
    onInClassSearchChange: (String) -> Unit,
    onModeChange: (ClassDetailMode) -> Unit,
    onAddStudentClick: (Long) -> Unit,
    onBulkPasteClick: (String) -> Unit,
    onCallStudent: (StudentEntity) -> Unit,
    onWhatsAppStudent: (StudentEntity) -> Unit,
    onSmsStudent: (StudentEntity) -> Unit,
    onEditStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onMarkAttendance: (Long, AttendanceStatus) -> Unit,
    onMarkAllPresent: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val selectedClass = state.selectedClass ?: return
    val students = state.selectedClassStudents

    // Calculate live summary across full class (not just filtered search)
    val classStats = state.classesWithStats.find { it.madrasahClass.id == selectedClass.id }
    val totalInClass = classStats?.studentCount ?: students.size
    val presentCount = classStats?.presentCount ?: 0
    val absentCount = classStats?.absentCount ?: 0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 800.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // In-class Search
            item {
                SearchInputBar(
                    query = state.inClassSearchQuery,
                    onQueryChange = onInClassSearchChange,
                    placeholder = "এই শ্রেণিতে নাম, রোল বা নম্বর খুঁজুন...",
                    testTag = "in_class_search_input"
                )
            }

            // Segmented Toggle: কন্টাক্ট তালিকা | আজকের হাজিরা
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE2E8F0).copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModeTogglePill(
                            label = "কন্টাক্ট তালিকা",
                            selected = state.classDetailMode == ClassDetailMode.CONTACTS,
                            onClick = { onModeChange(ClassDetailMode.CONTACTS) },
                            testTag = "mode_contacts_tab",
                            modifier = Modifier.weight(1f)
                        )
                        ModeTogglePill(
                            label = "আজকের হাজিরা",
                            selected = state.classDetailMode == ClassDetailMode.ATTENDANCE,
                            onClick = { onModeChange(ClassDetailMode.ATTENDANCE) },
                            testTag = "mode_attendance_tab",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Admin toolbar when unlocked
            if (state.isAdminUnlocked) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onAddStudentClick(selectedClass.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("add_student_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "নতুন শিক্ষার্থী",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ নতুন শিক্ষার্থী", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onBulkPasteClick(selectedClass.name) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MadrasahColors.EmeraldPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MadrasahColors.EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("bulk_paste_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = "বাল্ক পেস্ট",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("বাল্ক পেস্ট", maxLines = 1)
                        }
                    }
                }
            }

            // Live Attendance Summary Banner when in Attendance mode
            if (state.classDetailMode == ClassDetailMode.ATTENDANCE) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MadrasahColors.CardWhite,
                        border = BorderStroke(1.dp, MadrasahColors.EmeraldContainer),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "তারিখ: ${state.todayDisplayBn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MadrasahColors.EmeraldDeep
                                )
                                Text(
                                    text = "মোট: ${BengaliUtils.toBengaliDigits(totalInClass)} | উপস্থিত: ${BengaliUtils.toBengaliDigits(presentCount)} | অনুপস্থিত: ${BengaliUtils.toBengaliDigits(absentCount)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MadrasahColors.TextPrimary
                                )
                            }
                            if (totalInClass > 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onMarkAllPresent,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MadrasahColors.EmeraldPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MadrasahColors.EmeraldSoft,
                                        contentColor = MadrasahColors.EmeraldDeep
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("mark_all_present_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = "সবাইকে উপস্থিত দিন",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("সবাইকে উপস্থিত দিন")
                                }
                            }
                        }
                    }
                }
            }

            if (students.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.HowToReg,
                        title = "কোনো শিক্ষার্থী পাওয়া যায়নি",
                        subtitle = if (state.inClassSearchQuery.isNotBlank()) {
                            "খোঁজার শব্দ পরিবর্তন করে দেখুন।"
                        } else {
                            "অ্যাডমিন আনলক করে '+ নতুন শিক্ষার্থী' বা 'বাল্ক পেস্ট' দিয়ে শিক্ষার্থী যোগ করুন।"
                        }
                    )
                }
            } else if (state.classDetailMode == ClassDetailMode.CONTACTS) {
                items(
                    items = students,
                    key = { it.id }
                ) { student ->
                    val status = state.todayAttendanceByStudent[student.id]
                    StudentContactCard(
                        student = student,
                        isAbsentBadge = status == AttendanceStatus.ABSENT,
                        isAdminUnlocked = state.isAdminUnlocked,
                        onCallClick = { onCallStudent(student) },
                        onWhatsAppClick = { onWhatsAppStudent(student) },
                        onSmsClick = { onSmsStudent(student) },
                        onEditClick = { onEditStudent(student) },
                        onDeleteClick = { onDeleteStudent(student) }
                    )
                }
            } else {
                items(
                    items = students,
                    key = { it.id }
                ) { student ->
                    val status = state.todayAttendanceByStudent[student.id]
                    AttendanceRowCard(
                        student = student,
                        status = status,
                        onMarkPresent = { onMarkAttendance(student.id, AttendanceStatus.PRESENT) },
                        onMarkAbsent = { onMarkAttendance(student.id, AttendanceStatus.ABSENT) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MadrasahColors.CardWhite else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MadrasahColors.EmeraldPrimary else MadrasahColors.TextSecondary
            )
        }
    }
}

@Composable
private fun AttendanceRowCard(
    student: StudentEntity,
    status: AttendanceStatus?,
    onMarkPresent: () -> Unit,
    onMarkAbsent: () -> Unit
) {
    val isPresent = status == AttendanceStatus.PRESENT
    val isAbsent = status == AttendanceStatus.ABSENT

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("attendance_card_${student.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MadrasahColors.CardWhite),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isPresent -> MadrasahColors.EmeraldContainer
                isAbsent -> MadrasahColors.AbsentRedBorder
                else -> MadrasahColors.BorderSubtle
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isAbsent -> MadrasahColors.AbsentRedBg
                                else -> MadrasahColors.EmeraldSoft
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = BengaliUtils.toBengaliDigits(student.rollNumber),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isAbsent) MadrasahColors.AbsentRed else MadrasahColors.EmeraldDeep
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MadrasahColors.TextPrimary
                    )
                    Text(
                        text = "অভিভাবক: ${student.guardianName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MadrasahColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onMarkPresent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("present_btn_${student.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPresent) MadrasahColors.EmeraldPrimary else MadrasahColors.SlateBackground,
                        contentColor = if (isPresent) Color.White else MadrasahColors.TextSecondary
                    ),
                    border = if (isPresent) null else BorderStroke(1.dp, MadrasahColors.BorderSubtle),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "উপস্থিত",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("উপস্থিত")
                }

                Button(
                    onClick = onMarkAbsent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("absent_btn_${student.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAbsent) MadrasahColors.AbsentRed else MadrasahColors.SlateBackground,
                        contentColor = if (isAbsent) Color.White else MadrasahColors.TextSecondary
                    ),
                    border = if (isAbsent) null else BorderStroke(1.dp, MadrasahColors.BorderSubtle),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HighlightOff,
                        contentDescription = "অনুপস্থিত",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("অনুপস্থিত")
                }
            }
        }
    }
}
