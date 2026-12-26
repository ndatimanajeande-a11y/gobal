package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CvPdfExporter
import com.example.data.CvProfile
import com.example.data.DocumentRecord
import com.example.data.LocalVaultStorage
import com.example.data.VaultDocType
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsCvScreen(
    userId: String,
    fullName: String,
    email: String,
    cvProfile: CvProfile,
    documents: List<DocumentRecord>,
    isBusy: Boolean,
    onSaveCv: (CvProfile) -> Unit,
    onImportDocument: (Uri, String, VaultDocType) -> Unit,
    onDeleteDocument: (DocumentRecord) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // CV state
    var headline by rememberSaveable { mutableStateOf(cvProfile.headline) }
    var phone by rememberSaveable { mutableStateOf(cvProfile.phone) }
    var location by rememberSaveable { mutableStateOf(cvProfile.location) }
    var linkedinUrl by rememberSaveable { mutableStateOf(cvProfile.linkedinUrl) }
    var summary by rememberSaveable { mutableStateOf(cvProfile.summary) }
    var skillsText by rememberSaveable { mutableStateOf(cvProfile.skills.joinToString(", ")) }
    var awardsText by rememberSaveable { mutableStateOf(cvProfile.awards.joinToString("\n")) }
    var languagesText by rememberSaveable { mutableStateOf(cvProfile.languages.joinToString(", ")) }
    var educationItems by remember { mutableStateOf(cvProfile.educationItems) }
    var experienceItems by remember { mutableStateOf(cvProfile.experienceItems) }
    var cvLoaded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(cvProfile.updatedAt, cvProfile.headline, cvProfile.educationItems.size) {
        if (!cvLoaded && (cvProfile.headline.isNotBlank() || cvProfile.summary.isNotBlank() || cvProfile.educationItems.isNotEmpty())) {
            headline = cvProfile.headline
            phone = cvProfile.phone
            location = cvProfile.location
            linkedinUrl = cvProfile.linkedinUrl
            summary = cvProfile.summary
            skillsText = cvProfile.skills.joinToString(", ")
            awardsText = cvProfile.awards.joinToString("\n")
            languagesText = cvProfile.languages.joinToString(", ")
            educationItems = cvProfile.educationItems
            experienceItems = cvProfile.experienceItems
            cvLoaded = true
        }
    }

    var showEduDialog by remember { mutableStateOf(false) }
    var showExpDialog by remember { mutableStateOf(false) }

    // Vault state
    var vaultTitle by rememberSaveable { mutableStateOf("") }
    var selectedDocType by rememberSaveable { mutableStateOf(VaultDocType.TRANSCRIPT) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportDocument(uri, vaultTitle.trim(), selectedDocType)
            vaultTitle = ""
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onImportDocument(uri, vaultTitle.trim(), selectedDocType)
            vaultTitle = ""
        }
    }

    fun buildCurrentCv(): CvProfile = cvProfile.copy(
        headline = headline.trim(),
        phone = phone.trim(),
        location = location.trim(),
        linkedinUrl = linkedinUrl.trim(),
        summary = summary.trim(),
        educationItems = educationItems,
        experienceItems = experienceItems,
        skills = skillsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
        awards = awardsText.split("\n").map { it.trim() }.filter { it.isNotBlank() },
        languages = languagesText.split(",").map { it.trim() }.filter { it.isNotBlank() }
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("CV & Document Vault") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("documents_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("CV Builder") },
                    modifier = Modifier.testTag("tab_cv_builder")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Vault (${documents.size})") },
                    modifier = Modifier.testTag("tab_document_vault")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("HEADER & SUMMARY", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Professional Headline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.weight(1f))
                                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("City, Country") }, singleLine = true, modifier = Modifier.weight(1f))
                                }
                                OutlinedTextField(value = linkedinUrl, onValueChange = { linkedinUrl = it }, label = { Text("LinkedIn / Portfolio URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Academic Summary") }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("EDUCATION (${educationItems.size})", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { showEduDialog = true }) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add")
                                    }
                                }
                                if (educationItems.isEmpty()) {
                                    Text("No education entries yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                educationItems.forEachIndexed { idx, edu ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${edu["degree"].orEmpty()} — ${edu["institution"].orEmpty()}", style = MaterialTheme.typography.titleSmall)
                                            Text(edu["period"].orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { educationItems = educationItems.toMutableList().also { it.removeAt(idx) } }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove education", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("EXPERIENCE (${experienceItems.size})", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { showExpDialog = true }) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add")
                                    }
                                }
                                if (experienceItems.isEmpty()) {
                                    Text("No work or leadership entries yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                experienceItems.forEachIndexed { idx, exp ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${exp["role"].orEmpty()} — ${exp["organization"].orEmpty()}", style = MaterialTheme.typography.titleSmall)
                                            Text(exp["period"].orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { experienceItems = experienceItems.toMutableList().also { it.removeAt(idx) } }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove experience", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("SKILLS, AWARDS & LANGUAGES", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = skillsText, onValueChange = { skillsText = it }, label = { Text("Skills (comma separated)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = awardsText, onValueChange = { awardsText = it }, label = { Text("Honours & Awards (one per line)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = languagesText, onValueChange = { languagesText = it }, label = { Text("Languages (comma separated)") }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onSaveCv(buildCurrentCv()) },
                                enabled = !isBusy,
                                modifier = Modifier.weight(1f).height(50.dp).testTag("save_cv_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy900, contentColor = Color.White)
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save CV")
                            }
                            Button(
                                onClick = {
                                    val snapshot = buildCurrentCv()
                                    scope.launch {
                                        CvPdfExporter.exportAndSharePdf(context, fullName, email, snapshot)
                                            .onFailure { onShowMessage(it.localizedMessage ?: "PDF export failed.") }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(50.dp).testTag("export_cv_pdf_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy950, contentColor = Gold500)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export PDF")
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("ADD TO PRIVATE VAULT", style = MaterialTheme.typography.labelSmall, color = Gold700, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Files are copied into app-private storage (zero broad storage permissions) while document records sync to your account.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = vaultTitle,
                                    onValueChange = { vaultTitle = it },
                                    label = { Text("Document Label (optional)") },
                                    placeholder = { Text("e.g., Official BSc Transcript") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VaultDocType.entries.forEach { type ->
                                        FilterChip(
                                            selected = selectedDocType == type,
                                            onClick = { selectedDocType = type },
                                            label = { Text(type.label) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            openDocLauncher.launch(arrayOf("application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "image/*"))
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("upload_document_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Navy950, contentColor = Gold500)
                                    ) {
                                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Pick File")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("pick_photo_button")
                                    ) {
                                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Pick Photo")
                                    }
                                }
                            }
                        }
                    }

                    if (documents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Description,
                                title = "Your vault is empty",
                                subtitle = "Store transcripts, language certificates, passports, and reference letters ready for upload."
                            )
                        }
                    } else {
                        items(documents, key = { it.id }) { doc ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Gold100),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Description, contentDescription = null, tint = Gold700)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(doc.title.ifBlank { doc.originalName }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        val sizeKb = (doc.sizeBytes / 1024L).coerceAtLeast(1L)
                                        Text("${doc.docTypeEnum.label} • ${sizeKb} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = {
                                        LocalVaultStorage.shareFile(context, userId, doc)
                                            .onFailure { onShowMessage(it.localizedMessage ?: "File unavailable on this device.") }
                                    }) {
                                        Icon(Icons.Filled.Share, contentDescription = "Share document")
                                    }
                                    IconButton(onClick = { onDeleteDocument(doc) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete document", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEduDialog) {
        EntryDialog(
            dialogTitle = "Add Education",
            label1 = "Degree / Program",
            label2 = "Institution",
            label3 = "Period (e.g., 2021–2025)",
            label4 = "Honors / GPA / Notes",
            onDismiss = { showEduDialog = false },
            onAdd = { v1, v2, v3, v4 ->
                educationItems = educationItems + mapOf(
                    "degree" to v1,
                    "institution" to v2,
                    "period" to v3,
                    "details" to v4
                )
                showEduDialog = false
            }
        )
    }

    if (showExpDialog) {
        EntryDialog(
            dialogTitle = "Add Experience",
            label1 = "Role / Title",
            label2 = "Organization",
            label3 = "Period (e.g., 2023–Present)",
            label4 = "Measurable Impact",
            onDismiss = { showExpDialog = false },
            onAdd = { v1, v2, v3, v4 ->
                experienceItems = experienceItems + mapOf(
                    "role" to v1,
                    "organization" to v2,
                    "period" to v3,
                    "details" to v4
                )
                showExpDialog = false
            }
        )
    }
}

@Composable
private fun EntryDialog(
    dialogTitle: String,
    label1: String,
    label2: String,
    label3: String,
    label4: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var f1 by remember { mutableStateOf("") }
    var f2 by remember { mutableStateOf("") }
    var f3 by remember { mutableStateOf("") }
    var f4 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = f1, onValueChange = { f1 = it }, label = { Text(label1) }, singleLine = true)
                OutlinedTextField(value = f2, onValueChange = { f2 = it }, label = { Text(label2) }, singleLine = true)
                OutlinedTextField(value = f3, onValueChange = { f3 = it }, label = { Text(label3) }, singleLine = true)
                OutlinedTextField(value = f4, onValueChange = { f4 = it }, label = { Text(label4) }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(f1.trim(), f2.trim(), f3.trim(), f4.trim()) },
                enabled = f1.isNotBlank() && f2.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
