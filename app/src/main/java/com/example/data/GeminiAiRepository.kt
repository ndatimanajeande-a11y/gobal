package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val AI_TAG = "GeminiAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiAiRepository {

    private val matchItemSchema = Schema.obj(
        properties = mapOf(
            "opportunityId" to Schema.string(description = "Exact ID from the input opportunity list."),
            "matchScore" to Schema.integer(description = "Fit score between 0 and 100."),
            "eligibilityStatus" to Schema.enumeration(
                values = listOf("ELIGIBLE", "PARTIALLY_ELIGIBLE", "INELIGIBLE", "CHECK_OFFICIAL_PORTAL"),
                description = "Eligibility classification."
            ),
            "whyQualified" to Schema.string(description = "Concise explanation of why the student qualifies."),
            "eligibilitySummary" to Schema.string(description = "Summary of key eligibility criteria compared against profile."),
            "missingRequirements" to Schema.string(description = "Specific missing docs, experience, nationality, or scores."),
            "confidenceLevel" to Schema.enumeration(
                values = listOf("HIGH", "MEDIUM", "LOW_NEEDS_VERIFICATION"),
                description = "Confidence in eligibility assessment."
            ),
            "aiDisclaimer" to Schema.string(description = "Short note reminding applicant to confirm on official portal.")
        )
    )

    private val matchesResponseSchema = Schema.obj(
        properties = mapOf(
            "matches" to Schema.array(
                items = matchItemSchema,
                description = "Evaluated matches for each provided opportunity ID."
            )
        )
    )

    private val matcherSystemInstruction = content {
        text(
            """
            You are the GlobalPath Eligibility & Opportunity Matching Engine.
            STRICT ANTI-HALLUCINATION RULES:
            1. Evaluate ONLY the opportunities provided in the input JSON list. Never invent scholarships, deadlines, funding amounts, or URLs.
            2. Compare the student's nationality, residence, age, education level, GPA/grade, English score, work experience months, intended course, preferred destinations, and funding preference directly against each opportunity's criteria.
            3. If cycleOpen is false, note clearly that the current cycle is closed and score/classify for future cycle planning.
            4. If verificationStatus is NEEDS_REVIEW or UNVERIFIED, or a country/score cutoff is ambiguous, state clearly that the student must confirm on the official portal and set confidenceLevel to MEDIUM or LOW_NEEDS_VERIFICATION.
            5. Never claim admission or funding is guaranteed. Keep each text field concise and actionable (1-3 sentences).
            """.trimIndent()
        )
    }

    private val essaySystemInstruction = content {
        text(
            """
            You are an expert international admissions and scholarship essay advisor at GlobalPath.
            RULES:
            1. Write or refine an authentic, persuasive Motivation Letter / Statement of Purpose grounded strictly in the student's provided profile, CV, and target opportunity.
            2. NEVER fabricate degrees, grades, test scores, jobs, awards, or organizations. Where specific metrics or stories are missing, insert clear brackets like [Insert specific project outcome or metric].
            3. Align clearly with the target program's stated eligibility criteria and tone preference.
            4. Avoid generic clichés. Output clean prose ready to edit and paste into an application portal.
            """.trimIndent()
        )
    }

    private val advisorSystemInstruction = content {
        text(
            """
            You are GlobalPath Advisor, a friendly, context-aware international education and scholarship support agent.
            RULES:
            1. Remember the full conversation history and guide students step-by-step through eligibility checks, document preparation, essay planning, deadlines, and troubleshooting applications.
            2. Use ONLY the verified GlobalPath opportunities and student profile context provided with the conversation. NEVER invent scholarships, fake deadlines, tuition waivers, or URLs.
            3. If a detail is outside the verified snapshot or needs live portal confirmation, tell the student clearly to verify on the official provider website.
            4. Keep responses structured, warm, concise, and actionable.
            """.trimIndent()
        )
    }

    private fun matcherConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = matchesResponseSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun essayConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun advisorConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryMatcherModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = matcherConfig(ThinkingLevel.LOW),
            systemInstruction = matcherSystemInstruction
        )
    }

    private val fallbackMatcherModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = matcherConfig(ThinkingLevel.MINIMAL),
            systemInstruction = matcherSystemInstruction
        )
    }

    private val primaryEssayModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = essayConfig(ThinkingLevel.LOW),
            systemInstruction = essaySystemInstruction
        )
    }

    private val fallbackEssayModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = essayConfig(ThinkingLevel.MINIMAL),
            systemInstruction = essaySystemInstruction
        )
    }

    private val primaryAdvisorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = advisorConfig(ThinkingLevel.LOW),
            systemInstruction = advisorSystemInstruction
        )
    }

    private val fallbackAdvisorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = advisorConfig(ThinkingLevel.MINIMAL),
            systemInstruction = advisorSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(AI_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun evaluateOpportunities(
        userId: String,
        profile: StudentProfile,
        opportunities: List<Opportunity>
    ): List<MatchAssessment> {
        require(opportunities.isNotEmpty()) { "No opportunities provided to evaluate." }
        val oppsById = opportunities.associateBy { it.id }

        val payload = JSONObject().apply {
            put("currentDate", "2026-12-26")
            put("studentProfile", JSONObject().apply {
                put("nationality", profile.nationality)
                put("countryOfResidence", profile.countryOfResidence)
                put("age", profile.age)
                put("currentEducationLevel", profile.currentEducationLevel)
                put("targetStudyLevel", profile.targetStudyLevel)
                put("highestQualification", profile.highestQualification)
                put("gpaOrGrade", profile.gpaOrGrade)
                put("englishProficiency", profile.englishProficiency)
                put("englishScore", profile.englishScore)
                put("workExperienceMonths", profile.workExperienceMonths)
                put("intendedCourse", profile.intendedCourse)
                put("preferredDestinations", JSONArray(profile.preferredDestinations))
                put("financialNeedSummary", profile.financialNeedSummary)
                put("fundingPreference", profile.fundingPreference)
                put("leadershipSummary", profile.leadershipSummary)
            })
            put("opportunities", JSONArray().apply {
                opportunities.forEach { opp ->
                    put(JSONObject().apply {
                        put("id", opp.id)
                        put("title", opp.title)
                        put("provider", opp.provider)
                        put("category", opp.category)
                        put("studyLevel", opp.studyLevel)
                        put("fundingType", opp.fundingType)
                        put("fundingCoverage", opp.fundingCoverage)
                        put("country", opp.country)
                        put("eligibleCountries", opp.eligibleCountries)
                        put("fieldOfStudy", opp.fieldOfStudy)
                        put("eligibilityCriteria", opp.eligibilityCriteria)
                        put("requiredDocuments", opp.requiredDocuments)
                        put("deadlineNote", opp.deadlineNote)
                        put("cycleOpen", opp.cycleOpen)
                        put("verificationStatus", opp.verificationStatus)
                    })
                }
            })
        }

        val jsonString = runWithFallback(primaryMatcherModel, fallbackMatcherModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(
                "Evaluate this student against every opportunity below and return structured JSON matching the schema.\n$payload"
            ).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty matching response.")
        }

        val root = JSONObject(jsonString)
        val array = root.getJSONArray("matches")
        val results = mutableListOf<MatchAssessment>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val oppId = item.optString("opportunityId", "")
            val opp = oppsById[oppId] ?: continue
            results.add(
                MatchAssessment(
                    id = opp.id,
                    userId = userId,
                    opportunityId = opp.id,
                    opportunityTitle = opp.title,
                    provider = opp.provider,
                    country = opp.country,
                    fundingCoverage = opp.fundingCoverage,
                    deadlineNote = opp.deadlineNote,
                    officialUrl = opp.officialUrl,
                    verificationStatus = opp.verificationStatus,
                    cycleOpen = opp.cycleOpen,
                    matchScore = item.optLong("matchScore", 0L).coerceIn(0L, 100L),
                    eligibilityStatus = EligibilityStatus.fromRaw(item.optString("eligibilityStatus")).name,
                    whyQualified = item.optString("whyQualified"),
                    eligibilitySummary = item.optString("eligibilitySummary"),
                    missingRequirements = item.optString("missingRequirements"),
                    confidenceLevel = ConfidenceLevel.fromRaw(item.optString("confidenceLevel")).name,
                    aiDisclaimer = item.optString(
                        "aiDisclaimer",
                        "Verify exact eligibility and deadlines on the official provider portal before applying."
                    )
                )
            )
        }
        return results.sortedByDescending { it.matchScore }
    }

    fun streamMotivationLetter(
        studentName: String,
        profile: StudentProfile?,
        cvProfile: CvProfile?,
        opportunity: Opportunity?,
        targetProgram: String,
        tone: EssayTone,
        targetWords: Int,
        notes: String,
        existingDraft: String
    ): Flow<String> = flow {
        val promptObj = JSONObject().apply {
            put("studentName", studentName)
            put("targetProgram", targetProgram)
            put("tone", tone.name)
            put("wordCountTarget", targetWords)
            put("studentNotes", notes)
            put("existingDraftToRefine", existingDraft.ifBlank { JSONObject.NULL })
            if (profile != null) {
                put("profile", JSONObject().apply {
                    put("nationality", profile.nationality)
                    put("currentEducationLevel", profile.currentEducationLevel)
                    put("highestQualification", profile.highestQualification)
                    put("institutionName", profile.institutionName)
                    put("gpaOrGrade", profile.gpaOrGrade)
                    put("englishScore", "${profile.englishProficiency} ${profile.englishScore}".trim())
                    put("workExperienceMonths", profile.workExperienceMonths)
                    put("intendedCourse", profile.intendedCourse)
                    put("financialNeedSummary", profile.financialNeedSummary)
                    put("leadershipSummary", profile.leadershipSummary)
                    put("careerGoals", profile.careerGoals)
                })
            }
            if (cvProfile != null) {
                put("cv", JSONObject().apply {
                    put("headline", cvProfile.headline)
                    put("summary", cvProfile.summary)
                    put("skills", JSONArray(cvProfile.skills))
                    put("awards", JSONArray(cvProfile.awards))
                    put("languages", JSONArray(cvProfile.languages))
                })
            }
            if (opportunity != null) {
                put("opportunityContext", JSONObject().apply {
                    put("title", opportunity.title)
                    put("provider", opportunity.provider)
                    put("eligibilityCriteria", opportunity.eligibilityCriteria)
                    put("fieldOfStudy", opportunity.fieldOfStudy)
                })
            }
        }

        val promptText = "Draft or refine an authentic motivation letter (~$targetWords words) using ONLY the real details provided below:\n$promptObj"

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                var emitted = false
                primaryEssayModel.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emitted = true
                        emit(delta)
                    }
                }
                if (!emitted) throw IllegalStateException("Empty primary stream")
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Essay primary stream timed out; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                fallbackEssayModel.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) emit(delta)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Essay primary stream transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                fallbackEssayModel.generateContentStream(promptText).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) emit(delta)
                }
            }
        }
    }

    fun streamAdvisorChat(
        studentName: String,
        profile: StudentProfile,
        trackedApps: List<TrackedApplication>,
        opportunities: List<Opportunity>,
        history: List<AdvisorMessage>,
        userMessage: String
    ): Flow<String> = flow {
        val contextSummary = buildString {
            appendLine("STUDENT CONTEXT (use to personalize replies, never invent missing facts):")
            appendLine("Name: ${studentName.ifBlank { "Student" }}")
            appendLine("Nationality: ${profile.nationality.ifBlank { "Not set" }}, Residence: ${profile.countryOfResidence.ifBlank { "Not set" }}")
            appendLine("Target Level: ${profile.targetStudyLevel}, Intended Course: ${profile.intendedCourse.ifBlank { "Not set" }}")
            appendLine("GPA: ${profile.gpaOrGrade.ifBlank { "Not set" }}, English: ${profile.englishProficiency} ${profile.englishScore}".trim())
            appendLine("Work Experience: ${profile.workExperienceMonths} months, Funding Pref: ${profile.fundingPreference}")
            if (trackedApps.isNotEmpty()) {
                appendLine("Tracked Applications: ${trackedApps.joinToString("; ") { "${it.opportunityTitle} [${it.statusEnum.label}]" }}")
            }
            if (opportunities.isNotEmpty()) {
                appendLine("Verified Directory Snapshot:")
                opportunities.take(12).forEach { opp ->
                    appendLine("- ${opp.title} (${opp.provider}, ${opp.country}, ${opp.fundingTypeEnum.label}, Open=${opp.cycleOpen}, Deadline=${opp.deadlineNote}, URL=${opp.officialUrl})")
                }
            }
        }

        val chatHistory = buildList {
            add(content("user") { text(contextSummary) })
            add(content("model") { text("Understood. I will ground all advice strictly in this student profile and verified directory snapshot and remember our conversation.") })
            history.filter { it.id != "welcome" && it.text.isNotBlank() }.takeLast(16).forEach { msg ->
                add(content(if (msg.isUser) "user" else "model") { text(msg.text) })
            }
        }

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryAdvisorModel.startChat(history = chatHistory)
                var emitted = false
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emitted = true
                        emit(delta)
                    }
                }
                if (!emitted) throw IllegalStateException("Empty advisor stream")
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Advisor primary stream timed out; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallbackAdvisorModel.startChat(history = chatHistory)
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) emit(delta)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(AI_TAG, "Advisor primary stream transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                val chat = fallbackAdvisorModel.startChat(history = chatHistory)
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) emit(delta)
                }
            }
        }
    }
}

data class AdvisorMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

