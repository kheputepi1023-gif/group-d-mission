package com.rrb.groupdmission.ui.screens.profile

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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.ProfileUiState

@Composable
fun AiMentorScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onAskMentor: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var promptInput by remember { mutableStateOf("") }
    val snapshot = state.snapshot

    val quickPrompts = if (strings.isBn) {
        listOf(
            "আমার দুর্বল অধ্যায় ও সমাধান পরিকল্পনা দাও",
            "আজকের টাস্ক ও ব্যাকলগ কমানোর পরামর্শ দাও",
            "আমার মক টেস্ট সঠিকতা ও নেগেটিভ মার্কিং বিশ্লেষণ করো",
            "আমার ভুলের ধরন (C/F/S/Q/M) পরীক্ষা করো"
        )
    } else {
        listOf(
            "Detect my weakest chapters & recovery plan",
            "Suggest today's tasks & clear backlog",
            "Analyze my mock test accuracy & negative marking",
            "Check my mistake pattern (C/F/S/Q/M)"
        )
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.aiMentorTitle, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Live DB Context Banner
            snapshot?.let { snap ->
                AppCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.tr("Grounded in Your Real DB Stats", "আপনার আসল ডেটাবেস পরিসংখ্যানের উপর ভিত্তি করে"), fontWeight = FontWeight.Bold)
                            Text(
                                text = strings.tr(
                                    "Prep ${snap.overallPreparationPercent}% • Acc ${"%.1f".format(snap.overallAccuracyPercent)}% • Overdue Rev ${snap.overdueRevisionsCount} • Streak ${snap.currentStreakDays}d",
                                    "প্রস্তুতি ${snap.overallPreparationPercent}% • সঠিকতা ${"%.1f".format(snap.overallAccuracyPercent)}% • বকেয়া রিভিশন ${snap.overdueRevisionsCount} • স্ট্রিক ${snap.currentStreakDays} দিন"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = if (state.preferences.hasGeminiKey) strings.tr("Gemini + Fallback", "Gemini + অফলাইন") else strings.tr("Offline Mode", "অফলাইন মোড"),
                            color = if (state.preferences.hasGeminiKey) EmeraldPrimary else SubtleBlue
                        )
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { qp ->
                    AssistChip(onClick = { onAskMentor(qp) }, label = { Text(qp) })
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.mentorMessages.isEmpty()) {
                    item {
                        AppCard {
                            Text(
                                text = strings.tr(
                                    "Ask a question or tap any quick prompt above. All recommendations use your actual Room database statistics (never fabricated data), and work offline via the built-in Mentor Engine.",
                                    "যেকোনো প্রশ্ন লিখুন বা উপরের কুইক প্রম্পটগুলোতে ট্যাপ করুন। সব পরামর্শ আপনার আসল ডেটাবেস থেকে তৈরি হয় এবং ইন্টারনেট ছাড়াও অফলাইনে কাজ করে।"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.mentorMessages, key = { it.id }) { msg ->
                        AppCard {
                            StatusPill(
                                text = msg.sourceLabel,
                                color = if (msg.isUser) SubtleBlue else EmeraldPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                if (state.mentorLoading) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing your study records...")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text(strings.tr("Ask AI Mentor about your progress...", "আপনার প্রস্তুতি নিয়ে AI মেন্টরকে জিজ্ঞাসা করুন...")) },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                IconButton(
                    onClick = {
                        onAskMentor(promptInput)
                        promptInput = ""
                    },
                    enabled = promptInput.isNotBlank() && !state.mentorLoading
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }
}
