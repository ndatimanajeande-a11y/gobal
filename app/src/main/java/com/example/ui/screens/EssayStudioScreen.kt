package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.EssayTone
import com.example.data.MotivationDraft
import com.example.data.Opportunity
import com.example.ui.EssayStreamState
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedBg
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EssayStudioScreen(
    opportunities: List<Opportunity>,
    drafts: List<MotivationDraft>,
    streamState: EssayStreamState,
    initialOpportunityId: String?,
    isBusy: Boolean,
    onGenerate: (Opportunity?, String, EssayTone, Int, String, String) -> Unit,
    onSaveDraft: (String, String, String, String, EssayTone, String, String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedOppId by rememberSaveable { mutableStateOf(initialOpportunityId.orEmpty()) }
    var oppMenuExpanded by remember { mutableStateOf(false) }

    val selectedOpp = remember(selectedOppId, opportunities) {
        opportunities.firstOrNull { it.id == selectedOppId }
    }

    var editingDraftId by rememberSaveable { mutableStateOf("") }
    var draftTitle by rememberSaveable { mutableStateOf("") }
    var targetProgram by rememberSaveable { mutableStateOf(selectedOpp?.title.orEmpty()) }
    var selectedTone by rememberSaveable { mutableStateOf(EssayTone.ACADEMIC) }
    var targetWords by rememberSaveable { mutableIntStateOf(500) }
    var notes by rememberSaveable { mutableStateOf("") }
    var outputText by rememberSaveable { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }

    LaunchedEffect(initialOpportunityId, opportunities) {
        if (!initialOpportunityId.isNullOrBlank() && targetProgram.isBlank()) {
            val found = opportunities.firstOrNull { it.id == initialOpportunityId }
            if (found != null) {
                selectedOppId = found.id
                targetProgram = found.title
                draftTitle = "${found.title} Statement"
            }
        }
    }

    LaunchedEffect(streamState) {
        when (streamState) {
            is EssayStreamState.Streaming -> outputText = streamState.text
            is EssayStreamState.Complete -> outputText = streamState.text
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("AI Essay Studio") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("essay_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "DRAFT CONFIGURATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold700,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        ExposedDropdownMenuBox(
                            expanded = oppMenuExpanded,
                            onExpandedChange = { oppMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedOpp?.title ?: "Custom / Unlisted Program",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Link Verified Opportunity (Optional)") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = oppMenuExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = oppMenuExpanded,
                                onDismissRequest = { oppMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Custom / Unlisted Program") },
                                    onClick = {
                                        selectedOppId = ""
                                        oppMenuExpanded = false
                                    }
                                )
                                opportunities.forEach { opp ->
                                    DropdownMenuItem(
                                        text = { Text(opp.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        onClick = {
                                            selectedOppId = opp.id
                                            targetProgram = opp.title
                                            if (draftTitle.isBlank()) draftTitle = "${opp.title} Essay"
                                            oppMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = targetProgram,
                            onValueChange = { targetProgram = it },
                            label = { Text("Target Program / Scholarship *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("essay_program_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = draftTitle,
                            onValueChange = { draftTitle = it },
                            label = { Text("Draft Title") },
                            placeholder = { Text("e.g., Chevening Leadership Draft v1") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Tone",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EssayTone.entries.forEach { tone ->
                                FilterChip(
                                    selected = selectedTone == tone,
                                    onClick = { selectedTone = tone },
                                    label = { Text(tone.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Target Length",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(350, 500, 750).forEach { count ->
                                FilterChip(
                                    selected = targetWords == count,
                                    onClick = { targetWords = count },
                                    label = { Text("$count words") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Prompt Questions / Key Achievements") },
                            placeholder = { Text("Mention measurable impact, research goals, or prompt limits") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onGenerate(
                                    selectedOpp,
                                    targetProgram.trim(),
                                    selectedTone,
                                    targetWords,
                                    notes.trim(),
                                    outputText.trim()
                                )
                            },
                            enabled = streamState !is EssayStreamState.Loading && streamState !is EssayStreamState.Streaming,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_essay_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Navy950,
                                contentColor = Gold500
                            )
                        ) {
                            if (streamState is EssayStreamState.Loading || streamState is EssayStreamState.Streaming) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Gold500,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Writing with Gemini…", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (outputText.isBlank()) "Generate Motivation Letter" else "Refine Current Draft",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (streamState is EssayStreamState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorRedBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = streamState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val wordCount = outputText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DRAFT EDITOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold700,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$wordCount words",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = outputText,
                            onValueChange = { outputText = it },
                            placeholder = { Text("Your tailored motivation letter will stream here. You can edit it freely before saving.") },
                            minLines = 7,
                            maxLines = 18,
                            modifier = Modifier.fillMaxWidth().testTag("essay_output_editor")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveDraft(
                                        editingDraftId,
                                        selectedOppId,
                                        draftTitle.ifBlank { "$targetProgram Draft" },
                                        targetProgram.trim(),
                                        selectedTone,
                                        notes.trim(),
                                        outputText.trim()
                                    )
                                },
                                enabled = outputText.isNotBlank() && !isBusy,
                                modifier = Modifier.weight(1f).testTag("save_draft_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Navy900,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("GlobalPath Essay", outputText))
                                    copiedNotice = true
                                },
                                enabled = outputText.isNotBlank(),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy draft", modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, draftTitle.ifBlank { targetProgram })
                                        putExtra(Intent.EXTRA_TEXT, outputText)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share motivation letter"))
                                },
                                enabled = outputText.isNotBlank(),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Share draft", modifier = Modifier.size(18.dp))
                            }
                        }
                        if (copiedNotice) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Copied to clipboard.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold700
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "SAVED DRAFTS (${drafts.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold700,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }

            if (drafts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.AutoAwesome,
                        title = "No saved drafts yet",
                        subtitle = "Generate a tailored statement with Gemini and save versions here for every scholarship."
                    )
                }
            } else {
                items(drafts, key = { it.id }) { draft ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingDraftId = draft.id
                                selectedOppId = draft.opportunityId
                                draftTitle = draft.title
                                targetProgram = draft.targetProgram
                                selectedTone = draft.toneEnum
                                notes = draft.promptNotes
                                outputText = draft.content
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = draft.title.ifBlank { draft.targetProgram },
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${draft.toneEnum.label} • ${draft.wordCount} words",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteDraft(draft.id) }) {
                                Icon(
                                    Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete draft",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
