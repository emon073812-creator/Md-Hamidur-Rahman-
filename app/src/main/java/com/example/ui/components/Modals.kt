package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.MadrasahClassEntity
import com.example.data.local.StudentEntity
import com.example.ui.theme.MadrasahColors
import com.example.util.BengaliUtils

@Composable
fun PinUnlockDialog(
    errorText: String?,
    isDefaultPinActive: Boolean,
    onSubmitPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pinDigits by remember { mutableStateOf("") }

    LaunchedEffect(errorText) {
        if (errorText != null) {
            pinDigits = ""
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MadrasahColors.CardWhite,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MadrasahColors.EmeraldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "অ্যাডমিন পিন",
                        tint = MadrasahColors.EmeraldPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "অ্যাডমিন মোড আনলক",
                    style = MaterialTheme.typography.titleLarge,
                    color = MadrasahColors.TextPrimary
                )
                Text(
                    text = "তথ্য পরিবর্তন করতে ৪ সংখ্যার পিন দিন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MadrasahColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                if (isDefaultPinActive) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "(ডিফল্ট পিন: ১২৩৪)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MadrasahColors.EmeraldDark
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4-dot PIN Indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val filled = index < pinDigits.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) MadrasahColors.EmeraldPrimary else MadrasahColors.SlateBackground
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (filled) MadrasahColors.EmeraldPrimary else MadrasahColors.BorderSubtle,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MadrasahColors.AbsentRed,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "DEL")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (key in row) {
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            when (key) {
                                                "C" -> pinDigits = ""
                                                "DEL" -> if (pinDigits.isNotEmpty()) {
                                                    pinDigits = pinDigits.dropLast(1)
                                                }
                                                else -> if (pinDigits.length < 4) {
                                                    val updated = pinDigits + key
                                                    pinDigits = updated
                                                    if (updated.length == 4) {
                                                        onSubmitPin(updated)
                                                    }
                                                }
                                            }
                                        }
                                        .testTag("pin_key_$key"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MadrasahColors.SlateBackground,
                                    border = BorderStroke(1.dp, MadrasahColors.BorderSubtle)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when (key) {
                                            "DEL" -> Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "মুছুন",
                                                tint = MadrasahColors.TextSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            "C" -> Text(
                                                text = "মুছুন",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MadrasahColors.TextSecondary
                                            )
                                            else -> Text(
                                                text = BengaliUtils.toBengaliDigits(key),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MadrasahColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("বাতিল করুন", color = MadrasahColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
fun ClassFormDialog(
    title: String,
    initialName: String = "",
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MadrasahColors.CardWhite,
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("শ্রেণি/বিভাগের নাম") },
                placeholder = { Text("যেমন: ইবতেদায়ী প্রথম বর্ষ") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("class_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.EmeraldPrimary),
                modifier = Modifier.testTag("class_save_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun StudentFormDialog(
    classes: List<MadrasahClassEntity>,
    initialClassId: Long,
    existing: StudentEntity?,
    onSave: (id: Long, classId: Long, roll: String, name: String, guardian: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClassId by remember(initialClassId, existing) {
        mutableStateOf(existing?.classId ?: initialClassId)
    }
    var roll by remember(existing) {
        mutableStateOf(existing?.rollNumber?.toString() ?: "")
    }
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var guardian by remember(existing) { mutableStateOf(existing?.guardianName ?: "") }
    var phone by remember(existing) { mutableStateOf(existing?.phone ?: "") }
    var classDropdownExpanded by remember { mutableStateOf(false) }

    val selectedClassName = classes.find { it.id == selectedClassId }?.name ?: "শ্রেণি নির্বাচন করুন"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MadrasahColors.CardWhite,
        title = {
            Text(
                text = if (existing == null) "নতুন শিক্ষার্থী যোগ করুন" else "শিক্ষার্থীর তথ্য সম্পাদনা",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { classDropdownExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("শ্রেণি: $selectedClassName", color = MadrasahColors.TextPrimary)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "শ্রেণি নির্বাচন")
                        }
                    }
                    DropdownMenu(
                        expanded = classDropdownExpanded,
                        onDismissRequest = { classDropdownExpanded = false }
                    ) {
                        classes.forEach { cls ->
                            DropdownMenuItem(
                                text = { Text(cls.name) },
                                onClick = {
                                    selectedClassId = cls.id
                                    classDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("রোল নং *") },
                    placeholder = { Text("যেমন: 1 বা ১") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_roll_input")
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("শিক্ষার্থীর নাম *") },
                    placeholder = { Text("পূর্ণ নাম লিখুন") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_name_input")
                )

                OutlinedTextField(
                    value = guardian,
                    onValueChange = { guardian = it },
                    label = { Text("পিতার/অভিভাবকের নাম") },
                    placeholder = { Text("পিতার বা অভিভাবকের নাম") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_guardian_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর *") },
                    placeholder = { Text("017XXXXXXXX") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_phone_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(existing?.id ?: 0L, selectedClassId, roll, name, guardian, phone)
                },
                enabled = roll.isNotBlank() && name.isNotBlank() && phone.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.EmeraldPrimary),
                modifier = Modifier.testTag("student_save_button")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun BulkPasteDialog(
    fixedClassName: String?,
    onImport: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var rawText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MadrasahColors.CardWhite,
        title = {
            Text("বাল্ক CSV / Excel পেস্ট", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MadrasahColors.EmeraldSoft,
                    border = BorderStroke(1.dp, MadrasahColors.EmeraldContainer)
                ) {
                    Text(
                        text = if (fixedClassName != null) {
                            "'$fixedClassName' শ্রেণিতে কপি-পেস্ট করুন:\nরোল, শিক্ষার্থীর নাম, পিতার নাম, মোবাইল\n(Excel বা Google Sheet থেকে সরাসরি পেস্ট করতে পারেন)"
                        } else {
                            "ফরম্যাট:\nশ্রেণি, রোল, শিক্ষার্থীর নাম, পিতার নাম, মোবাইল"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MadrasahColors.EmeraldDeep,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("তথ্য পেস্ট করুন") },
                    placeholder = {
                        Text("1, আহমাদ হাসান, আব্দুর রহমান, 01711223344\n2, ইয়াসিন আলী, রফিকুল ইসলাম, 01811223344")
                    },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bulk_paste_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(rawText) },
                enabled = rawText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.EmeraldPrimary),
                modifier = Modifier.testTag("bulk_paste_submit")
            ) {
                Text("ইমপোর্ট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MadrasahColors.CardWhite,
        title = {
            Text(title, style = MaterialTheme.typography.titleLarge, color = MadrasahColors.AbsentRed)
        },
        text = {
            Text(message, style = MaterialTheme.typography.bodyLarge, color = MadrasahColors.TextSecondary)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.AbsentRed),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text("হ্যাঁ, মুছুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("না, থাক")
            }
        }
    )
}
