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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.MadrasahUiState
import com.example.ui.theme.MadrasahColors

@Composable
fun SettingsScreen(
    state: MadrasahUiState,
    onUnlockOrLockClick: () -> Unit,
    onSaveMadrasahName: (String) -> Unit,
    onSaveAdminPin: (String) -> Unit,
    onSyncGoogleSheet: (String) -> Unit,
    onOpenBulkPaste: () -> Unit,
    onExportJsonClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onImportJsonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var madrasahName by remember(state.settings.madrasahName) {
        mutableStateOf(state.settings.madrasahName)
    }
    var newPin by remember { mutableStateOf("") }
    var sheetUrl by remember(state.settings.googleSheetUrl) {
        mutableStateOf(state.settings.googleSheetUrl)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Admin Status Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (state.isAdminUnlocked) MadrasahColors.AdminAmberBg else MadrasahColors.CardWhite,
                    border = BorderStroke(
                        1.dp,
                        if (state.isAdminUnlocked) MadrasahColors.AdminAmber else MadrasahColors.BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (state.isAdminUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = "অ্যাডমিন অবস্থা",
                                tint = if (state.isAdminUnlocked) MadrasahColors.AdminAmber else MadrasahColors.EmeraldPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (state.isAdminUnlocked) "অ্যাডমিন মোড আনলক করা" else "অ্যাডমিন মোড লক করা আছে",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MadrasahColors.TextPrimary
                                )
                                Text(
                                    text = if (state.isAdminUnlocked) {
                                        "আপনি এখন সকল সেটিংস ও তথ্য পরিবর্তন করতে পারবেন"
                                    } else {
                                        "সেটিংস পরিবর্তন ও ইমপোর্ট করতে পিন দিয়ে আনলক করুন"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MadrasahColors.TextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onUnlockOrLockClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.isAdminUnlocked) {
                                    MadrasahColors.AdminAmber
                                } else {
                                    MadrasahColors.EmeraldPrimary
                                }
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("settings_admin_toggle")
                        ) {
                            Text(if (state.isAdminUnlocked) "লক করুন" else "আনলক")
                        }
                    }
                }
            }

            // Madrasah Info & PIN Card
            item {
                SettingsSectionCard(
                    icon = Icons.Default.School,
                    title = "মাদ্রাসার নাম ও নিরাপত্তা পিন"
                ) {
                    OutlinedTextField(
                        value = madrasahName,
                        onValueChange = { madrasahName = it },
                        label = { Text("মাদ্রাসার নাম") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_madrasah_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onSaveMadrasahName(madrasahName) },
                        colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_madrasah_name_btn")
                    ) {
                        Text("মাদ্রাসার নাম সংরক্ষণ করুন")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4) newPin = it },
                        label = { Text("নতুন ৪ সংখ্যার অ্যাডমিন পিন") },
                        placeholder = { Text("যেমন: 4321") },
                        leadingIcon = { Icon(Icons.Default.Pin, contentDescription = "পিন") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_pin_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onSaveAdminPin(newPin)
                            newPin = ""
                        },
                        enabled = newPin.length == 4,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MadrasahColors.EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MadrasahColors.EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_pin_btn")
                    ) {
                        Text("পিন পরিবর্তন করুন")
                    }
                }
            }

            // Google Sheets Live Sync Card
            item {
                SettingsSectionCard(
                    icon = Icons.Default.CloudSync,
                    title = "গুগল শিট লাইভ সিঙ্ক (Google Sheets)"
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MadrasahColors.EmeraldSoft,
                        border = BorderStroke(1.dp, MadrasahColors.EmeraldContainer)
                    ) {
                        Text(
                            text = "গুগল শিটের শেয়ার অপশন 'Anyone with the link can view' করে লিংক পেস্ট করুন। কলাম ক্রম: শ্রেণি, রোল, শিক্ষার্থীর নাম, পিতার নাম, মোবাইল।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MadrasahColors.EmeraldDeep,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = sheetUrl,
                        onValueChange = { sheetUrl = it },
                        label = { Text("Google Sheet লিংক বা CSV URL") },
                        placeholder = { Text("https://docs.google.com/spreadsheets/d/.../edit") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sheet_url_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSyncGoogleSheet(sheetUrl) },
                        enabled = sheetUrl.isNotBlank() && !state.isSyncingSheet,
                        colors = ButtonDefaults.buttonColors(containerColor = MadrasahColors.EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sync_google_sheet_btn")
                    ) {
                        if (state.isSyncingSheet) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("সিঙ্ক হচ্ছে...")
                        } else {
                            Icon(Icons.Default.CloudSync, contentDescription = "সিঙ্ক করুন", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("গুগল শিট থেকে সিঙ্ক করুন")
                        }
                    }
                }
            }

            // Backup, Export & Bulk Import Card
            item {
                SettingsSectionCard(
                    icon = Icons.Default.TableView,
                    title = "ডাটা ইমপোর্ট ও ব্যাকআপ"
                ) {
                    OutlinedButton(
                        onClick = onOpenBulkPaste,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MadrasahColors.EmeraldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MadrasahColors.EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_bulk_paste_btn")
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = "বাল্ক পেস্ট", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CSV / Excel থেকে বাল্ক পেস্ট করুন")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportJsonClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_json_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "JSON এক্সপোর্ট", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("JSON এক্সপোর্ট")
                        }
                        OutlinedButton(
                            onClick = onExportCsvClick,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_csv_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "CSV এক্সপোর্ট", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CSV এক্সপোর্ট")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onImportJsonClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MadrasahColors.EmeraldSoft,
                            contentColor = MadrasahColors.EmeraldDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("import_json_btn")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "JSON ইমপোর্ট", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("JSON ব্যাকআপ ফাইল রিস্টোর করুন")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MadrasahColors.CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MadrasahColors.BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MadrasahColors.EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MadrasahColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
