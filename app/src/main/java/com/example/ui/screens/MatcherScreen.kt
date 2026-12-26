package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EligibilityStatus
import com.example.data.MatchAssessment
import com.example.data.StudentProfile
import com.example.ui.AiTaskState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VerificationBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg

@Composable
fun MatcherScreen(
    profile: StudentProfile,
    matches: List<MatchAssessment>,
    aiState: AiTaskState,
    onRunFullMatch: () -> Unit,
    onEditProfile: () -> Unit,
    onTrackMatch: (String) -> Unit,
    onDraftEssay: (String) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Navy900,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "GEMINI POWERED • GROUNDED IN OFFICIAL DATA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gold400
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AI Eligibility Matcher",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Evaluates your nationality, GPA, English score, work experience, and funding needs strictly against verified database records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onRunFullMatch,
                            enabled = aiState !is AiTaskState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Gold500,
                                contentColor = Navy950
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("run_full_ai_match_btn")
                        ) {
                            if (aiState is AiTaskState.Loading) {
                                CircularProgressIndicator(color = Navy950, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Evaluating...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Run Assessment", fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = onEditProfile,
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "Profile ${profile.completenessPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
            }
        }

        when (aiState) {
            is AiTaskState.Error -> item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            is AiTaskState.Success -> item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VerifiedGreenBg,
                    border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = VerifiedGreen,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            else -> Unit
        }

        if (matches.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Psychology,
                    title = "No AI Assessments Yet",
                    subtitle = "Fill out your academic & financial profile, then tap Run Assessment to evaluate verified scholarships with Gemini."
                ) {
                    OutlinedButton(onClick = onEditProfile) {
                        Text("Complete Profile")
                    }
                }
            }
        } else {
            items(matches, key = { it.opportunityId }) { match ->
                MatchCard(
                    match = match,
                    onOpenOfficial = { openExternalUrl(context, match.officialUrl) },
                    onTrack = { onTrackMatch(match.opportunityId) },
                    onDraftEssay = { onDraftEssay(match.opportunityId) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MatchCard(
    match: MatchAssessment,
    onOpenOfficial: () -> Unit,
    onTrack: () -> Unit,
    onDraftEssay: () -> Unit
) {
    val (statusBg, statusFg) = when (match.eligibilityEnum) {
        EligibilityStatus.ELIGIBLE -> VerifiedGreenBg to VerifiedGreen
        EligibilityStatus.PARTIALLY_ELIGIBLE -> WarningAmberBg to WarningAmber
        EligibilityStatus.INELIGIBLE -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.error
        EligibilityStatus.CHECK_OFFICIAL_PORTAL -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "${match.matchScore}% Match",
                    containerColor = Gold100,
                    contentColor = Navy950
                )
                StatusPill(
                    text = match.eligibilityEnum.label,
                    containerColor = statusBg,
                    contentColor = statusFg
                )
                VerificationBadge(match.verificationEnum)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = match.opportunityTitle,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "${match.provider} • ${match.country} • ${match.confidenceEnum.label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            MatchExplanationBox("Why You Qualify", match.whyQualified, VerifiedGreenBg, VerifiedGreen)
            Spacer(modifier = Modifier.height(8.dp))
            MatchExplanationBox("Eligibility Summary", match.eligibilitySummary, MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            MatchExplanationBox("Missing Requirements", match.missingRequirements, WarningAmberBg, WarningAmber)

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Funding: ${match.fundingCoverage}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Deadline: ${match.deadlineNote}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = match.aiDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTrack,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Track", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDraftEssay,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Essay", maxLines = 1)
                }
                Button(
                    onClick = onOpenOfficial,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Portal", maxLines = 1)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun MatchExplanationBox(
    heading: String,
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = heading.uppercase(), style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = text.ifBlank { "Check official portal details." }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
