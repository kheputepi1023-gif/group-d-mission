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
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = strings.navPractice, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Total local question bank: ${state.questions.size} • Mock tests taken: ${state.mockResults.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricTile(
                    label = "Science Unique Solved",
                    value = "${state.scienceUniqueAttempted}/9000",
                    subtitle = "${state.scienceBankCount} in bank",
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatMetricTile(
                    label = "Mock Avg Net Score",
                    value = "${"%.2f".format(avgMock)}",
                    subtitle = "${state.mockResults.size} tests",
                    accent = SubtleBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            PracticeNavCard(
                icon = Icons.Default.Biotech,
                title = strings.scienceMcqTitle,
                subtitle = "Physics, Chemistry & Biology • CSV/JSON import • First-time & repeated accuracy tracking",
                badge = "${state.scienceBankCount} Qs",
                onClick = onOpenScienceMcq
            )
        }
        item {
            PracticeNavCard(
                icon = Icons.Default.Public,
                title = strings.gkCaTitle,
                subtitle = "13 RRB GA categories • Dated Current Affairs with verified source • Manual & bulk import",
                badge = "$gaCount Qs",
                onClick = onOpenGkCa
            )
        }
        item {
            PracticeNavCard(
                icon = Icons.Default.Assignment,
                title = strings.mockTestsTitle,
                subtitle = "Full CBT (100Q / 90m / -1/3), Subject, Chapter, PYQ & Custom tests + Score Chart",
                badge = "${state.mockResults.size} done",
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
    onClick: () -> Unit
) {
    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = badge, color = SubtleBlue)
        }
    }
}
