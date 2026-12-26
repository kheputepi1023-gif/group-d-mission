package com.rrb.groupdmission.ui.screens.profile

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.rrb.groupdmission.ui.components.ColorIconBadge
import com.rrb.groupdmission.ui.components.GradientHeroCard
import com.rrb.groupdmission.ui.theme.CyanVivid
import com.rrb.groupdmission.ui.theme.DeepBlue
import com.rrb.groupdmission.ui.theme.IndigoVivid
import com.rrb.groupdmission.ui.theme.OrangeVivid
import com.rrb.groupdmission.ui.theme.TealVivid
import com.rrb.groupdmission.ui.theme.VioletVivid
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.rrb.groupdmission.data.preferences.ExamCategory
import com.rrb.groupdmission.data.preferences.UserGender
import com.rrb.groupdmission.domain.BackupPayload
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.ConfirmDangerDialog
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.CoralError
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.ProfileUiState
import com.rrb.groupdmission.worker.ReminderScheduler
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onUpdateProfile: (String, String, ExamCategory, UserGender) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onUpdateNotifications: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onGenerateJsonBackup: suspend () -> String,
    onGenerateMistakesCsv: suspend () -> String,
    onGenerateSessionsCsv: suspend () -> String,
    onGenerateMockCsv: suspend () -> String,
    onStageRestoreJson: (String) -> Unit,
    onConfirmRestore: (BackupPayload) -> Unit,
    onCancelRestore: () -> Unit,
    onResetAll: () -> Unit,
    onOpenPetTracker: () -> Unit,
    onOpenAiMentor: () -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = state.preferences

    var showProfileDialog by remember { mutableStateOf(false) }
    var showGeminiKeyDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var pendingExportText by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.triggerImmediateCheck(context)
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? ->
        val content = pendingExportText ?: return@rememberLauncherForActivityResult
        uri ?: return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(content) }
        }
        pendingExportText = null
    }

    val restoreDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull().orEmpty()
        onStageRestoreJson(raw)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(strings.profileSettingsTitle, style = MaterialTheme.typography.headlineMedium)
            }

            // Colorful Gradient Profile Hero Card
            item {
                val initial = prefs.userName.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
                GradientHeroCard(
                    gradientColors = listOf(IndigoVivid, VioletVivid, DeepBlue),
                    onClick = { showProfileDialog = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(prefs.userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text(
                                    text = "${prefs.examTarget} • ${prefs.category.name} • ${prefs.gender.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        StatusPill(text = strings.tr("Edit", "এডিট"), color = Color.White)
                    }
                }
            }

            // Dedicated Modules: AI Study Mentor & PET Fitness Tracker
            item {
                AppCard(accentColor = VioletVivid, onClick = onOpenAiMentor) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ColorIconBadge(Icons.Default.AutoAwesome, listOf(VioletVivid, IndigoVivid))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.aiMentorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = strings.tr(
                                    "Weak chapter detection, backlog plan & mock analysis (Gemini + Offline Fallback)",
                                    "দুর্বল অধ্যায় শনাক্তকরণ, ব্যাকলগ প্ল্যান ও মক বিশ্লেষণ (Gemini + অফলাইন মেন্টর)"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item {
                AppCard(accentColor = CyanVivid, onClick = onOpenPetTracker) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ColorIconBadge(Icons.Default.DirectionsRun, listOf(CyanVivid, TealVivid))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.petTrackerTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = strings.tr(
                                    "1000m run timing, strength log & official RRB Group D PET norms",
                                    "১০০০ মিটার দৌড়ের সময়, স্ট্রেংথ লগ ও অফিসিয়াল RRB Group D PET নিয়ম"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Theme & Language
            item {
                AppCard {
                    Text(strings.tr("Appearance & Language", "থিম ও ভাষা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.tr("Premium Dark Theme", "প্রিমিয়াম ডার্ক থিম"))
                        Switch(checked = prefs.isDarkTheme, onCheckedChange = onSetDarkTheme)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = prefs.languageCode == "bn", onClick = { onSetLanguage("bn") }, label = { Text("বাংলা (Bengali)") })
                        FilterChip(selected = prefs.languageCode == "en", onClick = { onSetLanguage("en") }, label = { Text("English") })
                    }
                }
            }

            // Gemini API Key
            item {
                AppCard(accentColor = EmeraldPrimary, onClick = { showGeminiKeyDialog = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            ColorIconBadge(Icons.Default.Key, listOf(EmeraldPrimary, TealVivid))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(strings.tr("Gemini API Key (AI Mentor)", "Gemini API Key (AI মেন্টর)"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (prefs.hasGeminiKey) {
                                        strings.tr("Configured (Encrypted via AndroidKeyStore)", "সেট করা আছে (AndroidKeyStore এনক্রিপ্টেড)")
                                    } else {
                                        strings.tr("Not set (Offline Mentor active)", "সেট করা নেই (অফলাইন মেন্টর সক্রিয়)")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusPill(
                            text = if (prefs.hasGeminiKey) strings.tr("Secured", "সুরক্ষিত") else strings.tr("Set Key", "Key সেট করুন"),
                            color = EmeraldPrimary
                        )
                    }
                }
            }

            // Notifications
            item {
                val hasPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true

                AppCard(accentColor = SubtleBlue) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ColorIconBadge(Icons.Default.Notifications, listOf(SubtleBlue, IndigoVivid), size = 38.dp, iconSize = 20.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.tr("Notifications & WorkManager Alerts", "নোটিফিকেশন ও রিমাইন্ডার"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (!hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(onClick = { notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text(strings.tr("Grant Notification Permission", "নোটিফিকেশন অনুমতি দিন"))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(strings.tr("Enable Reminders", "রিমাইন্ডার চালু করুন"))
                        Switch(
                            checked = prefs.notificationsEnabled,
                            onCheckedChange = { onUpdateNotifications(it, prefs.dailyReminderEnabled, prefs.revisionReminderEnabled, prefs.mockReminderEnabled, prefs.syllabusReminderEnabled) }
                        )
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(strings.tr("Daily Study Targets", "দৈনিক পড়ার টার্গেট"))
                        Switch(
                            checked = prefs.dailyReminderEnabled,
                            onCheckedChange = { onUpdateNotifications(prefs.notificationsEnabled, it, prefs.revisionReminderEnabled, prefs.mockReminderEnabled, prefs.syllabusReminderEnabled) }
                        )
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(strings.tr("Overdue & Due Revisions", "বকেয়া ও আজকের রিভিশন"))
                        Switch(
                            checked = prefs.revisionReminderEnabled,
                            onCheckedChange = { onUpdateNotifications(prefs.notificationsEnabled, prefs.dailyReminderEnabled, it, prefs.mockReminderEnabled, prefs.syllabusReminderEnabled) }
                        )
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(strings.tr("Weekly Mock Test & Syllabus", "সাপ্তাহিক মক টেস্ট ও সিলেবাস"))
                        Switch(
                            checked = prefs.mockReminderEnabled,
                            onCheckedChange = { onUpdateNotifications(prefs.notificationsEnabled, prefs.dailyReminderEnabled, prefs.revisionReminderEnabled, it, it) }
                        )
                    }
                    OutlinedButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPerm) {
                            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ReminderScheduler.triggerImmediateCheck(context)
                        }
                    }) {
                        Text(strings.tr("Run Reminder Check Now", "এখনই রিমাইন্ডার চেক করুন"))
                    }
                }
            }

            // Data Backup & Restore
            item {
                AppCard(accentColor = OrangeVivid) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ColorIconBadge(Icons.Default.Backup, listOf(OrangeVivid, IndigoVivid), size = 38.dp, iconSize = 20.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.tr("Data Backup, Restore & CSV Export", "ডেটা ব্যাকআপ, রিস্টোর ও CSV এক্সপোর্ট"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    pendingExportText = onGenerateJsonBackup()
                                    createDocumentLauncher.launch("group_d_mission_backup.json")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text(strings.tr("JSON Backup", "JSON ব্যাকআপ")) }
                        OutlinedButton(
                            onClick = { restoreDocumentLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text(strings.tr("JSON Restore", "JSON রিস্টোর")) }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            OutlinedButton(onClick = {
                                scope.launch {
                                    pendingExportText = onGenerateMistakesCsv()
                                    createDocumentLauncher.launch("mistakes_export.csv")
                                }
                            }) { Text("Export Mistakes CSV") }
                        }
                        item {
                            OutlinedButton(onClick = {
                                scope.launch {
                                    pendingExportText = onGenerateSessionsCsv()
                                    createDocumentLauncher.launch("study_sessions.csv")
                                }
                            }) { Text("Export Study CSV") }
                        }
                        item {
                            OutlinedButton(onClick = {
                                scope.launch {
                                    pendingExportText = onGenerateMockCsv()
                                    createDocumentLauncher.launch("mock_results.csv")
                                }
                            }) { Text("Export Mocks CSV") }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { showResetConfirm = true }) {
                        Text("Reset All Progress Data", color = CoralError)
                    }
                }
            }

            // About App
            item {
                AppCard {
                    Text("About Group D Mission", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Version 1.0.0 • Offline-first native Android RRB Group D preparation system built with Kotlin, Jetpack Compose, Material 3, Room & WorkManager.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showProfileDialog) {
        EditProfileDialog(
            initialName = prefs.userName,
            initialTarget = prefs.examTarget,
            initialCat = prefs.category,
            initialGender = prefs.gender,
            onDismiss = { showProfileDialog = false },
            onSave = { name, target, cat, gender ->
                onUpdateProfile(name, target, cat, gender)
                showProfileDialog = false
            }
        )
    }

    if (showGeminiKeyDialog) {
        GeminiKeyDialog(
            hasKey = prefs.hasGeminiKey,
            onDismiss = { showGeminiKeyDialog = false },
            onSave = { key ->
                onSaveGeminiKey(key)
                showGeminiKeyDialog = false
            }
        )
    }

    state.pendingRestoreValidation?.let { validation ->
        val payload = validation.payload
        if (payload != null) {
            ConfirmDangerDialog(
                title = "Confirm Backup Restore",
                message = "Backup validated cleanly:\n${validation.summary}\n\nRestoring will replace current local records. Proceed?",
                confirmText = "Restore Backup",
                cancelText = "Cancel",
                onConfirm = { onConfirmRestore(payload) },
                onDismiss = onCancelRestore
            )
        }
    }

    if (showResetConfirm) {
        ConfirmDangerDialog(
            title = "Reset All Progress?",
            message = "This will permanently delete all logged study sessions, mock tests, mistakes, revisions, and custom chapters. Export a JSON backup first!",
            confirmText = "Reset Everything",
            cancelText = "Cancel",
            onConfirm = {
                showResetConfirm = false
                onResetAll()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialTarget: String,
    initialCat: ExamCategory,
    initialGender: UserGender,
    onDismiss: () -> Unit,
    onSave: (String, String, ExamCategory, UserGender) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var target by remember { mutableStateOf(initialTarget) }
    var cat by remember { mutableStateOf(initialCat) }
    var gender by remember { mutableStateOf(initialGender) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Exam Target") })
                Text("Category:")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExamCategory.entries) { c ->
                        FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.name) })
                    }
                }
                Text("Gender (for PET Norms):")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserGender.entries.forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g.name) })
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(name, target, cat, gender) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun GeminiKeyDialog(
    hasKey: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var rawKey by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gemini API Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Your API key is encrypted using AndroidKeyStore AES-256-GCM and stored only on this device. Leave blank and save to remove.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = rawKey,
                    onValueChange = { rawKey = it },
                    label = { Text(if (hasKey) "Enter new key (or blank to clear)" else "Paste Gemini API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
        },
        confirmButton = { Button(onClick = { onSave(rawKey) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
