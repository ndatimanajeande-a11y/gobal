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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FundingPreference
import com.example.data.StudentProfile
import com.example.data.StudyLevel
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Navy950

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    isBusy: Boolean,
    onSave: (StudentProfile) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nationality by rememberSaveable { mutableStateOf(profile.nationality) }
    var residence by rememberSaveable { mutableStateOf(profile.countryOfResidence) }
    var ageText by rememberSaveable { mutableStateOf(if (profile.age > 0) profile.age.toString() else "") }
    var currentEducation by rememberSaveable { mutableStateOf(profile.currentEducationLevel) }
    var targetStudyLevel by rememberSaveable { mutableStateOf(profile.targetStudyLevel) }
    var highestQualification by rememberSaveable { mutableStateOf(profile.highestQualification) }
    var institution by rememberSaveable { mutableStateOf(profile.institutionName) }
    var gpa by rememberSaveable { mutableStateOf(profile.gpaOrGrade) }
    var gradYearText by rememberSaveable {
        mutableStateOf(if (profile.graduationYear > 0) profile.graduationYear.toString() else "")
    }
    var englishTest by rememberSaveable { mutableStateOf(profile.englishProficiency) }
    var englishScore by rememberSaveable { mutableStateOf(profile.englishScore) }
    var workMonthsText by rememberSaveable {
        mutableStateOf(if (profile.workExperienceMonths > 0) profile.workExperienceMonths.toString() else "")
    }
    var intendedCourse by rememberSaveable { mutableStateOf(profile.intendedCourse) }
    var destinationsText by rememberSaveable {
        mutableStateOf(profile.preferredDestinations.joinToString(", "))
    }
    var financialNeed by rememberSaveable { mutableStateOf(profile.financialNeedSummary) }
    var fundingPref by rememberSaveable { mutableStateOf(profile.fundingPreference) }
    var leadership by rememberSaveable { mutableStateOf(profile.leadershipSummary) }
    var careerGoals by rememberSaveable { mutableStateOf(profile.careerGoals) }
    var initializedFromRemote by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(profile.updatedAt, profile.nationality, profile.intendedCourse) {
        if (!initializedFromRemote && (profile.nationality.isNotBlank() || profile.intendedCourse.isNotBlank())) {
            nationality = profile.nationality
            residence = profile.countryOfResidence
            ageText = if (profile.age > 0) profile.age.toString() else ""
            currentEducation = profile.currentEducationLevel
            targetStudyLevel = profile.targetStudyLevel
            highestQualification = profile.highestQualification
            institution = profile.institutionName
            gpa = profile.gpaOrGrade
            gradYearText = if (profile.graduationYear > 0) profile.graduationYear.toString() else ""
            englishTest = profile.englishProficiency
            englishScore = profile.englishScore
            workMonthsText = if (profile.workExperienceMonths > 0) profile.workExperienceMonths.toString() else ""
            intendedCourse = profile.intendedCourse
            destinationsText = profile.preferredDestinations.joinToString(", ")
            financialNeed = profile.financialNeedSummary
            fundingPref = profile.fundingPreference
            leadership = profile.leadershipSummary
            careerGoals = profile.careerGoals
            initializedFromRemote = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Student Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy900)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Profile Readiness",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "${profile.completenessPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = Gold500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { profile.completenessPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = Gold500,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Gemini uses your grades, nationality, English level, and funding needs to explain your true eligibility.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Identity & Location") {
                    OutlinedTextField(
                        value = nationality,
                        onValueChange = { nationality = it },
                        label = { Text("Nationality *") },
                        placeholder = { Text("e.g., Rwanda, Nigeria, Kenya, India") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_nationality_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = residence,
                        onValueChange = { residence = it },
                        label = { Text("Country of Residence") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                SectionCard(title = "Academic Background") {
                    OutlinedTextField(
                        value = currentEducation,
                        onValueChange = { currentEducation = it },
                        label = { Text("Current Education Level") },
                        placeholder = { Text("e.g., Final-year Bachelor's / Graduate") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Target Study Level",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudyLevel.entries.forEach { level ->
                            FilterChip(
                                selected = targetStudyLevel == level.name,
                                onClick = { targetStudyLevel = level.name },
                                label = { Text(level.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = highestQualification,
                        onValueChange = { highestQualification = it },
                        label = { Text("Highest Qualification / Degree") },
                        placeholder = { Text("e.g., BSc Computer Science") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = institution,
                        onValueChange = { institution = it },
                        label = { Text("Institution Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = gpa,
                            onValueChange = { gpa = it },
                            label = { Text("GPA / Grade") },
                            placeholder = { Text("e.g., 3.8/4.0") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gradYearText,
                            onValueChange = { gradYearText = it.filter(Char::isDigit).take(4) },
                            label = { Text("Grad Year") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                SectionCard(title = "English & Experience") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = englishTest,
                            onValueChange = { englishTest = it },
                            label = { Text("English Test") },
                            placeholder = { Text("IELTS / TOEFL / Duolingo") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = englishScore,
                            onValueChange = { englishScore = it },
                            label = { Text("Score / Level") },
                            placeholder = { Text("e.g., 7.5 / C1") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = workMonthsText,
                        onValueChange = { workMonthsText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Work Experience (Months)") },
                        placeholder = { Text("e.g., 24 (helps for Chevening/SISGP)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                SectionCard(title = "Goals & Funding Preferences") {
                    OutlinedTextField(
                        value = intendedCourse,
                        onValueChange = { intendedCourse = it },
                        label = { Text("Intended Course / Field *") },
                        placeholder = { Text("e.g., Public Health, AI, Renewable Energy") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_course_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = destinationsText,
                        onValueChange = { destinationsText = it },
                        label = { Text("Preferred Study Destinations") },
                        placeholder = { Text("Comma separated: UK, Sweden, Germany, USA") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Funding Preference",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FundingPreference.entries.forEach { pref ->
                            FilterChip(
                                selected = fundingPref == pref.name,
                                onClick = { fundingPref = pref.name },
                                leadingIcon = if (fundingPref == pref.name) {
                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                label = { Text(pref.label) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = financialNeed,
                        onValueChange = { financialNeed = it },
                        label = { Text("Financial Circumstances Summary") },
                        placeholder = { Text("Describe tuition/living support needed") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = leadership,
                        onValueChange = { leadership = it },
                        label = { Text("Leadership & Community Impact") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = careerGoals,
                        onValueChange = { careerGoals = it },
                        label = { Text("Career Goals") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        val destinations = destinationsText.split(",")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                        onSave(
                            profile.copy(
                                nationality = nationality.trim(),
                                countryOfResidence = residence.trim(),
                                age = ageText.toLongOrNull() ?: 0L,
                                currentEducationLevel = currentEducation.trim(),
                                targetStudyLevel = targetStudyLevel,
                                highestQualification = highestQualification.trim(),
                                institutionName = institution.trim(),
                                gpaOrGrade = gpa.trim(),
                                graduationYear = gradYearText.toLongOrNull() ?: 0L,
                                englishProficiency = englishTest.trim(),
                                englishScore = englishScore.trim(),
                                workExperienceMonths = workMonthsText.toLongOrNull() ?: 0L,
                                intendedCourse = intendedCourse.trim(),
                                preferredDestinations = destinations,
                                financialNeedSummary = financialNeed.trim(),
                                fundingPreference = fundingPref,
                                leadershipSummary = leadership.trim(),
                                careerGoals = careerGoals.trim()
                            )
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_profile_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Navy950,
                        contentColor = Gold500
                    )
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Gold500,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Gold700,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
