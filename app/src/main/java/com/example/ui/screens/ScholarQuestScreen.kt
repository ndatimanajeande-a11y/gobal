package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameProgress
import com.example.data.HiddenSecret
import com.example.data.QuestChallenge
import com.example.data.ScholarQuestData
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScholarQuestScreen(
    progress: GameProgress,
    highScore: Long,
    onSubmitChoice: (QuestChallenge, Int) -> Unit,
    onDiscoverSecret: (HiddenSecret) -> Unit,
    onResetScore: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    val challenges = ScholarQuestData.challenges
    val secrets = ScholarQuestData.secrets
    val maxPoints = challenges.sumOf { it.points } + secrets.sumOf { it.rewardPoints }
    val progressFraction = (progress.score.toFloat() / maxPoints.coerceAtLeast(1)).coerceIn(0f, 1f)
    val questVaultSecret = secrets.firstOrNull { it.id == "secret_quest_vault" }
    val questSecretFound = questVaultSecret?.id in progress.discoveredSecretIds

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Scholar Quest") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quest_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("quest_reset_icon_button")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = "Reset score to 0")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Scoreboard Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("quest_scoreboard_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(Navy950, Navy900, Navy800)))
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Gold500.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Gold400)
                                    }
                                    Column {
                                        Text("CURRENT SCORE", style = MaterialTheme.typography.labelSmall, color = Gold400, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = progress.rankTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Gold500.copy(alpha = 0.22f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Gold400, modifier = Modifier.size(14.dp))
                                        Text("${progress.streak} streak", style = MaterialTheme.typography.labelSmall, color = Gold100, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${progress.score}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("quest_score_value")
                                )
                                Text(
                                    text = "/ $maxPoints pts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.65f),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = Gold500,
                                trackColor = Color.White.copy(alpha = 0.16f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Choices: ${progress.correctChoiceIds.size}/${challenges.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "Best: $highScore pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold400,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Secrets: ${progress.discoveredSecretIds.size}/${secrets.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold100
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "ACHIEVEMENTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold700,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                val badges = listOf(
                    Triple("First Step", "Answer 1 choice right", progress.correctChoiceIds.isNotEmpty()),
                    Triple("Hot Streak", "Reach a 3x streak", progress.streak >= 3L),
                    Triple("Secret Seeker", "Find 2 hidden secrets", progress.discoveredSecretIds.size >= 2),
                    Triple("High Achiever", "Score 300+ pts", maxOf(progress.score, highScore) >= 300L)
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    badges.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (title, desc, unlocked) ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (unlocked) Gold100.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (unlocked) Gold500 else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = if (unlocked) Gold700 else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "CORRECT CHOICE CHALLENGES",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold700,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            items(challenges, key = { it.id }) { challenge ->
                val isAnswered = challenge.id in progress.answeredChoiceIds
                val isCorrect = challenge.id in progress.correctChoiceIds

                Card(
                    modifier = Modifier.fillMaxWidth().testTag("quest_challenge_${challenge.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isCorrect -> VerifiedGreen.copy(alpha = 0.5f)
                            isAnswered -> ErrorRed.copy(alpha = 0.4f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = challenge.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = when {
                                    isCorrect -> VerifiedGreenBg
                                    isAnswered -> ErrorRedBg
                                    else -> Gold100
                                }
                            ) {
                                Text(
                                    text = when {
                                        isCorrect -> "+${challenge.points} pts ✓"
                                        isAnswered -> "0 pts"
                                        else -> "+${challenge.points} pts"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isCorrect -> VerifiedGreen
                                        isAnswered -> ErrorRed
                                        else -> Gold700
                                    },
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = challenge.scenario,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        challenge.options.forEachIndexed { idx, optionText ->
                            val isRightOption = idx == challenge.correctIndex
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .testTag("quest_option_${challenge.id}_$idx")
                                    .clickable(enabled = !isAnswered) {
                                        onSubmitChoice(challenge, idx)
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isAnswered && isRightOption -> VerifiedGreenBg
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isAnswered && isRightOption) VerifiedGreen else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isAnswered && isRightOption) VerifiedGreen else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isAnswered && isRightOption) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isAnswered && isRightOption) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Correct option", tint = VerifiedGreen, modifier = Modifier.size(18.dp))
                                    } else if (isAnswered && !isCorrect) {
                                        Icon(Icons.Filled.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        if (isAnswered) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = challenge.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "HIDDEN SECRETS (${progress.discoveredSecretIds.size}/${secrets.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold700,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            items(secrets, key = { it.id }) { secret ->
                val unlocked = secret.id in progress.discoveredSecretIds
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) Gold100.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) Gold500 else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) Navy900 else MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = if (unlocked) "Unlocked secret" else "Locked secret",
                                tint = if (unlocked) Gold500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(secret.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "+${secret.rewardPoints} pts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold700,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (unlocked) secret.insiderTip else "Hint: ${secret.hint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Subtle Footer containing Hidden Secret #3!
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Every scholar starts at 0 points.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(
                        onClick = { questVaultSecret?.let(onDiscoverSecret) },
                        modifier = Modifier.testTag("secret_meridian_star")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Meridian star seal",
                            tint = if (questSecretFound) Gold500 else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quest_reset_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Score to 0")
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Score to 0?") },
            text = { Text("This clears your Scholar Quest score, streak, answered choices, and discovered secrets so you can replay from 0 points.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetScore()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) { Text("Reset to 0") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
