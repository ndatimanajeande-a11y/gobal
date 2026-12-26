package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FundingType
import com.example.data.Opportunity
import com.example.data.OpportunityCategory
import com.example.data.StudyLevel
import com.example.data.VerificationStatus
import com.example.ui.components.VerificationBadge
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    isAdmin: Boolean,
    opportunities: List<Opportunity>,
    isBusy: Boolean,
    onSeedCatalog: () -> Unit,
    onUpsertOpportunity: (Opportunity, () -> Unit) -> Unit,
    onDeleteOpportunity: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingOpp by remember { mutableStateOf<Opportunity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Admin Console") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingOpp = Opportunity()
                        showEditor = true
                    },
                    containerColor = Navy950,
                    contentColor = Gold500,
                    modifier = Modifier.testTag("admin_add_opportunity_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add opportunity")
                }
            }
        }
    ) { innerPadding ->
        if (!isAdmin) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Admin access required", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Only verified GlobalPath administrators can create, verify, or delete directory listings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        val verifiedCount = opportunities.count { it.verificationEnum == VerificationStatus.VERIFIED }
        val openCount = opportunities.count { it.cycleOpen }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy900)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AdminStat("Total", "${opportunities.size}")
                            AdminStat("Verified", "$verifiedCount")
                            AdminStat("Open", "$openCount")
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onSeedCatalog,
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_seed_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Navy950),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Seed Verified Catalog to Firestore", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            items(opportunities, key = { it.id }) { opp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VerificationBadge(opp.verificationEnum)
                            Text(
                                text = if (opp.cycleOpen) "Cycle Open" else "Closed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(opp.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(opp.provider, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = {
                                editingOpp = opp
                                showEditor = true
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit opportunity")
                            }
                            IconButton(onClick = { onDeleteOpportunity(opp.id) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete opportunity", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor && editingOpp != null) {
        AdminOpportunityDialog(
            initial = editingOpp!!,
            onDismiss = { showEditor = false },
            onSave = { updated ->
                onUpsertOpportunity(updated) { showEditor = false }
            }
        )
    }
}

@Composable
private fun AdminStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Gold500, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
    }
}

@Composable
private fun AdminOpportunityDialog(
    initial: Opportunity,
    onDismiss: () -> Unit,
    onSave: (Opportunity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var provider by remember { mutableStateOf(initial.provider) }
    var country by remember { mutableStateOf(initial.country) }
    var fundingCoverage by remember { mutableStateOf(initial.fundingCoverage) }
    var deadlineNote by remember { mutableStateOf(initial.deadlineNote) }
    var officialUrl by remember { mutableStateOf(initial.officialUrl) }
    var summary by remember { mutableStateOf(initial.summary) }
    var eligibility by remember { mutableStateOf(initial.eligibilityCriteria) }
    var lastVerified by remember { mutableStateOf(initial.lastVerifiedDate.ifBlank { "2026-12-26" }) }
    var category by remember { mutableStateOf(initial.category) }
    var studyLevel by remember { mutableStateOf(initial.studyLevel) }
    var fundingType by remember { mutableStateOf(initial.fundingType) }
    var verificationStatus by remember { mutableStateOf(initial.verificationStatus) }
    var cycleOpen by remember { mutableStateOf(initial.cycleOpen) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "New Opportunity" else "Edit Opportunity") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(420.dp)
            ) {
                item { OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = provider, onValueChange = { provider = it }, label = { Text("Provider *") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Host Country") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = officialUrl, onValueChange = { officialUrl = it }, label = { Text("Official URL *") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = fundingCoverage, onValueChange = { fundingCoverage = it }, label = { Text("Funding Coverage") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = deadlineNote, onValueChange = { deadlineNote = it }, label = { Text("Deadline Note") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = lastVerified, onValueChange = { lastVerified = it }, label = { Text("Last Verified (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = eligibility, onValueChange = { eligibility = it }, label = { Text("Eligibility Criteria") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OpportunityCategory.entries.forEach { cat ->
                            FilterChip(selected = category == cat.name, onClick = { category = cat.name }, label = { Text(cat.label) })
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudyLevel.entries.forEach { lvl ->
                            FilterChip(selected = studyLevel == lvl.name, onClick = { studyLevel = lvl.name }, label = { Text(lvl.label) })
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FundingType.entries.forEach { f ->
                            FilterChip(selected = fundingType == f.name, onClick = { fundingType = f.name }, label = { Text(f.label) })
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VerificationStatus.entries.forEach { v ->
                            FilterChip(selected = verificationStatus == v.name, onClick = { verificationStatus = v.name }, label = { Text(v.label) })
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cycle Open")
                        Switch(checked = cycleOpen, onCheckedChange = { cycleOpen = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            provider = provider.trim(),
                            country = country.trim(),
                            officialUrl = officialUrl.trim(),
                            fundingCoverage = fundingCoverage.trim(),
                            deadlineNote = deadlineNote.trim(),
                            lastVerifiedDate = lastVerified.trim(),
                            summary = summary.trim(),
                            eligibilityCriteria = eligibility.trim(),
                            category = category,
                            studyLevel = studyLevel,
                            fundingType = fundingType,
                            verificationStatus = verificationStatus,
                            cycleOpen = cycleOpen
                        )
                    )
                },
                enabled = title.isNotBlank() && provider.isNotBlank() && officialUrl.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
