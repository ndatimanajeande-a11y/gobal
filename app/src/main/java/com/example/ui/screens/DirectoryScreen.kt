package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FundingType
import com.example.data.Opportunity
import com.example.data.OpportunityCategory
import com.example.data.StudyLevel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OpportunityCard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.Gold700

@Composable
fun DirectoryScreen(
    opportunities: List<Opportunity>,
    onOpenOpportunity: (String) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<OpportunityCategory?>(null) }
    var selectedLevel by remember { mutableStateOf<StudyLevel?>(null) }
    var fullFundingOnly by remember { mutableStateOf(false) }
    var openOnly by remember { mutableStateOf(false) }

    val filtered by remember(opportunities, query, selectedCategory, selectedLevel, fullFundingOnly, openOnly) {
        derivedStateOf {
            val q = query.trim().lowercase()
            opportunities.filter { opp ->
                val matchesQuery = q.isEmpty() ||
                    opp.title.lowercase().contains(q) ||
                    opp.provider.lowercase().contains(q) ||
                    opp.country.lowercase().contains(q) ||
                    opp.fieldOfStudy.lowercase().contains(q) ||
                    opp.summary.lowercase().contains(q)
                val matchesCat = selectedCategory == null || opp.categoryEnum == selectedCategory
                val matchesLevel = selectedLevel == null || opp.studyLevelEnum == selectedLevel
                val matchesFunding = !fullFundingOnly || opp.fundingTypeEnum == FundingType.FULL
                val matchesOpen = !openOnly || opp.cycleOpen
                matchesQuery && matchesCat && matchesLevel && matchesFunding && matchesOpen
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "SOURCE-VERIFIED DATABASE",
                style = MaterialTheme.typography.labelSmall,
                color = Gold700
            )
            Text(
                text = "Opportunity Directory",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search scholarship, university, country...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search)) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("directory_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = openOnly,
                    onClick = { openOnly = !openOnly },
                    label = { Text("Open Now") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("filter_open_only")
                )
                FilterChip(
                    selected = fullFundingOnly,
                    onClick = { fullFundingOnly = !fullFundingOnly },
                    label = { Text("Full Funding") },
                    modifier = Modifier.testTag("filter_full_funding")
                )
                OpportunityCategory.entries.take(4).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label) }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudyLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = if (selectedLevel == lvl) null else lvl },
                        label = { Text(lvl.label) }
                    )
                }
            }
            Text(
                text = "${filtered.size} verified ${if (filtered.size == 1) "opportunity" else "opportunities"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.TravelExplore,
                        title = "No matching opportunities",
                        subtitle = "Try clearing a filter chip or broadening your search query."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { opp ->
                    OpportunityCard(
                        opportunity = opp,
                        onClick = { onOpenOpportunity(opp.id) },
                        onOpenOfficial = { openExternalUrl(context, opp.officialUrl) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
