package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.ui.MadrasahUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StudentContactCard
import com.example.ui.theme.MadrasahColors
import com.example.util.BengaliUtils

@Composable
fun AbsenteesScreen(
    state: MadrasahUiState,
    onCallAbsentee: (StudentEntity) -> Unit,
    onWhatsAppAbsentee: (StudentEntity) -> Unit,
    onSmsAbsentee: (StudentEntity) -> Unit,
    onMarkPresent: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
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
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (state.totalAbsentToday > 0) MadrasahColors.AbsentRedBg else MadrasahColors.EmeraldSoft,
                    border = BorderStroke(
                        1.dp,
                        if (state.totalAbsentToday > 0) MadrasahColors.AbsentRedBorder else MadrasahColors.EmeraldContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.totalAbsentToday > 0) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.EventAvailable
                            },
                            contentDescription = "আজকের অনুপস্থিত সারাংশ",
                            tint = if (state.totalAbsentToday > 0) MadrasahColors.AbsentRed else MadrasahColors.EmeraldPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আজকের অনুপস্থিত শিক্ষার্থী: ${BengaliUtils.toBengaliDigits(state.totalAbsentToday)} জন",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (state.totalAbsentToday > 0) MadrasahColors.AbsentRed else MadrasahColors.EmeraldDeep
                            )
                            Text(
                                text = "তারিখ: ${state.todayDisplayBn} • এক ট্যাপে অভিভাবককে অনুপস্থিতির বার্তা পাঠান",
                                style = MaterialTheme.typography.bodySmall,
                                color = MadrasahColors.TextSecondary
                            )
                        }
                    }
                }
            }

            if (state.absenteeGroups.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.EventAvailable,
                        title = "আজ কোনো অনুপস্থিত শিক্ষার্থী নেই",
                        subtitle = "সকল শিক্ষার্থী উপস্থিত আছেন অথবা শ্রেণির 'আজকের হাজিরা' অংশ থেকে হাজিরা নিন।"
                    )
                }
            } else {
                for (group in state.absenteeGroups) {
                    item(key = "header_${group.classId}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group.className,
                                style = MaterialTheme.typography.titleMedium,
                                color = MadrasahColors.EmeraldDeep
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MadrasahColors.AbsentRedBg
                            ) {
                                Text(
                                    text = "${BengaliUtils.toBengaliDigits(group.students.size)} জন অনুপস্থিত",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MadrasahColors.AbsentRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    items(
                        items = group.students,
                        key = { "absent_${it.id}" }
                    ) { student ->
                        StudentContactCard(
                            student = student,
                            classNameBadge = group.className,
                            isAbsentBadge = true,
                            isAdminUnlocked = false,
                            onCallClick = { onCallAbsentee(student) },
                            onWhatsAppClick = { onWhatsAppAbsentee(student) },
                            onSmsClick = { onSmsAbsentee(student) },
                            extraBottomContent = {
                                OutlinedButton(
                                    onClick = { onMarkPresent(student.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("mark_present_from_absent_${student.id}"),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MadrasahColors.EmeraldContainer),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MadrasahColors.EmeraldSoft,
                                        contentColor = MadrasahColors.EmeraldDeep
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "উপস্থিত হিসেবে পরিবর্তন",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("উপস্থিত হিসেবে চিহ্নিত করুন")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
