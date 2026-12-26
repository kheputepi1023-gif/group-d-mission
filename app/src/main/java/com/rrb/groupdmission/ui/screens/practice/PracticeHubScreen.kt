package com.rrb.groupdmission.ui.screens.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.ColorIconBadge
import com.rrb.groupdmission.ui.components.GradientActionButton
import com.rrb.groupdmission.ui.components.GradientHeroCard
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.DeepBlue
import com.rrb.groupdmission.ui.theme.EmeraldDark
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.GoldVivid
import com.rrb.groupdmission.ui.theme.IndigoVivid
import com.rrb.groupdmission.ui.theme.OrangeVivid
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.theme.TealVivid
import com.rrb.groupdmission.ui.theme.VioletVivid
import com.rrb.groupdmission.ui.viewmodel.PracticeUiState

@Composable
fun PracticeHubScreen(
    state: PracticeUiState,
    onOpenScienceMcq: () -> Unit,
    onOpenGkCa: () -> Unit,
    onOpenMockTest: () -> Unit
) {
    val strings = LocalAppStrings.current
    val gaCount = state.questions.count { it.subjectId == SubjectId.GENERAL_AWARENESS.code }
    val avgMock = if (state.mockResults.isEmpty()) 0f else state.mockResults.map { it.netScore }.average().toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = strings.navPractice, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = strings.tr(
                    "Total local question bank: ${state.questions.size} • Mock tests taken: ${state.mockResults.size}",
                    "মোট লোকাল প্রশ্ন ব্যাংক: ${state.questions.size}টি • মক টেস্ট দেওয়া হয়েছে: ${state.mockResults.size}টি"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Gradient Practice & Mock Hero Banner
        item {
            GradientHeroCard(
                gradientColors = listOf(VioletVivid, IndigoVivid, DeepBlue)
            ) {
                Text(
                    text = strings.tr("RRB Group D Practice Arena", "RRB গ্রুপ ডি অনুশীলন অ্যারেনা"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.tr(
                        "Science Target: ${state.scienceUniqueAttempted} / 9,000 unique MCQs",
                        "বিজ্ঞান লক্ষ্য: ${state.scienceUniqueAttempted} / ৯,০০০ ইউনিক MCQ"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (state.scienceUniqueAttempted / 9000f).coerceIn(0.01f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = GoldVivid,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                GradientActionButton(
                    text = strings.tr("Launch CBT Mock Test", "CBT মক টেস্ট শুরু করুন"),
                    icon = Icons.Default.PlayArrow,
                    gradientColors = listOf(EmeraldPrimary, TealVivid),
                    onClick = onOpenMockTest,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricTile(
                    label = strings.tr("Science Unique Solved", "বিজ্ঞান ইউনিক সমাধান"),
                    value = "${state.scienceUniqueAttempted}/9000",
                    subtitle = "${state.scienceBankCount} ${strings.tr("in bank", "প্রশ্ন ব্যাংকে")}",
                    accent = EmeraldPrimary,
                    icon = Icons.Default.Quiz,
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    label = strings.tr("Mock Avg Net Score", "মক গড় নেট স্কোর"),
                    value = "${"%.2f".format(avgMock)}",
                    subtitle = "${state.mockResults.size} ${strings.tr("tests", "টি টেস্ট")}",
                    accent = SubtleBlue,
                    icon = Icons.Default.Assignment,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            PracticeNavCard(
                icon = Icons.Default.Biotech,
                title = strings.scienceMcqTitle,
                subtitle = strings.tr(
                    "Physics, Chemistry & Biology • CSV/JSON import • First-time & repeated accuracy tracking",
                    "পদার্থ, রসায়ন ও জীববিজ্ঞান • CSV/JSON ইমপোর্ট • প্রথমবার ও রিপিট সঠিকতা ট্র্যাকিং"
                ),
                badge = "${state.scienceBankCount} Q",
                gradientColors = listOf(TealVivid, EmeraldDark),
                onClick = onOpenScienceMcq
            )
        }
        item {
            PracticeNavCard(
                icon = Icons.Default.Public,
                title = strings.gkCaTitle,
                subtitle = strings.tr(
                    "13 RRB GA categories • Dated Current Affairs with verified source • Manual & bulk import",
                    "১৩টি RRB GK বিভাগ • তারিখ ও সূত্রসহ সাম্প্রতিক ঘটনাবলি • ম্যানুয়াল ও বাল্ক ইমপোর্ট"
                ),
                badge = "$gaCount Q",
                gradientColors = listOf(AmberWarning, OrangeVivid),
                onClick = onOpenGkCa
            )
        }
        item {
            PracticeNavCard(
                icon = Icons.Default.Assignment,
                title = strings.mockTestsTitle,
                subtitle = strings.tr(
                    "Full CBT (100Q / 90m / -1/3), Subject, Chapter, PYQ & Custom tests + Score Chart",
                    "পূর্ণ CBT (১০০ প্রশ্ন / ৯০ মি / -১/৩), বিষয়, অধ্যায়, PYQ ও কাস্টম টেস্ট + গ্রাফ"
                ),
                badge = "${state.mockResults.size} ${strings.tr("done", "টি")}",
                gradientColors = listOf(IndigoVivid, VioletVivid),
                onClick = onOpenMockTest
            )
        }
    }
}

@Composable
private fun PracticeNavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    val accent = gradientColors.first()
    AppCard(accentColor = accent, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ColorIconBadge(icon = icon, gradientColors = gradientColors)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = badge, color = accent)
        }
    }
}
